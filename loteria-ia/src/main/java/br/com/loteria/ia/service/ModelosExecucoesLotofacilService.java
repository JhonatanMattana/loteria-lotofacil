package br.com.loteria.ia.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import br.com.loteria.enums.HttpErrorStatusEnum;
import br.com.loteria.exception.LoteriaException;
import br.com.loteria.ia.dto.ModelosExecucoesLotofacilDTO;
import br.com.loteria.ia.dto.ModelosExecucoesLotofacilDTO.ExecucaoDTO;
import br.com.loteria.ia.dto.ModelosExecucoesLotofacilDTO.ModeloDTO;
import br.com.loteria.ia.dto.TreinamentoAvaliacaoLotofacilDTO;
import br.com.loteria.ia.entidade.ExecucaoAvaliacaoLotofacil;
import br.com.loteria.ia.repository.ExecucaoAvaliacaoLotofacilRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ModelosExecucoesLotofacilService {

	private static final List<ModeloDTO> MODELOS = List.of(
			new ModeloDTO(
					"regressao-logistica",
					"Regressão Logística",
					"Classificação binária",
					"SMILE 3.1.0",
					"Classifica a presença de cada dezena com base em frequências históricas, "
							+ "tempo desde a última ocorrência e identidade da dezena."),
			new ModeloDTO(
					"random-forest",
					"Random Forest",
					"Classificação binária",
					"SMILE 3.1.0",
					"Ensemble de 100 árvores para classificar presença. A avaliação usa divisão "
							+ "cronológica e o mesmo conjunto de atributos da regressão logística."));

	private final ExecucaoAvaliacaoLotofacilRepository repository;
	private final ObjectMapper objectMapper;

	public ModelosExecucoesLotofacilService(
			ExecucaoAvaliacaoLotofacilRepository repository,
			ObjectMapper objectMapper) {
		this.repository = repository;
		this.objectMapper = objectMapper;
	}

	@Transactional
	public void registrar(String usuarioLogin, TreinamentoAvaliacaoLotofacilDTO avaliacao) {
		try {
			String resultadoJson = objectMapper.writeValueAsString(avaliacao);
			repository.salvar(new ExecucaoAvaliacaoLotofacil(
					usuarioLogin, LocalDateTime.now(), resultadoJson));
		} catch (JsonProcessingException e) {
			throw new LoteriaException("Não foi possível registrar a execução dos modelos.",
					HttpErrorStatusEnum.INTERNAL_ERROR);
		}
	}

	@Transactional(readOnly = true)
	public ModelosExecucoesLotofacilDTO consultar(String usuarioLogin) {
		List<ExecucaoDTO> execucoes = repository.buscarRecentesPorUsuario(usuarioLogin).stream()
				.map(this::converterExecucao)
				.collect(Collectors.toList());
		ModelosExecucoesLotofacilDTO resultado = new ModelosExecucoesLotofacilDTO();
		resultado.setModelos(MODELOS);
		resultado.setExecucoes(execucoes);
		return resultado;
	}

	private ExecucaoDTO converterExecucao(ExecucaoAvaliacaoLotofacil execucao) {
		try {
			TreinamentoAvaliacaoLotofacilDTO avaliacao = objectMapper.readValue(
					execucao.getResultadoJson(), TreinamentoAvaliacaoLotofacilDTO.class);
			ExecucaoDTO resultado = new ExecucaoDTO();
			resultado.setId(execucao.getId());
			resultado.setDataExecucao(execucao.getDataExecucao());
			resultado.setAvaliacao(avaliacao);
			return resultado;
		} catch (JsonProcessingException e) {
			throw new LoteriaException("Uma execução salva não pôde ser lida.",
					HttpErrorStatusEnum.INTERNAL_ERROR);
		}
	}
}
