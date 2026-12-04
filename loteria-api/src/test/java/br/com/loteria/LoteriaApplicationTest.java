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
	void permiteEndpointPublicoSemToken() {
		ResponseEntity<String> response = restTemplate.getForEntity("/api/teste/nao-protegido", String.class);

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertEquals("Você não está autenticado! ", response.getBody());
	}

	@Test
	void exigeTokenNosEndpointsProtegidos() {
		ResponseEntity<String> response = restTemplate.getForEntity("/api/teste/protegido", String.class);

		assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
		assertTrue(response.getBody().contains("Token ausente"));
	}
}
