package br.com.loteria.ia.service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import br.com.loteria.dto.DezenaSorteioLotofacilDTO;
import br.com.loteria.enums.HttpErrorStatusEnum;
import br.com.loteria.enums.OrdenacaoDezenaLotofacilEnum;
import br.com.loteria.exception.LoteriaException;
import br.com.loteria.ia.dto.ClassificacaoLotofacilDTO;
import br.com.loteria.ia.dto.ClassificacaoLotofacilDTO.ClassificacaoDezenaDTO;
import br.com.loteria.ia.service.local.ClassificacaoLotofacilServiceLocal;
import br.com.loteria.service.local.DezenaSorteioLotofacilServiceLocal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import smile.classification.LogisticRegression;

@Service
@Transactional(readOnly = true)
public class ClassificacaoLotofacilService implements ClassificacaoLotofacilServiceLocal {

	private static final int DEZENAS_POR_CONCURSO = 15;
	private static final int TOTAL_DEZENAS = 25;
	private static final int LIMITE_CONCURSOS = 5000;
	private static final int MINIMO_CONCURSOS = 120;
	private static final int JANELA_HISTORICO = 50;
	private static final double BASELINE_PERCENTUAL = 60.0;
	private static final int QUANTIDADE_ATRIBUTOS = 5;

	private final DezenaSorteioLotofacilServiceLocal dezenasService;

	public ClassificacaoLotofacilService(DezenaSorteioLotofacilServiceLocal dezenasService) {
		this.dezenasService = dezenasService;
	}

	@Override
	public ClassificacaoLotofacilDTO classificar(Integer concursoDe, Integer concursoAte) {
		DadosTreinamento dados = prepararDados(concursoDe, concursoAte);

		LogisticRegression modeloAvaliacao = LogisticRegression.binomial(
				dados.atributosTreino(), dados.resultadosTreino());
		double acuracia = calcularAcuracia(
				modeloAvaliacao, dados.atributosTeste(), dados.resultadosTeste());

		LogisticRegression modeloFinal = LogisticRegression.binomial(
				dados.todosAtributos(), dados.todosResultados());
		List<ClassificacaoDezenaDTO> classificacoes = IntStream.range(0, TOTAL_DEZENAS)
				.mapToObj(dezena -> classificarDezena(modeloFinal,
						criarAtributosParaConcurso(dados.presencas(), dados.presencas().length, dezena), dezena + 1))
				.sorted(Comparator.comparingDouble(ClassificacaoDezenaDTO::getProbabilidadePresencaPercentual)
						.reversed())
				.collect(Collectors.toList());

		ClassificacaoLotofacilDTO resultado = new ClassificacaoLotofacilDTO();
		resultado.setConcursoDe(dados.concursoDe());
		resultado.setConcursoAte(dados.concursoAte());
		resultado.setProximoConcurso(dados.concursoAte() + 1);
		resultado.setTotalConcursos(dados.presencas().length);
		resultado.setConcursosTreino(dados.primeiroConcursoTeste() - JANELA_HISTORICO);
		resultado.setConcursosTeste(dados.presencas().length - dados.primeiroConcursoTeste());
		resultado.setAcuraciaModeloPercentual(acuracia);
		resultado.setAcuraciaBaselinePercentual(BASELINE_PERCENTUAL);
		resultado.setClassificacoes(classificacoes);
		return resultado;
	}

	DadosTreinamento prepararDados(Integer concursoDe, Integer concursoAte) {
		validarPeriodo(concursoDe, concursoAte);
		List<DezenaSorteioLotofacilDTO> resultados = dezenasService.buscarDezenas(null,
				concursoDe.shortValue(), concursoAte.shortValue(), null, null,
				OrdenacaoDezenaLotofacilEnum.ASCENDENTE);
		boolean[][] presencas = organizarResultados(concursoDe, concursoAte, resultados);

		int primeiroConcursoTeste = JANELA_HISTORICO
				+ (int) Math.floor((presencas.length - JANELA_HISTORICO) * 0.7);
		double[][] atributosTreino = criarAtributos(presencas, JANELA_HISTORICO, primeiroConcursoTeste);
		int[] resultadosTreino = criarResultados(presencas, JANELA_HISTORICO, primeiroConcursoTeste);
		double[][] atributosTeste = criarAtributos(presencas, primeiroConcursoTeste, presencas.length);
		int[] resultadosTeste = criarResultados(presencas, primeiroConcursoTeste, presencas.length);
		double[][] todosAtributos = criarAtributos(presencas, JANELA_HISTORICO, presencas.length);
		int[] todosResultados = criarResultados(presencas, JANELA_HISTORICO, presencas.length);
		return new DadosTreinamento(concursoDe, concursoAte, primeiroConcursoTeste, presencas,
				atributosTreino, resultadosTreino, atributosTeste, resultadosTeste,
				todosAtributos, todosResultados);
	}

	private void validarPeriodo(Integer concursoDe, Integer concursoAte) {
		if (concursoDe == null || concursoAte == null
				|| concursoDe < 1 || concursoAte < concursoDe || concursoAte > Short.MAX_VALUE) {
			throw new LoteriaException("Informe uma faixa válida entre 1 e " + Short.MAX_VALUE + ".",
					HttpErrorStatusEnum.BAD_REQUEST);
		}
		int quantidade = concursoAte - concursoDe + 1;
		if (quantidade > LIMITE_CONCURSOS) {
			throw new LoteriaException("A análise aceita até " + LIMITE_CONCURSOS + " concursos por período.",
					HttpErrorStatusEnum.BAD_REQUEST);
		}
		if (quantidade < MINIMO_CONCURSOS) {
			throw new LoteriaException("Informe ao menos " + MINIMO_CONCURSOS
					+ " concursos consecutivos para treinar e avaliar o classificador.",
					HttpErrorStatusEnum.BAD_REQUEST);
		}
	}

