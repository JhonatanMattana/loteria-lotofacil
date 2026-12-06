package br.com.loteria;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import br.com.loteria.ia.dto.AnaliseEstatisticaLotofacilDTO.FrequenciaDezenaDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
		"spring.datasource.url=jdbc:h2:mem:loteria;MODE=MySQL;DB_CLOSE_DELAY=-1",
		"spring.datasource.driver-class-name=org.h2.Driver",
		"spring.datasource.username=sa",
		"spring.datasource.password=",
		"spring.jpa.hibernate.ddl-auto=create-drop"
})
class LoteriaApplicationTest {

	@Autowired
	private TestRestTemplate restTemplate;

	@Autowired
	private ObjectMapper objectMapper;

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
				HttpMethod.GET, request, String.class);
		ResponseEntity<String> respostaUltimoConcurso = restTemplate.exchange(
				"/api/sorteio-lotofacil/buscar-ultimo-sorteio", HttpMethod.GET, request, String.class);

		assertEquals(HttpStatus.UNAUTHORIZED, respostaTendencias.getStatusCode());
		assertEquals(HttpStatus.UNAUTHORIZED, respostaClassificacao.getStatusCode());
		assertEquals(HttpStatus.UNAUTHORIZED, respostaAgrupamento.getStatusCode());
		assertEquals(HttpStatus.UNAUTHORIZED, respostaTreinamentoAvaliacao.getStatusCode());
		assertEquals(HttpStatus.NOT_FOUND, respostaUltimoConcurso.getStatusCode());
	}
}
