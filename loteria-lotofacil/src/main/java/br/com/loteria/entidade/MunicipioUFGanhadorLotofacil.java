package br.com.loteria.entidade;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.ForeignKey;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(of = "id", callSuper = false)
@Entity
@Table(name = "MUNICIPIOUFGANHADORLOTOFACIL", uniqueConstraints = {
		@UniqueConstraint(
				name = "UK_MUNICIPIO_GANHADOR_LOTOFACIL_POSICAO",
				columnNames = {"ID_CONCURSOLOTOFACIL", "POSICAO"})
})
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
