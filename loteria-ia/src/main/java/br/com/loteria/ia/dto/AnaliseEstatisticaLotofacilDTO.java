package br.com.loteria.ia.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public class AnaliseEstatisticaLotofacilDTO {

	private int concursoDe;
	private int concursoAte;
	private int totalConcursos;
	private int concursosAusentes;
	private List<Integer> exemplosConcursosAusentes;
	private double probabilidadeTeoricaDezena;
	private double mediaSoma;
	private double medianaSoma;
	private double desvioPadraoSoma;
	private int somaMinima;
	private int somaMaxima;
	private double mediaPares;
	private double desvioPadraoPares;
	private List<FrequenciaDezenaDTO> frequenciaDezenas;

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

	public double getProbabilidadeTeoricaDezena() {
		return probabilidadeTeoricaDezena;
	}

	public void setProbabilidadeTeoricaDezena(double probabilidadeTeoricaDezena) {
		this.probabilidadeTeoricaDezena = probabilidadeTeoricaDezena;
	}

	public double getMediaSoma() {
		return mediaSoma;
	}

	public void setMediaSoma(double mediaSoma) {
		this.mediaSoma = mediaSoma;
	}

	public double getMedianaSoma() {
		return medianaSoma;
	}

	public void setMedianaSoma(double medianaSoma) {
		this.medianaSoma = medianaSoma;
	}

	public double getDesvioPadraoSoma() {
		return desvioPadraoSoma;
	}

	public void setDesvioPadraoSoma(double desvioPadraoSoma) {
		this.desvioPadraoSoma = desvioPadraoSoma;
	}

	public int getSomaMinima() {
		return somaMinima;
	}

	public void setSomaMinima(int somaMinima) {
		this.somaMinima = somaMinima;
	}

	public int getSomaMaxima() {
		return somaMaxima;
	}

	public void setSomaMaxima(int somaMaxima) {
		this.somaMaxima = somaMaxima;
	}

	public double getMediaPares() {
		return mediaPares;
	}

	public void setMediaPares(double mediaPares) {
		this.mediaPares = mediaPares;
	}

	public double getDesvioPadraoPares() {
		return desvioPadraoPares;
	}

	public void setDesvioPadraoPares(double desvioPadraoPares) {
		this.desvioPadraoPares = desvioPadraoPares;
	}

	public List<FrequenciaDezenaDTO> getFrequenciaDezenas() {
		return frequenciaDezenas;
	}

	public void setFrequenciaDezenas(List<FrequenciaDezenaDTO> frequenciaDezenas) {
		this.frequenciaDezenas = frequenciaDezenas;
	}

	public static class FrequenciaDezenaDTO {

		private int dezena;
		private int ocorrencias;
		private double percentualObservado;
		private double ocorrenciasEsperadas;
		private int limiteInferior95;
		private int limiteSuperior95;
		private double desvioPadronizado;
		private double pValorAjustado;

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

		public double getOcorrenciasEsperadas() {
			return ocorrenciasEsperadas;
		}

		public void setOcorrenciasEsperadas(double ocorrenciasEsperadas) {
			this.ocorrenciasEsperadas = ocorrenciasEsperadas;
		}

		public int getLimiteInferior95() {
			return limiteInferior95;
		}

		public void setLimiteInferior95(int limiteInferior95) {
			this.limiteInferior95 = limiteInferior95;
		}

		public int getLimiteSuperior95() {
			return limiteSuperior95;
		}

		public void setLimiteSuperior95(int limiteSuperior95) {
			this.limiteSuperior95 = limiteSuperior95;
		}

		public double getDesvioPadronizado() {
			return desvioPadronizado;
		}

		public void setDesvioPadronizado(double desvioPadronizado) {
			this.desvioPadronizado = desvioPadronizado;
		}

		@JsonProperty("pValorAjustado")
		public double getPValorAjustado() {
			return pValorAjustado;
		}

		@JsonProperty("pValorAjustado")
		public void setPValorAjustado(double pValorAjustado) {
			this.pValorAjustado = pValorAjustado;
		}
	}
}
