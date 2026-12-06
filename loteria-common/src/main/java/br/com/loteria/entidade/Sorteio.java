package br.com.loteria.entidade;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.MappedSuperclass;

import br.com.loteria.enums.ModalidadeEnum;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@MappedSuperclass
public abstract class Sorteio extends BaseEntity {
	
	private static final long serialVersionUID = 1L;
	
	@Column(name = "NUMERO", nullable = false)
	private Short numero;
	
	@Column(name = "LOCALSORTEIO")
	private String localSorteio;

	@Column(name = "NOMEMUNICIPIOUFSORTEIO")
	private String nomeMunicipioUFSorteio;
	
	@Column(name = "DATAAPURACAO")
	private LocalDate dataApuracao;
	
	@Column(name = "DIAAPURACAO")
	private String diaApuracao;
	
	@Enumerated(EnumType.STRING)
	@Column(name = "MODALIDADE", nullable = false)
	private ModalidadeEnum modalidade;
	
}