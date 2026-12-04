package br.com.loteria.entidade;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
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
@Table(name = "CONCURSOLOTOFACIL", uniqueConstraints = {
		@UniqueConstraint(
				name = "UK_CONCURSOLF_NUM_MODALIDADE",
	            columnNames = {"NUMERO", "MODALIDADE"})
})
public class ConcursoLotofacil extends Concurso {
	
	private static final long serialVersionUID = 1L;
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "TEVE_GANHADOR_PREMIO_PRINCIPAL")
	private Boolean teveGanhadorPremioPrincipal;

	@OneToMany(mappedBy = "concursoLotofacil", cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("faixa ASC")
	private List<ListaRateioPremioLotofacil> listaRateioPremioLotofacil;

	@OneToMany(mappedBy = "concursoLotofacil", cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("posicao ASC")
	private List<MunicipioUFGanhadorLotofacil> listaMunicipioUFGanhadores;

	@OneToOne(
	    mappedBy = "concursoLotofacil",
	    fetch = FetchType.LAZY,
	    cascade = CascadeType.ALL,
	    orphanRemoval = true,
	    optional = true
	)
	private SorteioLotofacil sorteioLotofacil;

	public void addRateioPremioLotofacil(ListaRateioPremioLotofacil rateioPremio) {
		if (listaRateioPremioLotofacil == null) {
			listaRateioPremioLotofacil = new ArrayList<>();
		}
		rateioPremio.setConcursoLotofacil(this);
		listaRateioPremioLotofacil.add(rateioPremio);
	}

	public void addMunicipioUFGanhador(MunicipioUFGanhadorLotofacil municipioUFGanhador) {
		if (listaMunicipioUFGanhadores == null) {
			listaMunicipioUFGanhadores = new ArrayList<>();
		}
		municipioUFGanhador.setConcursoLotofacil(this);
		listaMunicipioUFGanhadores.add(municipioUFGanhador);
	}
}