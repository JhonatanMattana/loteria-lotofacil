package br.com.loteria.endpoint.impl;

import java.util.List;

import br.com.loteria.dto.DezenaSorteioLotofacilDTO;
import br.com.loteria.enums.FiltroGanhadoresPremioPrincipalEnum;
import br.com.loteria.enums.OrdenacaoDezenaLotofacilEnum;
import br.com.loteria.service.local.DezenaSorteioLotofacilServiceLocal;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dezena-sorteio-lotofacil")
public class DezenaSorteioLotofacilEndPoint {

	private final DezenaSorteioLotofacilServiceLocal service;

	public DezenaSorteioLotofacilEndPoint(DezenaSorteioLotofacilServiceLocal service) {
		this.service = service;
	}

	@GetMapping("/historico-compacto")
	public java.util.Map<Short, List<Byte>> historicoCompacto(@RequestParam Short inicio, @RequestParam Short fim) {
		var porConcurso = new java.util.TreeMap<Short, List<Byte>>();
		for (var item : service.buscarParaAnalise(inicio, fim)) {
			porConcurso.computeIfAbsent(item.getNumeroConcurso(), n -> new java.util.ArrayList<>()).add(item.getDezena());
		}
		return porConcurso;
	}

	@GetMapping("/buscar-dezenas-ordem-sorteio")
	public ResponseEntity<List<DezenaSorteioLotofacilDTO>> ordemSorteio(
			@RequestParam(required = false) Short numeroConcurso,
			@RequestParam(required = false) Short numeroConcursoDe,
			@RequestParam(required = false) Short numeroConcursoAte,
			@RequestParam(required = false) Boolean teveGanhadorPremioPrincipal,
			@RequestParam(required = false) FiltroGanhadoresPremioPrincipalEnum filtroGanhadoresPremioPrincipal) {
		return ResponseEntity.ok(buscar(numeroConcurso, numeroConcursoDe, numeroConcursoAte,
				teveGanhadorPremioPrincipal, filtroGanhadoresPremioPrincipal,
				OrdenacaoDezenaLotofacilEnum.ORDEM_SORTEIO));
	}

	@GetMapping("/buscar-dezenas-ordenadas-asc")
	public ResponseEntity<List<DezenaSorteioLotofacilDTO>> ordenadasAscendentes(
			@RequestParam(required = false) Short numeroConcurso,
			@RequestParam(required = false) Short numeroConcursoDe,
			@RequestParam(required = false) Short numeroConcursoAte,
			@RequestParam(required = false) Boolean teveGanhadorPremioPrincipal,
			@RequestParam(required = false) FiltroGanhadoresPremioPrincipalEnum filtroGanhadoresPremioPrincipal) {
		return ResponseEntity.ok(buscar(numeroConcurso, numeroConcursoDe, numeroConcursoAte,
				teveGanhadorPremioPrincipal, filtroGanhadoresPremioPrincipal,
				OrdenacaoDezenaLotofacilEnum.ASCENDENTE));
	}

	@GetMapping("/buscar-dezenas-ordenadas-desc")
	public ResponseEntity<List<DezenaSorteioLotofacilDTO>> ordenadasDescendentes(
			@RequestParam(required = false) Short numeroConcurso,
			@RequestParam(required = false) Short numeroConcursoDe,
			@RequestParam(required = false) Short numeroConcursoAte,
			@RequestParam(required = false) Boolean teveGanhadorPremioPrincipal,
			@RequestParam(required = false) FiltroGanhadoresPremioPrincipalEnum filtroGanhadoresPremioPrincipal) {
		return ResponseEntity.ok(buscar(numeroConcurso, numeroConcursoDe, numeroConcursoAte,
				teveGanhadorPremioPrincipal, filtroGanhadoresPremioPrincipal,
				OrdenacaoDezenaLotofacilEnum.DESCENDENTE));
	}

	private List<DezenaSorteioLotofacilDTO> buscar(Short numeroConcurso, Short numeroConcursoDe,
			Short numeroConcursoAte, Boolean teveGanhadorPremioPrincipal,
			FiltroGanhadoresPremioPrincipalEnum filtroGanhadoresPremioPrincipal,
			OrdenacaoDezenaLotofacilEnum ordenacao) {
		return service.buscarDezenas(numeroConcurso, numeroConcursoDe, numeroConcursoAte,
				teveGanhadorPremioPrincipal, filtroGanhadoresPremioPrincipal, ordenacao);
	}
}
