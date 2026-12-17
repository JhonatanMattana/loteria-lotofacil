package br.com.loteria;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import br.com.loteria.ia.dto.AnaliseEstatisticaLotofacilDTO.FrequenciaDezenaDTO;
import br.com.loteria.ia.dto.TreinamentoAvaliacaoLotofacilDTO;
import br.com.loteria.ia.service.ModelosExecucoesLotofacilService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
		"spring.datasource.url=jdbc:h2:mem:loteria;MODE=MySQL;DB_CLOSE_DELAY=-1",
		"spring.datasource.driver-class-name=org.h2.Driver",
		"spring.datasource.username=sa",
		"spring.datasource.password=",
		"spring.jpa.hibernate.ddl-auto=create-drop",
		"spring.jpa.properties.hibernate.generate_statistics=true",
		"logging.level.org.hibernate.engine.internal.StatisticalLoggingSessionEventListener=OFF",
		"loteria.acesso.administradores=gestor",
		"loteria.acesso.importadores=importador",
		"loteria.acesso.treinadores=treinador"
})
class LoteriaApplicationTest {

	@org.springframework.test.context.bean.override.mockito.MockitoBean
	private br.com.loteria.security.service.AuthService autenticacao;

	@Autowired
	private br.com.loteria.endpoint.impl.HistoricoLotofacilEndPoint historico;
	@Autowired
	private br.com.loteria.service.local.DezenaSorteioLotofacilServiceLocal dezenas;
	@Autowired
	private jakarta.persistence.EntityManagerFactory emf;

	@Autowired
	private org.springframework.jdbc.core.JdbcTemplate jdbc;

	@Test
	@org.springframework.transaction.annotation.Transactional
	void historicoUsaDuasConsultasEProjecoesSaoValidas() {
		jdbc.update("INSERT INTO CONCURSOLOTOFACIL (ID,NUMERO,MODALIDADE,ACUMULADO) SELECT X,X,'LOTOFACIL',FALSE FROM SYSTEM_RANGE(1,100)");
		jdbc.update("INSERT INTO SORTEIOLOTOFACIL (ID,NUMERO,MODALIDADE,ID_CONCURSOLOTOFACIL) SELECT X,X,'LOTOFACIL',X FROM SYSTEM_RANGE(1,100)");
		jdbc.update("INSERT INTO DEZENASORTEIOLOTOFACIL (ID_SORTEIOLOTOFACIL,DEZENA,ORDEM) SELECT s.id,d.X,d.X FROM SORTEIOLOTOFACIL s CROSS JOIN SYSTEM_RANGE(1,15) d");
		jdbc.update("INSERT INTO LISTARATEIOPREMIOLOTOFACIL (ID_CONCURSOLOTOFACIL,FAIXA,DESCRICAO_FAIXA,NUMERO_DE_GANHADORES,VALOR_PREMIO) SELECT X,1,'15',1,100 FROM SYSTEM_RANGE(1,100)");
		var estatisticas = emf.unwrap(org.hibernate.SessionFactory.class).getStatistics();
		estatisticas.clear();
		var faixa = historico.consultar((short) 1, (short) 100);
		assertEquals(100, faixa.size());
		assertTrue(faixa.stream().allMatch(item -> item.dezenasLotofacil().size() == 15 && item.listaRateioPremio().size() == 1));
		assertEquals(2, estatisticas.getPrepareStatementCount());
		assertEquals(1500, dezenas.buscarParaAnalise((short) 1, (short) 120).size());
		var pagina = dezenas.buscarDezenas(null, (short) 1, (short) 50, null, null,
				br.com.loteria.enums.OrdenacaoDezenaLotofacilEnum.ASCENDENTE);
		assertEquals(750, pagina.size());
		assertEquals(4, estatisticas.getPrepareStatementCount());
	}

