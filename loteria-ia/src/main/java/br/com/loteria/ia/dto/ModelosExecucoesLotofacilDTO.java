package br.com.loteria.ia.dto;

import java.time.LocalDateTime;
import java.util.List;

public class ModelosExecucoesLotofacilDTO {

	private List<ModeloDTO> modelos;
	private List<ExecucaoDTO> execucoes;

	public List<ModeloDTO> getModelos() {
		return modelos;
	}

	public void setModelos(List<ModeloDTO> modelos) {
		this.modelos = modelos;
	}

	public List<ExecucaoDTO> getExecucoes() {
		return execucoes;
	}

	public void setExecucoes(List<ExecucaoDTO> execucoes) {
		this.execucoes = execucoes;
	}

	public static class ModeloDTO {

		private String codigo;
		private String nome;
		private String tipo;
		private String biblioteca;
		private String descricao;

		public ModeloDTO() {
		}

		public ModeloDTO(String codigo, String nome, String tipo, String biblioteca, String descricao) {
			this.codigo = codigo;
			this.nome = nome;
			this.tipo = tipo;
			this.biblioteca = biblioteca;
			this.descricao = descricao;
		}

		public String getCodigo() {
			return codigo;
		}

		public String getNome() {
			return nome;
		}

		public String getTipo() {
			return tipo;
		}

		public String getBiblioteca() {
			return biblioteca;
		}

		public String getDescricao() {
			return descricao;
		}
	}

	public static class ExecucaoDTO {

		private long id;
		private LocalDateTime dataExecucao;
		private TreinamentoAvaliacaoLotofacilDTO avaliacao;

		public long getId() {
			return id;
		}

		public void setId(long id) {
			this.id = id;
		}

		public LocalDateTime getDataExecucao() {
			return dataExecucao;
		}

		public void setDataExecucao(LocalDateTime dataExecucao) {
			this.dataExecucao = dataExecucao;
		}

		public TreinamentoAvaliacaoLotofacilDTO getAvaliacao() {
			return avaliacao;
		}

		public void setAvaliacao(TreinamentoAvaliacaoLotofacilDTO avaliacao) {
			this.avaliacao = avaliacao;
		}
	}
}
