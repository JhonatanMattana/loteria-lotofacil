package br.com.loteria.ia.dto;

import java.util.List;

public class ClassificacaoLotofacilDTO {

	private int concursoDe;
	private int concursoAte;
	private int proximoConcurso;
	private int totalConcursos;
	private int concursosTreino;
	private int concursosTeste;
	private double acuraciaModeloPercentual;
	private double acuraciaBaselinePercentual;
	private List<ClassificacaoDezenaDTO> classificacoes;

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

	public int getProximoConcurso() {
		return proximoConcurso;
	}

	public void setProximoConcurso(int proximoConcurso) {
		this.proximoConcurso = proximoConcurso;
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

	public double getAcuraciaModeloPercentual() {
		return acuraciaModeloPercentual;
	}

	public void setAcuraciaModeloPercentual(double acuraciaModeloPercentual) {
		this.acuraciaModeloPercentual = acuraciaModeloPercentual;
	}

	public double getAcuraciaBaselinePercentual() {
		return acuraciaBaselinePercentual;
	}

	public void setAcuraciaBaselinePercentual(double acuraciaBaselinePercentual) {
		this.acuraciaBaselinePercentual = acuraciaBaselinePercentual;
	}

	public List<ClassificacaoDezenaDTO> getClassificacoes() {
		return classificacoes;
	}

	public void setClassificacoes(List<ClassificacaoDezenaDTO> classificacoes) {
		this.classificacoes = classificacoes;
	}

	public static class ClassificacaoDezenaDTO {

		private int dezena;
		private double probabilidadePresencaPercentual;
		private String classificacao;

		public int getDezena() {
			return dezena;
		}

		public void setDezena(int dezena) {
			this.dezena = dezena;
		}

		public double getProbabilidadePresencaPercentual() {
			return probabilidadePresencaPercentual;
		}

		public void setProbabilidadePresencaPercentual(double probabilidadePresencaPercentual) {
			this.probabilidadePresencaPercentual = probabilidadePresencaPercentual;
		}

		public String getClassificacao() {
			return classificacao;
		}

		public void setClassificacao(String classificacao) {
			this.classificacao = classificacao;
		}
	}
}
