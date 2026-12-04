package br.com.loteria.entidade;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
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
@Table(name = "SORTEIOLOTOFACIL", uniqueConstraints = {
		@UniqueConstraint(
				name = "UK_SORTEIOLF_NUMERO_MODALIDADE",
	            columnNames = {"NUMERO", "MODALIDADE"})
})
public class SorteioLotofacil extends Sorteio {
	
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@OneToMany(mappedBy = "sorteioLotofacil", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<DezenaSorteioLotofacil> dezenasLotofacil;
	
	@OneToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(
	    name = "ID_CONCURSOLOTOFACIL",
	    foreignKey = @ForeignKey(name = "FK_Sorteio_Concurso"),
	    nullable = false,
	    unique = true
	)
	private ConcursoLotofacil concursoLotofacil;
	
	public void addDezenasLotofacil(DezenaSorteioLotofacil dezena) {
		if (this.dezenasLotofacil == null) {
			this.dezenasLotofacil = new ArrayList<>();
		}
		dezena.setSorteioLotofacil(this);
		this.dezenasLotofacil.add(dezena);
	}
	
	public void removeDezena(DezenaSorteioLotofacil dezena) {
	    dezena.setSorteioLotofacil(null);
	    this.dezenasLotofacil.remove(dezena);
	}

}