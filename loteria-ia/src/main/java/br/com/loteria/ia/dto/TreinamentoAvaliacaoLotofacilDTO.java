package br.com.loteria.ia.dto;

public class TreinamentoAvaliacaoLotofacilDTO {

	private int concursoDe;
	private int concursoAte;
	private int totalConcursos;
	private int concursosTreino;
	private int concursosTeste;
	private AvaliacaoModeloDTO regressaoLogistica;
	private AvaliacaoModeloDTO randomForest;
	private AvaliacaoModeloDTO baselinePresenca;

	public int getConcursoDe() {
		return concursoDe;
	}

	public void setConcursoDe(int concursoDe) {
		this.concursoDe = concursoDe;
	}

	public int getConcursoAte() {
		return concursoAte;
	}

	public void setConcursoAte(int concursoAte) {
		this.concursoAte = concursoAte;
	}

	public int getTotalConcursos() {
		return totalConcursos;
	}

	public void setTotalConcursos(int totalConcursos) {
		this.totalConcursos = totalConcursos;
	}

	public int getConcursosTreino() {
		return concursosTreino;
	}

	public void setConcursosTreino(int concursosTreino) {
		this.concursosTreino = concursosTreino;
	}

	public int getConcursosTeste() {
		return concursosTeste;
	}

	public void setConcursosTeste(int concursosTeste) {
		this.concursosTeste = concursosTeste;
	}

	public AvaliacaoModeloDTO getRegressaoLogistica() {
		return regressaoLogistica;
	}

	public void setRegressaoLogistica(AvaliacaoModeloDTO regressaoLogistica) {
		this.regressaoLogistica = regressaoLogistica;
	}

	public AvaliacaoModeloDTO getRandomForest() {
		return randomForest;
	}

	public void setRandomForest(AvaliacaoModeloDTO randomForest) {
		this.randomForest = randomForest;
	}

	public AvaliacaoModeloDTO getBaselinePresenca() {
		return baselinePresenca;
	}

	public void setBaselinePresenca(AvaliacaoModeloDTO baselinePresenca) {
		this.baselinePresenca = baselinePresenca;
	}

	public static class AvaliacaoModeloDTO {

		private double acuraciaPercentual;
		private double precisaoPercentual;
		private double recallPercentual;
		private double f1Percentual;

		public double getAcuraciaPercentual() {
			return acuraciaPercentual;
		}

		public void setAcuraciaPercentual(double acuraciaPercentual) {
			this.acuraciaPercentual = acuraciaPercentual;
		}

		public double getPrecisaoPercentual() {
			return precisaoPercentual;
		}

		public void setPrecisaoPercentual(double precisaoPercentual) {
			this.precisaoPercentual = precisaoPercentual;
		}

		public double getRecallPercentual() {
			return recallPercentual;
		}

		public void setRecallPercentual(double recallPercentual) {
			this.recallPercentual = recallPercentual;
		}

		public double getF1Percentual() {
			return f1Percentual;
		}

		public void setF1Percentual(double f1Percentual) {
			this.f1Percentual = f1Percentual;
		}
	}
}
