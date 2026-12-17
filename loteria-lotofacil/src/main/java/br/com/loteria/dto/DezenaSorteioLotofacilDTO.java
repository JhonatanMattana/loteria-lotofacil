package br.com.loteria.dto;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(of = "id", callSuper = false)
public class DezenaSorteioLotofacilDTO extends DezenaSorteioDTO {
	
	private static final long serialVersionUID = 1L;

	public DezenaSorteioLotofacilDTO(Short numero, Byte dezena) {
		this.numeroConcurso = numero;
		setDezena(dezena);
	}

	public DezenaSorteioLotofacilDTO(Short numero, Byte dezena, Long id, Byte ordem,
			java.time.LocalDate data, Boolean ganhador, boolean acumulado) {
		this(numero, dezena);
		this.id = id;
		setOrdem(ordem);
		setDataSorteio(data);
		this.teveGanhadorPremioPrincipal = ganhador != null ? ganhador : !acumulado;
	}

	private Long id;
	private Short numeroConcurso;
	private Boolean teveGanhadorPremioPrincipal;

	private SorteioLotofacilDTO sorteioLotofacil;
	
}