	private boolean[][] organizarResultados(Integer concursoDe, Integer concursoAte,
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
				if (numeroConcurso < concursoDe || numeroConcurso > concursoAte
						|| dezena < 1 || dezena > TOTAL_DEZENAS) {
					throw new LoteriaException("A base contém dados inválidos no período.",
							HttpErrorStatusEnum.UNPROCESSABLE_ENTITY);
				}
				Set<Integer> dezenasConcurso = dezenasPorConcurso.computeIfAbsent(numeroConcurso,
						key -> new TreeSet<>());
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

		int totalConcursos = concursoAte - concursoDe + 1;
		boolean[][] presencas = new boolean[totalConcursos][TOTAL_DEZENAS];
		for (int indice = 0; indice < totalConcursos; indice++) {
			int numeroConcurso = concursoDe + indice;
			Set<Integer> dezenas = dezenasPorConcurso.get(numeroConcurso);
			if (dezenas == null) {
				throw new LoteriaException("O concurso " + numeroConcurso
						+ " não possui resultado salvo. Informe um período sem concursos ausentes.",
						HttpErrorStatusEnum.UNPROCESSABLE_ENTITY);
			}
			if (dezenas.size() != DEZENAS_POR_CONCURSO) {
				throw new LoteriaException("O concurso " + numeroConcurso
						+ " não possui exatamente 15 dezenas.",
						HttpErrorStatusEnum.UNPROCESSABLE_ENTITY);
			}
			for (Integer dezena : dezenas) {
				presencas[indice][dezena - 1] = true;
			}
		}
		return presencas;
	}

	private double[][] criarAtributos(boolean[][] presencas, int concursoInicial, int concursoFinal) {
		double[][] atributos = new double[(concursoFinal - concursoInicial) * TOTAL_DEZENAS][QUANTIDADE_ATRIBUTOS];
		int linha = 0;
		for (int concurso = concursoInicial; concurso < concursoFinal; concurso++) {
			for (int dezena = 0; dezena < TOTAL_DEZENAS; dezena++) {
				atributos[linha++] = criarAtributosParaConcurso(presencas, concurso, dezena);
			}
		}
		return atributos;
	}

	private int[] criarResultados(boolean[][] presencas, int concursoInicial, int concursoFinal) {
		int[] resultados = new int[(concursoFinal - concursoInicial) * TOTAL_DEZENAS];
		int linha = 0;
		for (int concurso = concursoInicial; concurso < concursoFinal; concurso++) {
			for (int dezena = 0; dezena < TOTAL_DEZENAS; dezena++) {
				resultados[linha++] = presencas[concurso][dezena] ? 1 : 0;
			}
		}
		return resultados;
	}

	private double[] criarAtributosParaConcurso(boolean[][] presencas, int concurso, int dezena) {
		double[] atributos = new double[QUANTIDADE_ATRIBUTOS];
		int[] janelas = { 10, 30, JANELA_HISTORICO };
		for (int indiceJanela = 0; indiceJanela < janelas.length; indiceJanela++) {
			int ocorrencias = 0;
			for (int indice = concurso - janelas[indiceJanela]; indice < concurso; indice++) {
				if (presencas[indice][dezena]) {
					ocorrencias++;
				}
			}
			atributos[indiceJanela] = (double) ocorrencias / janelas[indiceJanela];
		}

		int concursosDesdePresenca = 1;
		while (concursosDesdePresenca <= JANELA_HISTORICO
				&& !presencas[concurso - concursosDesdePresenca][dezena]) {
			concursosDesdePresenca++;
		}
		atributos[3] = (double) Math.min(concursosDesdePresenca, JANELA_HISTORICO)
				/ JANELA_HISTORICO;
		atributos[4] = (double) (dezena + 1) / TOTAL_DEZENAS;
		return atributos;
	}

	private double calcularAcuracia(LogisticRegression modelo, double[][] atributos, int[] resultados) {
		int acertos = 0;
		for (int indice = 0; indice < resultados.length; indice++) {
			if (modelo.predict(atributos[indice]) == resultados[indice]) {
				acertos++;
			}
		}
		return (double) acertos / resultados.length * 100;
	}

	private ClassificacaoDezenaDTO classificarDezena(LogisticRegression modelo, double[] atributos, int dezena) {
		double[] probabilidades = new double[modelo.numClasses()];
		int previsao = modelo.predict(atributos, probabilidades);
		int indicePresenca = IntStream.range(0, modelo.classes().length)
				.filter(indice -> modelo.classes()[indice] == 1)
				.findFirst()
				.orElseThrow(() -> new LoteriaException("O modelo não produziu a classe de presença.",
						HttpErrorStatusEnum.INTERNAL_ERROR));
		double probabilidadePresenca = probabilidades[indicePresenca] * 100;
		if (!Double.isFinite(probabilidadePresenca)) {
			throw new LoteriaException("O modelo produziu uma probabilidade inválida.",
					HttpErrorStatusEnum.INTERNAL_ERROR);
		}

		ClassificacaoDezenaDTO resultado = new ClassificacaoDezenaDTO();
		resultado.setDezena(dezena);
		resultado.setProbabilidadePresencaPercentual(probabilidadePresenca);
		resultado.setClassificacao(previsao == 1 ? "Presença provável" : "Ausência provável");
		return resultado;
	}

	static record DadosTreinamento(
			int concursoDe,
			int concursoAte,
			int primeiroConcursoTeste,
			boolean[][] presencas,
			double[][] atributosTreino,
			int[] resultadosTreino,
			double[][] atributosTeste,
			int[] resultadosTeste,
			double[][] todosAtributos,
			int[] todosResultados) {
	}
}
