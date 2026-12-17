package br.com.loteria.ia.dto;

import java.util.List;

public class AgrupamentoPadroesLotofacilDTO {
	public record Qualidade(double silhueta, double estabilidade, int amostra, double[] varianciaPorFamilia) {}
	private Qualidade qualidade;
	public Qualidade getQualidade() { return qualidade; }
	public void setQualidade(Qualidade valor) { qualidade = valor; }

	private int concursoDe;
	private int concursoAte;
	private int totalConcursos;
	private int concursosAusentes;
	private int quantidadeClusters;
	private List<Integer> exemplosConcursosAusentes;
	private List<ClusterDTO> clusters;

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

	public int getQuantidadeClusters() {
		return quantidadeClusters;
	}

	public void setQuantidadeClusters(int quantidadeClusters) {
		this.quantidadeClusters = quantidadeClusters;
	}

	public List<Integer> getExemplosConcursosAusentes() {
		return exemplosConcursosAusentes;
	}

	public void setExemplosConcursosAusentes(List<Integer> exemplosConcursosAusentes) {
		this.exemplosConcursosAusentes = exemplosConcursosAusentes;
	}

	public List<ClusterDTO> getClusters() {
		return clusters;
	}

	public void setClusters(List<ClusterDTO> clusters) {
		this.clusters = clusters;
	}

	public static class ClusterDTO {

		private int grupo;
		private int totalConcursos;
		private double percentualConcursos;
		private double somaMedia;
		private double imparesMedia;
		private double consecutivosMedia;
		private double primosMedia;
		private List<FaixaDTO> distribuicaoFaixas;
		private List<FrequenciaDezenaDTO> dezenasFrequentes;
		private List<Integer> concursosRepresentativos;

		public int getGrupo() {
			return grupo;
		}

		public void setGrupo(int grupo) {
			this.grupo = grupo;
		}

		public int getTotalConcursos() {
			return totalConcursos;
		}

		public void setTotalConcursos(int totalConcursos) {
			this.totalConcursos = totalConcursos;
		}

		public double getPercentualConcursos() {
			return percentualConcursos;
		}

		public void setPercentualConcursos(double percentualConcursos) {
			this.percentualConcursos = percentualConcursos;
		}

		public double getSomaMedia() {
			return somaMedia;
		}

		public void setSomaMedia(double somaMedia) {
			this.somaMedia = somaMedia;
		}

		public double getImparesMedia() {
			return imparesMedia;
		}

		public void setImparesMedia(double imparesMedia) {
			this.imparesMedia = imparesMedia;
		}

		public double getConsecutivosMedia() {
			return consecutivosMedia;
		}

		public void setConsecutivosMedia(double consecutivosMedia) {
			this.consecutivosMedia = consecutivosMedia;
		}

		public double getPrimosMedia() {
			return primosMedia;
		}

		public void setPrimosMedia(double primosMedia) {
			this.primosMedia = primosMedia;
		}

		public List<FaixaDTO> getDistribuicaoFaixas() {
			return distribuicaoFaixas;
		}

		public void setDistribuicaoFaixas(List<FaixaDTO> distribuicaoFaixas) {
			this.distribuicaoFaixas = distribuicaoFaixas;
		}

		public List<FrequenciaDezenaDTO> getDezenasFrequentes() {
			return dezenasFrequentes;
		}

		public void setDezenasFrequentes(List<FrequenciaDezenaDTO> dezenasFrequentes) {
			this.dezenasFrequentes = dezenasFrequentes;
		}

		public List<Integer> getConcursosRepresentativos() {
			return concursosRepresentativos;
		}

		public void setConcursosRepresentativos(List<Integer> concursosRepresentativos) {
			this.concursosRepresentativos = concursosRepresentativos;
		}
	}

	public static class FaixaDTO {

		private String faixa;
		private double mediaDezenas;

		public String getFaixa() {
			return faixa;
		}

		public void setFaixa(String faixa) {
			this.faixa = faixa;
		}

		public double getMediaDezenas() {
			return mediaDezenas;
		}

		public void setMediaDezenas(double mediaDezenas) {
			this.mediaDezenas = mediaDezenas;
		}
	}

	public static class FrequenciaDezenaDTO {

		private int dezena;
		private double percentual;

		public int getDezena() {
			return dezena;
		}

		public void setDezena(int dezena) {
			this.dezena = dezena;
		}

		public double getPercentual() {
			return percentual;
		}

		public void setPercentual(double percentual) {
			this.percentual = percentual;
		}
	}
}
