package br.com.loteria.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.OptBoolean;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import br.com.loteria.enums.ModalidadeEnum;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@EqualsAndHashCode( of = { "numero" } )
@JsonIgnoreProperties(ignoreUnknown = true)
public class BaixarResultadoDTO implements Serializable {

	private static final long serialVersionUID = 1L;
	
	private Short numero;
    private String previaId;
	
	private boolean acumulado;
	
    private List<Byte> listaDezenas;
    
    private List<Byte> dezenasSorteadasOrdemSorteio;
    
    private ModalidadeEnum modalidade;
    
    @JsonFormat(pattern = "dd/MM/yyyy", timezone = "UTC", lenient = OptBoolean.FALSE)
	private Date dataProximoConcurso;
    
    @JsonFormat(pattern = "dd/MM/yyyy", timezone = "UTC", lenient = OptBoolean.FALSE)
    private Date dataApuracao;
    
    private String diaApuracao;
	
	private Short numeroConcursoAnterior;

	private Short numeroConcursoProximo;
	
	private BigDecimal valorAcumuladoConcursoEspecial;
	
	private BigDecimal valorAcumuladoProximoConcurso;
	
	private BigDecimal valorArrecadado;
	
	private BigDecimal valorEstimadoProximoConcurso;
	
	private String localSorteio;
	
	private String nomeMunicipioUFSorteio;

	private List<ListaRateioPremioDTO> listaRateioPremio;

	private List<MunicipioUFGanhadorDTO> listaMunicipioUFGanhadores;

	public Boolean getTeveGanhadorPremioPrincipal() {
		if (listaRateioPremio == null) {
			return acumulado ? Boolean.FALSE : Boolean.TRUE;
		}

		return listaRateioPremio.stream()
				.filter(rateio -> Integer.valueOf(1).equals(rateio.getFaixa()))
				.map(ListaRateioPremioDTO::getNumeroDeGanhadores)
				.filter(numeroDeGanhadores -> numeroDeGanhadores != null)
				.findFirst()
				.map(numeroDeGanhadores -> numeroDeGanhadores > 0)
				.orElse(!acumulado);
	}
	
}