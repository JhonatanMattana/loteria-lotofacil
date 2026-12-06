package br.com.loteria.entidade;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(of = "id", callSuper = false)
@Entity
@Table(name = "MUNICIPIOUFGANHADORLOTOFACIL")
public class MunicipioUFGanhadorLotofacil extends BaseEntity {

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "GANHADORES")
	private Integer ganhadores;

	@Column(name = "MUNICIPIO")
	private String municipio;

	@Column(name = "NOME_FANTASIA_UL")
	private String nomeFantasiaUL;

	@Column(name = "POSICAO")
	private Integer posicao;

	@Column(name = "SERIE")
	private String serie;

	@Column(name = "UF")
	private String uf;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(
			name = "ID_CONCURSOLOTOFACIL",
			nullable = false,
			foreignKey = @ForeignKey(name = "FK_MUNICIPIO_GANHADOR_CONCURSO_LOTOFACIL")
	)
	private ConcursoLotofacil concursoLotofacil;
}
