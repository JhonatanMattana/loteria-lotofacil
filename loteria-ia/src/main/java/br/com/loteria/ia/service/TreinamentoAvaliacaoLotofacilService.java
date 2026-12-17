package br.com.loteria.ia.service;

import br.com.loteria.enums.HttpErrorStatusEnum;
import br.com.loteria.exception.LoteriaException;
import br.com.loteria.ia.dto.TreinamentoAvaliacaoLotofacilDTO;
import br.com.loteria.ia.dto.TreinamentoAvaliacaoLotofacilDTO.AvaliacaoModeloDTO;
import br.com.loteria.ia.service.local.TreinamentoAvaliacaoLotofacilServiceLocal;
import org.springframework.stereotype.Service;
import java.util.Arrays;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Semaphore;
import java.util.stream.LongStream;
import smile.base.cart.SplitRule;
import smile.classification.LogisticRegression;
import smile.classification.RandomForest;
import smile.data.DataFrame;
import smile.data.formula.Formula;
import smile.data.vector.BaseVector;
import smile.data.vector.DoubleVector;
import smile.data.vector.IntVector;

@Service
public class TreinamentoAvaliacaoLotofacilService implements TreinamentoAvaliacaoLotofacilServiceLocal {

	private static final int QUANTIDADE_ARVORES = 100;
	private static final int MAXIMA_PROFUNDIDADE = 20;
	private static final int MAXIMO_NOS = 100;
	private static final int TAMANHO_MINIMO_FOLHA = 5;
	private static final double SUBAMOSTRA = 0.7;
	private static final int BASELINE_PRESENCA = 1;
	private static final String COLUNA_RESPOSTA = "presenca";

	private final ClassificacaoLotofacilService classificacaoService;
	private final ConcurrentHashMap<String, CompletableFuture<TreinamentoAvaliacaoLotofacilDTO>> emCurso =
			new ConcurrentHashMap<>();
	private final Semaphore vagas = new Semaphore(2);
	private volatile Concluido recente;
	private record Concluido(String chave, TreinamentoAvaliacaoLotofacilDTO resultado) {}

	public TreinamentoAvaliacaoLotofacilService(ClassificacaoLotofacilService classificacaoService) {
		this.classificacaoService = classificacaoService;
	}

	@Override
	public TreinamentoAvaliacaoLotofacilDTO avaliar(Integer concursoDe, Integer concursoAte) {
		ClassificacaoLotofacilService.DadosTreinamento dados =
				classificacaoService.prepararDados(concursoDe, concursoAte);

		String hash = AvaliacaoTemporal.hash(dados.presencas());
		String chave = AvaliacaoTemporal.VERSAO + ":" + AvaliacaoTemporal.SEMENTE + ":" + concursoDe + ":" + concursoAte + ":" + hash;
		var tarefa = new CompletableFuture<TreinamentoAvaliacaoLotofacilDTO>();
		var existente = emCurso.putIfAbsent(chave, tarefa);
		if (existente != null) {
			try {
				return existente.join();
			} catch (CompletionException e) {
				if (e.getCause() instanceof RuntimeException causa) throw causa;
				throw e;
			}
		}
		try {
			var cache = recente;
			if (cache != null && cache.chave().equals(chave)) {
				tarefa.complete(cache.resultado());
				return cache.resultado();
			}
			if (!vagas.tryAcquire()) throw new LoteriaException("Treinos ocupados. Tente novamente em instantes.",
					HttpErrorStatusEnum.TOO_MANY_REQUESTS);
			try {
				var resultado = calcular(dados, hash);
				recente = new Concluido(chave, resultado);
				tarefa.complete(resultado);
				return resultado;
			} finally {
				vagas.release();
			}
		} catch (RuntimeException | Error e) {
			tarefa.completeExceptionally(e);
			throw e;
		} finally {
			emCurso.remove(chave, tarefa);
		}
	}

