package br.com.loteria.ia.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import br.com.loteria.dto.DezenaSorteioLotofacilDTO;
import br.com.loteria.enums.HttpErrorStatusEnum;
import br.com.loteria.exception.LoteriaException;
import br.com.loteria.ia.dto.AnaliseEstatisticaLotofacilDTO;
import br.com.loteria.ia.dto.AnaliseEstatisticaLotofacilDTO.FrequenciaDezenaDTO;
import br.com.loteria.ia.service.local.AnaliseEstatisticaLotofacilServiceLocal;
import br.com.loteria.service.local.DezenaSorteioLotofacilServiceLocal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import smile.math.MathEx;
import smile.stat.distribution.BinomialDistribution;

@Service
@Transactional(readOnly = true)
public class AnaliseEstatisticaLotofacilService implements AnaliseEstatisticaLotofacilServiceLocal {

	private static final int DEZENAS_POR_CONCURSO = 15;
	private static final int TOTAL_DEZENAS = 25;
	private static final int LIMITE_CONCURSOS = 5000;
	private static final int LIMITE_EXEMPLOS_AUSENTES = 10;
	private static final double PROBABILIDADE_TEORICA = (double) DEZENAS_POR_CONCURSO / TOTAL_DEZENAS;

	private final DezenaSorteioLotofacilServiceLocal dezenasService;

	public AnaliseEstatisticaLotofacilService(DezenaSorteioLotofacilServiceLocal dezenasService) {
		this.dezenasService = dezenasService;
	}

	@Override
	public AnaliseEstatisticaLotofacilDTO analisar(Integer concursoDe, Integer concursoAte) {
		validarPeriodo(concursoDe, concursoAte);
		List<DezenaSorteioLotofacilDTO> dezenas = dezenasService.buscarParaAnalise(concursoDe.shortValue(), concursoAte.shortValue());
		return calcularEstatisticas(concursoDe, concursoAte, dezenas);
	}

	void validarPeriodo(Integer concursoDe, Integer concursoAte) {
		if (concursoDe == null || concursoAte == null
				|| concursoDe < 1 || concursoAte < concursoDe
				|| concursoAte > Short.MAX_VALUE) {
			throw new LoteriaException("Informe uma faixa válida entre 1 e " + Short.MAX_VALUE + ".",
					HttpErrorStatusEnum.BAD_REQUEST);
		}
		if ((long) concursoAte - concursoDe + 1 > LIMITE_CONCURSOS) {
			throw new LoteriaException("A análise aceita até " + LIMITE_CONCURSOS + " concursos por período.",
					HttpErrorStatusEnum.BAD_REQUEST);
		}
	}

