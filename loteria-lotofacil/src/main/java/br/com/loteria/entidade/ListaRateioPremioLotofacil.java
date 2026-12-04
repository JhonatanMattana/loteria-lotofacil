package br.com.loteria.entidade;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(of = "id", callSuper = false)
@Entity
@Table(name = "LISTARATEIOPREMIOLOTOFACIL", uniqueConstraints = {
		@UniqueConstraint(
				name = "UK_RATEIOPREMIO_LOTOFACIL_FAIXA",
				columnNames = {"ID_CONCURSOLOTOFACIL", "FAIXA"})
})
public class ListaRateioPremioLotofacil extends ListaRateioPremio {

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(
			name = "ID_CONCURSOLOTOFACIL",
			nullable = false,
			foreignKey = @ForeignKey(name = "FK_RATEIO_PREMIO_CONCURSO_LOTOFACIL")
	)
	private ConcursoLotofacil concursoLotofacil;
}