	TreinamentoAvaliacaoLotofacilDTO calcular(ClassificacaoLotofacilService.DadosTreinamento dados, String hash) {
		var temporal = new AvaliacaoTemporal();
		int n = dados.presencas().length - dados.primeiroConcursoTeste();
		int[] cortes = new int[3];
		var previstosLog = new int[n * 25];
		var previstosRf = new int[n * 25];
		// A fórmula do Smile exige a coluna de resposta no esquema. A previsão recebe zeros,
		// mantendo os resultados reais separados até a apuração das métricas.
		var teste = criarDataFrame(dados.atributosTeste(), new int[n * 25]);
		double[] perdas = new double[5];
		for (int bloco = 0; bloco < 3; bloco++) {
			int inicio = n * bloco / 3;
			int fim = n * (bloco + 1) / 3;
			int limite = dados.atributosTreino().length + inicio * 25;
			cortes[bloco] = dados.concursoDe() + dados.primeiroConcursoTeste() + inicio;
			var x = Arrays.copyOf(dados.todosAtributos(), limite);
			var y = Arrays.copyOf(dados.todosResultados(), limite);
			var logistica = LogisticRegression.binomial(x, y);
			if (bloco < 2) avaliarAtributos(dados, inicio, fim, x, y, perdas);
			var floresta = RandomForest.fit(Formula.lhs(COLUNA_RESPOSTA), criarDataFrame(x, y),
					QUANTIDADE_ARVORES, 2, SplitRule.GINI, MAXIMA_PROFUNDIDADE, MAXIMO_NOS,
					TAMANHO_MINIMO_FOLHA, SUBAMOSTRA, null,
					LongStream.range(0, QUANTIDADE_ARVORES).map(i -> AvaliacaoTemporal.SEMENTE + i));
			for (int i = inicio; i < fim; i++) {
				double[][] p = new double[4][25];
				double[] prob = new double[2];
				for (int d = 0; d < 25; d++) {
					int linha = i * 25 + d;
					double[] atributos = dados.atributosTeste()[linha];
					previstosLog[linha] = logistica.predict(atributos, prob);
					p[0][d] = prob[1];
					previstosRf[linha] = floresta.predict(teste.get(linha), prob);
					p[1][d] = prob[1];
					p[2][d] = (atributos[2] * 50 + 6) / 60;
					p[3][d] = 0.6;
				}
				int alvo = dados.primeiroConcursoTeste() + i;
				temporal.registrar(dados.concursoDe() + alvo, cortes[bloco] - 1, p, dados.presencas()[alvo]);
			}
		}
		var metricasRegressao = calcularMetricas(dados.resultadosTeste(), i -> previstosLog[i]);
		var metricasRandomForest = calcularMetricas(dados.resultadosTeste(), i -> previstosRf[i]);
		AvaliacaoModeloDTO metricasBaseline = calcularMetricas(dados.resultadosTeste(), i -> BASELINE_PRESENCA);

		TreinamentoAvaliacaoLotofacilDTO resultado = new TreinamentoAvaliacaoLotofacilDTO();
		resultado.setConcursoDe(dados.concursoDe());
		resultado.setConcursoAte(dados.concursoAte());
		resultado.setTotalConcursos(dados.presencas().length);
		resultado.setConcursosTreino(dados.primeiroConcursoTeste() - 50);
		resultado.setConcursosTeste(dados.presencas().length - dados.primeiroConcursoTeste());
		resultado.setRegressaoLogistica(metricasRegressao);
		resultado.setRandomForest(metricasRandomForest);
		resultado.setBaselinePresenca(metricasBaseline);
		var progressivo = temporal.resumo(0, 2 * n / 3);
		var sensibilidade = new java.util.ArrayList<TreinamentoAvaliacaoLotofacilDTO.Sensibilidade>();
		String[] nomes = {"Janela 10", "Janela 30", "Janela 50", "Atraso", "Identidade da dezena"};
		for (int j = 0; j < perdas.length; j++) {
			double brier = perdas[j] / ((2 * n / 3) * 25);
			sensibilidade.add(new TreinamentoAvaliacaoLotofacilDTO.Sensibilidade(
					nomes[j], brier, brier - progressivo.get(0).brier()));
		}
		resultado.setValidacao(new TreinamentoAvaliacaoLotofacilDTO.Validacao(
				AvaliacaoTemporal.VERSAO, hash, AvaliacaoTemporal.SEMENTE, AvaliacaoTemporal.PARAMETROS,
				cortes, cortes[2], progressivo, temporal.resumo(2 * n / 3, n), sensibilidade));
		resultado.setPrevisoes(temporal.previsoes());
		int[] mascaras = new int[dados.presencas().length];
		for (int i = 0; i < mascaras.length; i++) {
			for (int d = 0; d < 25; d++) {
				if (dados.presencas()[i][d]) mascaras[i] |= 1 << d;
			}
		}
		resultado.setMascaras(mascaras);
		return resultado;
	}

