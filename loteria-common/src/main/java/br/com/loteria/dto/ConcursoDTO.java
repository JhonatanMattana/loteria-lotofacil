package br.com.loteria.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.MappedSuperclass;

import br.com.loteria.enums.ModalidadeEnum;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@MappedSuperclass
public abstract class ConcursoDTO extends BaseDTO {

	private static final long serialVersionUID = 1L;

	private Short numero;
	
	private boolean acumulado;
	
	private LocalDate dataProximoConcurso;
	
	private Short numeroConcursoAnterior;

	private Short numeroConcursoProximo;
	
	private ModalidadeEnum modalidade;
	
	private BigDecimal valorAcumuladoConcursoEspecial;
	
	private BigDecimal valorAcumuladoProximoConcurso;
	
	private BigDecimal valorArrecadado;
	
	private BigDecimal valorEstimadoProximoConcurso;
	
}