	@Test
	@org.springframework.transaction.annotation.Transactional
	void leitorAutenticadoPodeClassificarDezenas(@Autowired org.springframework.test.web.servlet.MockMvc mvc) throws Exception {
		var usuario = new br.com.loteria.security.entidade.Usuario();
		usuario.setUsuario("leitor");
		org.mockito.Mockito.when(autenticacao.validarToken("leitor")).thenReturn(usuario);
		jdbc.update("INSERT INTO CONCURSOLOTOFACIL (ID,NUMERO,MODALIDADE,ACUMULADO) SELECT X,X,'LOTOFACIL',FALSE FROM SYSTEM_RANGE(3357,3856)");
		jdbc.update("INSERT INTO SORTEIOLOTOFACIL (ID,NUMERO,MODALIDADE,ID_CONCURSOLOTOFACIL) SELECT X,X,'LOTOFACIL',X FROM SYSTEM_RANGE(3357,3856)");
		jdbc.update("INSERT INTO DEZENASORTEIOLOTOFACIL (ID_SORTEIOLOTOFACIL,DEZENA,ORDEM) SELECT s.id,MOD(s.id+d.X,25)+1,d.X FROM SORTEIOLOTOFACIL s CROSS JOIN SYSTEM_RANGE(1,15) d");

		var resposta = mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
				.get("/api/ia/classificacao-lotofacil?concursoDe=3357&concursoAte=3856")
				.header(HttpHeaders.AUTHORIZATION, "Bearer leitor"))
				.andReturn().getResponse();
		assertEquals(200, resposta.getStatus());
		var resultado = objectMapper.readTree(resposta.getContentAsByteArray());
		assertEquals(3857, resultado.get("proximoConcurso").asInt());
		assertEquals(25, resultado.get("classificacoes").size());
	}

	@Test
	void autorizaPorOperacao() {
		for (String login : java.util.List.of("gestor", "importador", "treinador", "leitor")) {
			var usuario = new br.com.loteria.security.entidade.Usuario();
			usuario.setUsuario(login);
			org.mockito.Mockito.when(autenticacao.validarToken(login)).thenReturn(usuario);
			HttpHeaders headers = new HttpHeaders();
			headers.setBearerAuth(login);
			var pedido = new HttpEntity<Void>(null, headers);
			boolean admin = login.equals("gestor");
			assertEquals(admin ? 200 : 403, restTemplate.exchange("/api/usuario/findall",
					HttpMethod.GET, pedido, String.class).getStatusCode().value());
			assertEquals(admin || login.equals("importador") ? 200 : 403,
					restTemplate.exchange("/api/baixar-resultado/concursos-salvos-na-faixa?numeroInicial=1&numeroFinal=2",
							HttpMethod.GET, pedido, String.class).getStatusCode().value());
			assertEquals(admin || login.equals("treinador") ? 400 : 403,
					restTemplate.exchange("/api/ia/treinamento-avaliacao-lotofacil?concursoDe=1&concursoAte=2",
							HttpMethod.POST, pedido, String.class).getStatusCode().value());
			assertEquals(200, restTemplate.exchange("/api/sorteio-lotofacil/historico?inicio=1&fim=2",
					HttpMethod.GET, pedido, String.class).getStatusCode().value());
		}
	}

	@Autowired
	private TestRestTemplate restTemplate;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private ModelosExecucoesLotofacilService modelosExecucoesService;

	@Test
	void serializaPValorAjustadoComNomeEsperadoPeloFrontend() {
		FrequenciaDezenaDTO frequencia = new FrequenciaDezenaDTO();
		frequencia.setPValorAjustado(0.25);

		JsonNode json = objectMapper.valueToTree(frequencia);

		assertTrue(json.has("pValorAjustado"));
		assertEquals(0.25, json.get("pValorAjustado").asDouble(), 0.0001);
	}

	@Test
	void exigeTokenNaRotaDeTeste() {
		ResponseEntity<String> response = restTemplate.getForEntity("/api/teste/nao-protegido", String.class);

		assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
	}

	@Test
	void exigeTokenNosEndpointsProtegidos() {
		ResponseEntity<String> response = restTemplate.getForEntity("/api/teste/protegido", String.class);

		assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
		assertTrue(response.getBody().contains("Token ausente"));
	}

	@Test
	void exigeAutenticacaoNasConsultasDeIaMasPermiteConsultaDaHome() {
		HttpHeaders headers = new HttpHeaders();
		org.mockito.Mockito.when(autenticacao.validarToken("token-expirado")).thenThrow(
				new org.springframework.security.authentication.BadCredentialsException("Token expirado"));
		headers.setBearerAuth("token-expirado");
		HttpEntity<Void> request = new HttpEntity<>(null, headers);

		ResponseEntity<String> respostaTendencias = restTemplate.exchange(
				"/api/ia/regressao-tendencias-lotofacil?concursoDe=1&concursoAte=10",
				HttpMethod.GET, request, String.class);
		ResponseEntity<String> respostaClassificacao = restTemplate.exchange(
				"/api/ia/classificacao-lotofacil?concursoDe=1&concursoAte=120",
				HttpMethod.GET, request, String.class);
		ResponseEntity<String> respostaAgrupamento = restTemplate.exchange(
				"/api/ia/agrupamento-padroes-lotofacil?concursoDe=1&concursoAte=60&quantidadeClusters=2",
				HttpMethod.GET, request, String.class);
		ResponseEntity<String> respostaTreinamentoAvaliacao = restTemplate.exchange(
				"/api/ia/treinamento-avaliacao-lotofacil?concursoDe=1&concursoAte=120",
				HttpMethod.POST, request, String.class);
		ResponseEntity<String> respostaModelosExecucoes = restTemplate.exchange(
				"/api/ia/modelos-execucoes-lotofacil", HttpMethod.GET, request, String.class);
		ResponseEntity<String> respostaUltimoConcurso = restTemplate.exchange(
				"/api/sorteio-lotofacil/buscar-ultimo-sorteio", HttpMethod.GET, request, String.class);

		assertEquals(HttpStatus.UNAUTHORIZED, respostaTendencias.getStatusCode());
		assertEquals(HttpStatus.UNAUTHORIZED, respostaClassificacao.getStatusCode());
		assertEquals(HttpStatus.UNAUTHORIZED, respostaAgrupamento.getStatusCode());
		assertEquals(HttpStatus.UNAUTHORIZED, respostaTreinamentoAvaliacao.getStatusCode());
		assertEquals(HttpStatus.UNAUTHORIZED, respostaModelosExecucoes.getStatusCode());
		assertEquals(HttpStatus.NOT_FOUND, respostaUltimoConcurso.getStatusCode());
	}

	@Test
	void salvaHistoricoDeExecucaoSeparadoPorUsuario() {
		TreinamentoAvaliacaoLotofacilDTO avaliacao = new TreinamentoAvaliacaoLotofacilDTO();
		avaliacao.setConcursoDe(100);
		avaliacao.setConcursoAte(219);
		avaliacao.setTotalConcursos(120);
		avaliacao.setConcursosTreino(49);
		avaliacao.setConcursosTeste(21);

		avaliacao.setPrevisoes(java.util.List.of(new TreinamentoAvaliacaoLotofacilDTO.Previsao(
				219, 218, "Uniforme", new double[25], new int[15], 9)));
		modelosExecucoesService.registrar("usuario-historico-teste", avaliacao);

		var historicoUsuario = modelosExecucoesService.consultar("usuario-historico-teste");
		var historicoOutroUsuario = modelosExecucoesService.consultar("outro-usuario-historico-teste");
		assertEquals(2, historicoUsuario.getModelos().size());
		assertEquals(1, historicoUsuario.getExecucoes().size());
		assertEquals(100, historicoUsuario.getExecucoes().get(0).getAvaliacao().getConcursoDe());
		assertTrue(historicoOutroUsuario.getExecucoes().isEmpty());
		Long id = historicoUsuario.getExecucoes().get(0).getId();
		assertTrue(modelosExecucoesService.previsoes("usuario-historico-teste", id).contains("Uniforme"));
		org.junit.jupiter.api.Assertions.assertThrows(br.com.loteria.exception.LoteriaException.class,
				() -> modelosExecucoesService.previsoes("outro-usuario-historico-teste", id));
	}
}
