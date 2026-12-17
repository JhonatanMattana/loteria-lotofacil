package br.com.loteria.endpoint.impl;

import java.util.List;

import br.com.loteria.dto.BaixarResultadoDTO;
import br.com.loteria.dto.VerificarSorteioSiteDTO;
import br.com.loteria.service.local.BaixarResultadoServiceLocal;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
@RequestMapping("/api/baixar-resultado")
public class BaixarResultadoEndPoint {

	private final BaixarResultadoServiceLocal baixarResultadoService;

	public BaixarResultadoEndPoint(BaixarResultadoServiceLocal baixarResultadoService) {
		this.baixarResultadoService = baixarResultadoService;
	}

	@GetMapping("/verificar-sorteio")
	public ResponseEntity<VerificarSorteioSiteDTO> verificarSorteioSite(
			@RequestParam @NotNull @Min(1) Integer numeroConcurso,
			@RequestParam @NotBlank String modalidade) {
		return ResponseEntity.ok(baixarResultadoService.verificarSorteioSite(numeroConcurso, modalidade));
	}

	@GetMapping("/por-numero-concurso")
	public ResponseEntity<BaixarResultadoDTO> porNumeroConcurso(
			@RequestParam @NotNull @Min(1) Integer numeroConcurso,
			@RequestParam @NotBlank String modalidade) {
		return ResponseEntity.ok(baixarResultadoService.porNumeroConcurso(numeroConcurso, modalidade));
	}

	@GetMapping("/concursos-salvos-na-faixa")
	public ResponseEntity<List<Short>> buscarConcursosSalvosNaFaixa(
			@RequestParam @NotNull @Min(1) Short numeroInicial,
			@RequestParam @NotNull @Min(1) Short numeroFinal) {
		return ResponseEntity.ok(baixarResultadoService.buscarConcursosSalvosNaFaixa(numeroInicial, numeroFinal));
	}

	@PostMapping("/salvar")
	public ResponseEntity<Void> salvarResultado(
			@RequestParam @NotNull @Min(1) Short numeroConcurso,
			@RequestParam @NotBlank String modalidade,
			@RequestParam(required = false) String previaId) {
		baixarResultadoService.salvarResultado(numeroConcurso, modalidade, previaId);
		return ResponseEntity.noContent().build();
	}
}
