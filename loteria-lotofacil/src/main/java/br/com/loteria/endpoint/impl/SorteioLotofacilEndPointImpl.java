package br.com.loteria.endpoint.impl;

import br.com.loteria.dto.SorteioLotofacilDTO;
import br.com.loteria.service.local.SorteioLotofacilServiceLocal;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sorteio-lotofacil")
public class SorteioLotofacilEndPointImpl {

	private final SorteioLotofacilServiceLocal sorteioLotofacilService;

	public SorteioLotofacilEndPointImpl(SorteioLotofacilServiceLocal sorteioLotofacilService) {
		this.sorteioLotofacilService = sorteioLotofacilService;
	}

	@GetMapping("/buscar-por-numero")
	public ResponseEntity<SorteioLotofacilDTO> buscarSorteioPorNumero(
			@RequestParam Short numeroConcurso) {
		return ResponseEntity.ok(sorteioLotofacilService.buscarSorteioPorNumero(numeroConcurso));
	}

	@GetMapping("/buscar-ultimo-sorteio")
	public ResponseEntity<SorteioLotofacilDTO> buscarUltimoSorteioRealizado() {
		return ResponseEntity.ok(sorteioLotofacilService.buscarUltimoSorteioRealizado());
	}
}
