package br.com.loteria.ia.entidade;

import java.time.LocalDateTime;

import br.com.loteria.entidade.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

@Entity
@Table(name = "IA_EXECUCAO_AVALIACAO_LOTOFACIL", indexes = {
		@Index(name = "IDX_IA_EXEC_LOTO_USR_DATA", columnList = "USUARIO_LOGIN, DATA_EXECUCAO")
})
public class ExecucaoAvaliacaoLotofacil extends BaseEntity {

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "USUARIO_LOGIN", nullable = false, length = 255)
	private String usuarioLogin;

	@Column(name = "DATA_EXECUCAO", nullable = false)
	private LocalDateTime dataExecucao;

	@Column(name = "RESULTADO_JSON", nullable = false, columnDefinition = "TEXT")
	private String resultadoJson;

	@Column(name = "PREVISOES_JSON", columnDefinition = "LONGTEXT")
	private String previsoesJson;

	public void setPrevisoesJson(String previsoesJson) { this.previsoesJson = previsoesJson; }

	public ExecucaoAvaliacaoLotofacil(Long id, String usuarioLogin, LocalDateTime dataExecucao, String resultadoJson) {
		this(usuarioLogin, dataExecucao, resultadoJson);
		this.id = id;
	}

	protected ExecucaoAvaliacaoLotofacil() {
	}

	public ExecucaoAvaliacaoLotofacil(String usuarioLogin, LocalDateTime dataExecucao, String resultadoJson) {
		this.usuarioLogin = usuarioLogin;
		this.dataExecucao = dataExecucao;
		this.resultadoJson = resultadoJson;
	}

	public Long getId() {
		return id;
	}

	public String getUsuarioLogin() {
		return usuarioLogin;
	}

	public LocalDateTime getDataExecucao() {
		return dataExecucao;
	}

	public String getResultadoJson() {
		return resultadoJson;
	}
}
