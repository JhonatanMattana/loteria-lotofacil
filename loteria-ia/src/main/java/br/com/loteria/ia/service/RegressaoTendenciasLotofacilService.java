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
import br.com.loteria.ia.dto.RegressaoTendenciasLotofacilDTO;
import br.com.loteria.ia.dto.RegressaoTendenciasLotofacilDTO.TendenciaDezenaDTO;
import br.com.loteria.ia.service.local.RegressaoTendenciasLotofacilServiceLocal;
import br.com.loteria.service.local.DezenaSorteioLotofacilServiceLocal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import smile.math.MathEx;

@Service
@Transactional(readOnly = true)
public class RegressaoTendenciasLotofacilService implements RegressaoTendenciasLotofacilServiceLocal {

	private static final int DEZENAS_POR_CONCURSO = 15;
	private static final int TOTAL_DEZENAS = 25;
	private static final int LIMITE_CONCURSOS = 5000;
	private static final int MINIMO_CONCURSOS = 10;
	private static final int LIMITE_EXEMPLOS_AUSENTES = 10;
	private static final double LIMITE_TENDENCIA_PERCENTUAL = 1.0;

	private final DezenaSorteioLotofacilServiceLocal dezenasService;

	public RegressaoTendenciasLotofacilService(DezenaSorteioLotofacilServiceLocal dezenasService) {
		this.dezenasService = dezenasService;
	}

	@Override
	public RegressaoTendenciasLotofacilDTO analisar(Integer concursoDe, Integer concursoAte) {
		validarPeriodo(concursoDe, concursoAte);
		List<DezenaSorteioLotofacilDTO> dados = dezenasService.buscarParaAnalise(concursoDe.shortValue(), concursoAte.shortValue());
		return calcularTendencias(concursoDe, concursoAte, dados);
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

	RegressaoTendenciasLotofacilDTO calcularTendencias(Integer concursoDe, Integer concursoAte,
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
		if (dezenasPorConcurso.size() < MINIMO_CONCURSOS) {
			throw new LoteriaException("Informe ao menos " + MINIMO_CONCURSOS + " resultados salvos para calcular tendências.",
					HttpErrorStatusEnum.BAD_REQUEST);
		}

		List<TendenciaDezenaDTO> tendencias = IntStream.rangeClosed(1, TOTAL_DEZENAS)
				.mapToObj(dezena -> calcularTendencia(dezena, dezenasPorConcurso))
				.sorted((a, b) -> Double.compare(b.getVariacaoPor100Concursos(), a.getVariacaoPor100Concursos()))
				.collect(Collectors.toList());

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

		RegressaoTendenciasLotofacilDTO resultado = new RegressaoTendenciasLotofacilDTO();
		resultado.setConcursoDe(concursoDe);
		resultado.setConcursoAte(concursoAte);
		resultado.setTotalConcursos(dezenasPorConcurso.size());
		resultado.setConcursosAusentes(totalAusentes);
		resultado.setExemplosConcursosAusentes(exemplosAusentes);
		resultado.setTendencias(tendencias);
		return resultado;
	}

	private TendenciaDezenaDTO calcularTendencia(int dezena, Map<Integer, Set<Integer>> dezenasPorConcurso) {
		int totalConcursos = dezenasPorConcurso.size();
		double[] concursos = new double[totalConcursos];
		double[] presencas = new double[totalConcursos];
		int ocorrencias = 0;
		int indice = 0;
		for (Map.Entry<Integer, Set<Integer>> concurso : dezenasPorConcurso.entrySet()) {
			boolean presente = concurso.getValue().contains(dezena);
			concursos[indice] = concurso.getKey();
			presencas[indice] = presente ? 1 : 0;
			if (presente) {
				ocorrencias++;
			}
			indice++;
		}

		double variacaoPor100Concursos = 0;
		double rQuadrado = 0;
		if (ocorrencias > 0 && ocorrencias < totalConcursos) {
			double correlacao = MathEx.cor(concursos, presencas);
			double desvioConcursos = MathEx.sd(concursos);
			double desvioPresencas = MathEx.sd(presencas);
			if (Double.isFinite(correlacao) && desvioConcursos > 0) {
				double inclinacaoPorConcurso = correlacao * desvioPresencas / desvioConcursos;
				variacaoPor100Concursos = inclinacaoPorConcurso * 10000;
				rQuadrado = correlacao * correlacao;
			}
		}

		TendenciaDezenaDTO resultado = new TendenciaDezenaDTO();
		resultado.setDezena(dezena);
		resultado.setOcorrencias(ocorrencias);
		resultado.setPercentualObservado((double) ocorrencias / totalConcursos * 100);
		resultado.setVariacaoPor100Concursos(variacaoPor100Concursos);
		resultado.setrQuadrado(Math.max(0, Math.min(1, rQuadrado)));
		// Hoeffding para a soma ponderada de indicadores independentes, com Bonferroni para 25 dezenas.
		double media = MathEx.mean(concursos);
		double sxx = 0;
		for (double x : concursos) sxx += (x - media) * (x - media);
		double margem = 10000 * Math.sqrt(Math.log(2 * TOTAL_DEZENAS / 0.05) / (2 * sxx));
		double inferior = variacaoPor100Concursos - margem;
		double superior = variacaoPor100Concursos + margem;
		resultado.setLimiteInferior(inferior);
		resultado.setLimiteSuperior(superior);
		String classificacao = "Inconclusiva";
		if (inferior >= LIMITE_TENDENCIA_PERCENTUAL) classificacao = "Crescente";
		else if (superior <= -LIMITE_TENDENCIA_PERCENTUAL) classificacao = "Decrescente";
		else if (inferior > -LIMITE_TENDENCIA_PERCENTUAL && superior < LIMITE_TENDENCIA_PERCENTUAL) classificacao = "Estável";
		resultado.setClassificacao(classificacao);
		return resultado;
	}
}
