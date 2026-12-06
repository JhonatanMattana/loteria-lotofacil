package br.com.loteria.ia.service;

import br.com.loteria.enums.HttpErrorStatusEnum;
import br.com.loteria.exception.LoteriaException;
import br.com.loteria.ia.dto.TreinamentoAvaliacaoLotofacilDTO;
import br.com.loteria.ia.dto.TreinamentoAvaliacaoLotofacilDTO.AvaliacaoModeloDTO;
import br.com.loteria.ia.service.local.TreinamentoAvaliacaoLotofacilServiceLocal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import smile.base.cart.SplitRule;
import smile.classification.LogisticRegression;
import smile.classification.RandomForest;
import smile.data.DataFrame;
import smile.data.formula.Formula;
import smile.data.vector.BaseVector;
import smile.data.vector.DoubleVector;
import smile.data.vector.IntVector;

@Service
@Transactional(readOnly = true)
public class TreinamentoAvaliacaoLotofacilService implements TreinamentoAvaliacaoLotofacilServiceLocal {

	private static final int QUANTIDADE_ARVORES = 100;
	private static final int MAXIMA_PROFUNDIDADE = 20;
	private static final int MAXIMO_NOS = 100;
	private static final int TAMANHO_MINIMO_FOLHA = 5;
	private static final double SUBAMOSTRA = 0.7;
	private static final int BASELINE_PRESENCA = 1;
	private static final String COLUNA_RESPOSTA = "presenca";

	private final ClassificacaoLotofacilService classificacaoService;

	public TreinamentoAvaliacaoLotofacilService(ClassificacaoLotofacilService classificacaoService) {
		this.classificacaoService = classificacaoService;
	}

	@Override
	public TreinamentoAvaliacaoLotofacilDTO avaliar(Integer concursoDe, Integer concursoAte) {
		ClassificacaoLotofacilService.DadosTreinamento dados =
				classificacaoService.prepararDados(concursoDe, concursoAte);

		LogisticRegression regressao = LogisticRegression.binomial(
				dados.atributosTreino(), dados.resultadosTreino());
		AvaliacaoModeloDTO metricasRegressao = avaliarRegressao(
				regressao, dados.atributosTeste(), dados.resultadosTeste());

		DataFrame treino = criarDataFrame(dados.atributosTreino(), dados.resultadosTreino());
		RandomForest randomForest = RandomForest.fit(
				Formula.lhs(COLUNA_RESPOSTA),
				treino,
				QUANTIDADE_ARVORES,
				2,
				SplitRule.GINI,
				MAXIMA_PROFUNDIDADE,
				MAXIMO_NOS,
				TAMANHO_MINIMO_FOLHA,
				SUBAMOSTRA);
		AvaliacaoModeloDTO metricasRandomForest = avaliarRandomForest(
				randomForest, dados.atributosTeste(), dados.resultadosTeste());
		AvaliacaoModeloDTO metricasBaseline = avaliarBaseline(dados.resultadosTeste());

		TreinamentoAvaliacaoLotofacilDTO resultado = new TreinamentoAvaliacaoLotofacilDTO();
		resultado.setConcursoDe(dados.concursoDe());
		resultado.setConcursoAte(dados.concursoAte());
		resultado.setTotalConcursos(dados.presencas().length);
		resultado.setConcursosTreino(dados.primeiroConcursoTeste() - 50);
		resultado.setConcursosTeste(dados.presencas().length - dados.primeiroConcursoTeste());
		resultado.setRegressaoLogistica(metricasRegressao);
		resultado.setRandomForest(metricasRandomForest);
		resultado.setBaselinePresenca(metricasBaseline);
		return resultado;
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

	private AvaliacaoModeloDTO avaliarRegressao(
			LogisticRegression modelo, double[][] atributos, int[] resultados) {
		return calcularMetricas(atributos, resultados, (linha, indice) -> modelo.predict(linha));
	}

	private AvaliacaoModeloDTO avaliarRandomForest(
			RandomForest modelo, double[][] atributos, int[] resultados) {
		DataFrame teste = criarDataFrame(atributos, resultados);
		return calcularMetricas(atributos, resultados, (linha, indice) -> modelo.predict(teste.get(indice)));
	}

	private AvaliacaoModeloDTO avaliarBaseline(int[] resultados) {
		return calcularMetricas(new double[resultados.length][0], resultados,
				(linha, indice) -> BASELINE_PRESENCA);
	}

	private AvaliacaoModeloDTO calcularMetricas(
			double[][] atributos,
			int[] resultados,
			Preditor preditor) {
		if (resultados.length == 0 || atributos.length != resultados.length) {
			throw new LoteriaException("Não há concursos suficientes para avaliar os modelos.",
					HttpErrorStatusEnum.UNPROCESSABLE_ENTITY);
		}

		int verdadeirosPositivos = 0;
		int falsosPositivos = 0;
		int falsosNegativos = 0;
		int verdadeirosNegativos = 0;
		for (int indice = 0; indice < resultados.length; indice++) {
			int previsto = preditor.prever(atributos[indice], indice);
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

	@FunctionalInterface
	private interface Preditor {
		int prever(double[] atributos, int indice);
	}
}
