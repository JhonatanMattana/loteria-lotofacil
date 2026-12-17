package br.com.loteria.ia.dto;

import java.util.List;

public class RegressaoTendenciasLotofacilDTO {

	private int concursoDe;
	private int concursoAte;
	private int totalConcursos;
	private int concursosAusentes;
	private List<Integer> exemplosConcursosAusentes;
	private List<TendenciaDezenaDTO> tendencias;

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

	public int getConcursosAusentes() {
		return concursosAusentes;
	}

	public void setConcursosAusentes(int concursosAusentes) {
		this.concursosAusentes = concursosAusentes;
	}

	public List<Integer> getExemplosConcursosAusentes() {
		return exemplosConcursosAusentes;
	}

	public void setExemplosConcursosAusentes(List<Integer> exemplosConcursosAusentes) {
		this.exemplosConcursosAusentes = exemplosConcursosAusentes;
	}

	public List<TendenciaDezenaDTO> getTendencias() {
		return tendencias;
	}

	public void setTendencias(List<TendenciaDezenaDTO> tendencias) {
		this.tendencias = tendencias;
	}

	public static class TendenciaDezenaDTO {

		private int dezena;
		private int ocorrencias;
		private double percentualObservado;
		private double variacaoPor100Concursos;
		private double rQuadrado;
		private String classificacao;
		private double limiteInferior;
		private double limiteSuperior;
		public double getLimiteInferior() { return limiteInferior; }
		public double getLimiteSuperior() { return limiteSuperior; }
		public void setLimiteInferior(double valor) { limiteInferior = valor; }
		public void setLimiteSuperior(double valor) { limiteSuperior = valor; }

		public int getDezena() {
			return dezena;
		}

		public void setDezena(int dezena) {
			this.dezena = dezena;
		}

		public int getOcorrencias() {
			return ocorrencias;
		}

		public void setOcorrencias(int ocorrencias) {
			this.ocorrencias = ocorrencias;
		}

		public double getPercentualObservado() {
			return percentualObservado;
		}

		public void setPercentualObservado(double percentualObservado) {
			this.percentualObservado = percentualObservado;
		}

		public double getVariacaoPor100Concursos() {
			return variacaoPor100Concursos;
		}

		public void setVariacaoPor100Concursos(double variacaoPor100Concursos) {
			this.variacaoPor100Concursos = variacaoPor100Concursos;
		}

		public double getrQuadrado() {
			return rQuadrado;
		}

		public void setrQuadrado(double rQuadrado) {
			this.rQuadrado = rQuadrado;
		}

		public String getClassificacao() {
			return classificacao;
		}

		public void setClassificacao(String classificacao) {
			this.classificacao = classificacao;
		}
	}
}