	AnaliseEstatisticaLotofacilDTO calcularEstatisticas(Integer concursoDe, Integer concursoAte,
			List<DezenaSorteioLotofacilDTO> dados) {
		Map<Integer, Set<Integer>> dezenasPorConcurso = new TreeMap<>();
		if (dados != null) {
			for (DezenaSorteioLotofacilDTO item : dados) {
				if (item == null || item.getNumeroConcurso() == null || item.getDezena() == null) {
					throw new LoteriaException("A base contém dezenas incompletas no período.",
							HttpErrorStatusEnum.UNPROCESSABLE_ENTITY);
				}
				int numeroConcurso = item.getNumeroConcurso().intValue();
				int dezena = item.getDezena().intValue();
				if (numeroConcurso < concursoDe || numeroConcurso > concursoAte || dezena < 1 || dezena > TOTAL_DEZENAS) {
					throw new LoteriaException("A base contém dados inválidos no período.",
							HttpErrorStatusEnum.UNPROCESSABLE_ENTITY);
				}
				Set<Integer> dezenasConcurso = dezenasPorConcurso.computeIfAbsent(numeroConcurso, key -> new TreeSet<>());
				if (!dezenasConcurso.add(dezena)) {
					throw new LoteriaException("O concurso " + numeroConcurso + " possui dezenas duplicadas.",
							HttpErrorStatusEnum.UNPROCESSABLE_ENTITY);
				}
			}
		}

		if (dezenasPorConcurso.isEmpty()) {
			throw new LoteriaException("Nenhum resultado foi encontrado nessa faixa.",
					HttpErrorStatusEnum.NOT_FOUND);
		}
		for (Map.Entry<Integer, Set<Integer>> concurso : dezenasPorConcurso.entrySet()) {
			if (concurso.getValue().size() != DEZENAS_POR_CONCURSO) {
				throw new LoteriaException("O concurso " + concurso.getKey()
						+ " não possui exatamente 15 dezenas. A análise foi interrompida.",
						HttpErrorStatusEnum.UNPROCESSABLE_ENTITY);
			}
		}

		int totalConcursos = dezenasPorConcurso.size();
		double[] somas = new double[totalConcursos];
		double[] pares = new double[totalConcursos];
		int[] ocorrencias = new int[TOTAL_DEZENAS];
		int menorSoma = Integer.MAX_VALUE;
		int maiorSoma = Integer.MIN_VALUE;
		int indiceConcurso = 0;

		for (Set<Integer> dezenasConcurso : dezenasPorConcurso.values()) {
			int soma = 0;
			int paresNoConcurso = 0;
			for (int dezena : dezenasConcurso) {
				ocorrencias[dezena - 1]++;
				soma += dezena;
				if (dezena % 2 == 0) {
					paresNoConcurso++;
				}
			}
			somas[indiceConcurso] = soma;
			pares[indiceConcurso] = paresNoConcurso;
			menorSoma = Math.min(menorSoma, soma);
			maiorSoma = Math.max(maiorSoma, soma);
			indiceConcurso++;
		}

		AnaliseEstatisticaLotofacilDTO resultado = new AnaliseEstatisticaLotofacilDTO();
		resultado.setConcursoDe(concursoDe);
		resultado.setConcursoAte(concursoAte);
		resultado.setTotalConcursos(totalConcursos);
		resultado.setProbabilidadeTeoricaDezena(PROBABILIDADE_TEORICA * 100);
		resultado.setMediaSoma(MathEx.mean(somas));
		resultado.setMedianaSoma(MathEx.median(somas));
		resultado.setDesvioPadraoSoma(totalConcursos > 1 ? MathEx.sd(somas) : 0);
		resultado.setSomaMinima(menorSoma);
		resultado.setSomaMaxima(maiorSoma);
		resultado.setMediaPares(MathEx.mean(pares));
		resultado.setDesvioPadraoPares(totalConcursos > 1 ? MathEx.sd(pares) : 0);

		List<Integer> exemplosAusentes = new ArrayList<>();
		int totalAusentes = 0;
		for (int numero = concursoDe; numero <= concursoAte; numero++) {
			if (!dezenasPorConcurso.containsKey(numero)) {
				totalAusentes++;
				if (exemplosAusentes.size() < LIMITE_EXEMPLOS_AUSENTES) {
					exemplosAusentes.add(numero);
				}
			}
		}
		resultado.setConcursosAusentes(totalAusentes);
		resultado.setExemplosConcursosAusentes(exemplosAusentes);

		BinomialDistribution distribuicao = new BinomialDistribution(totalConcursos, PROBABILIDADE_TEORICA);
		var ausencias = new BinomialDistribution(totalConcursos, 1 - PROBABILIDADE_TEORICA);
		int inferior = (int) distribuicao.quantile(0.025);
		int superior = (int) distribuicao.quantile(0.975);
		List<FrequenciaDezenaDTO> frequencias = IntStream.rangeClosed(1, TOTAL_DEZENAS)
				.mapToObj(dezena -> calcularFrequencia(dezena, ocorrencias[dezena - 1], totalConcursos, distribuicao, ausencias, inferior, superior))
				.collect(Collectors.toList());
		resultado.setFrequenciaDezenas(frequencias);
		return resultado;
	}

	private FrequenciaDezenaDTO calcularFrequencia(int dezena, int ocorrencias, int totalConcursos,
			BinomialDistribution distribuicao, BinomialDistribution ausencias, int inferior, int superior) {
		double caudaInferior = distribuicao.cdf(ocorrencias);
		double caudaSuperior = ausencias.cdf(totalConcursos - ocorrencias);
		double pValorBilateral = Math.min(1, 2 * Math.min(caudaInferior, caudaSuperior));

		FrequenciaDezenaDTO resultado = new FrequenciaDezenaDTO();
		resultado.setDezena(dezena);
		resultado.setOcorrencias(ocorrencias);
		resultado.setPercentualObservado((double) ocorrencias / totalConcursos * 100);
		resultado.setOcorrenciasEsperadas(totalConcursos * PROBABILIDADE_TEORICA);
		resultado.setLimiteInferior95(inferior);
		resultado.setLimiteSuperior95(superior);
		resultado.setDesvioPadronizado((ocorrencias - totalConcursos * PROBABILIDADE_TEORICA)
				/ Math.sqrt(totalConcursos * PROBABILIDADE_TEORICA * (1 - PROBABILIDADE_TEORICA)));
		resultado.setPValorAjustado(Math.min(1, pValorBilateral * TOTAL_DEZENAS));
		return resultado;
	}
}