	// As variantes são diagnósticos nos blocos internos. Nenhuma escolhe o modelo da reserva.
	private void avaliarAtributos(ClassificacaoLotofacilService.DadosTreinamento dados, int inicio, int fim,
			double[][] x, int[] y, double[] perdas) {
		double[][] reduzido = new double[x.length][perdas.length - 1];
		double[] teste = new double[perdas.length - 1];
		double[] prob = new double[2];
		for (int j = 0; j < perdas.length; j++) {
			for (int i = 0; i < x.length; i++) semColuna(x[i], reduzido[i], j);
			var modelo = LogisticRegression.binomial(reduzido, y);
			for (int i = inicio * 25; i < fim * 25; i++) {
				semColuna(dados.atributosTeste()[i], teste, j);
				modelo.predict(teste, prob);
				double erro = prob[1] - dados.resultadosTeste()[i];
				perdas[j] += erro * erro;
			}
		}
	}

	private void semColuna(double[] origem, double[] destino, int coluna) {
		System.arraycopy(origem, 0, destino, 0, coluna);
		System.arraycopy(origem, coluna + 1, destino, coluna, destino.length - coluna);
	}

	private DataFrame criarDataFrame(double[][] atributos, int[] resultados) {
		if (atributos.length == 0 || atributos.length != resultados.length) {
			throw new LoteriaException("Os dados de treinamento do modelo estão incompletos.",
					HttpErrorStatusEnum.INTERNAL_ERROR);
		}
		int quantidadeAtributos = atributos[0].length;
		BaseVector[] colunas = new BaseVector[quantidadeAtributos + 1];
		for (int coluna = 0; coluna < quantidadeAtributos; coluna++) {
			double[] valores = new double[atributos.length];
			for (int linha = 0; linha < atributos.length; linha++) {
				if (atributos[linha].length != quantidadeAtributos) {
					throw new LoteriaException("Os atributos de treinamento possuem dimensões inconsistentes.",
							HttpErrorStatusEnum.INTERNAL_ERROR);
				}
				valores[linha] = atributos[linha][coluna];
			}
			colunas[coluna] = DoubleVector.of("atributo" + coluna, valores);
		}
		colunas[quantidadeAtributos] = IntVector.of(COLUNA_RESPOSTA, resultados);
		return DataFrame.of(colunas).factorize(COLUNA_RESPOSTA);
	}

	private AvaliacaoModeloDTO calcularMetricas(int[] resultados, java.util.function.IntUnaryOperator preditor) {
		if (resultados.length == 0) {
			throw new LoteriaException("Não há concursos suficientes para avaliar os modelos.",
					HttpErrorStatusEnum.UNPROCESSABLE_ENTITY);
		}

		int verdadeirosPositivos = 0;
		int falsosPositivos = 0;
		int falsosNegativos = 0;
		int verdadeirosNegativos = 0;
		for (int indice = 0; indice < resultados.length; indice++) {
			int previsto = preditor.applyAsInt(indice);
			int real = resultados[indice];
			if ((previsto != 0 && previsto != 1) || (real != 0 && real != 1)) {
				throw new LoteriaException("O modelo produziu uma classe inválida durante a avaliação.",
						HttpErrorStatusEnum.INTERNAL_ERROR);
			}
			if (previsto == 1 && real == 1) {
				verdadeirosPositivos++;
			} else if (previsto == 1) {
				falsosPositivos++;
			} else if (real == 1) {
				falsosNegativos++;
			} else {
				verdadeirosNegativos++;
			}
		}

		double precisao = dividir(verdadeirosPositivos, verdadeirosPositivos + falsosPositivos);
		double recall = dividir(verdadeirosPositivos, verdadeirosPositivos + falsosNegativos);
		double f1 = precisao + recall == 0 ? 0 : 2 * precisao * recall / (precisao + recall);
		AvaliacaoModeloDTO resultado = new AvaliacaoModeloDTO();
		resultado.setAcuraciaPercentual(dividir(
				verdadeirosPositivos + verdadeirosNegativos, resultados.length) * 100);
		resultado.setPrecisaoPercentual(precisao * 100);
		resultado.setRecallPercentual(recall * 100);
		resultado.setF1Percentual(f1 * 100);
		return resultado;
	}

	private double dividir(int numerador, int denominador) {
		return denominador == 0 ? 0 : (double) numerador / denominador;
	}
}
