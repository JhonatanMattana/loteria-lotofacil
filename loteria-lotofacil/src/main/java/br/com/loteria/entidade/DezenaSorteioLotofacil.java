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
@Table(name = "DEZENASORTEIOLOTOFACIL", uniqueConstraints = {
        @UniqueConstraint(
            name = "UK_DEZENA_SORTEIO",
            columnNames = {"ID_SORTEIOLOTOFACIL", "DEZENA"})
})
public class DezenaSorteioLotofacil extends DezenaSorteio {

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(
	    name = "ID_SORTEIOLOTOFACIL",
	    nullable = false,
	    foreignKey = @ForeignKey(name = "FK_DEZENA_SORTEIO_LOTOFACIL")
	)
	private SorteioLotofacil sorteioLotofacil;

}