package br.com.loteria.service.local;

import java.util.List;

import br.com.loteria.dto.BaixarResultadoDTO;
import br.com.loteria.dto.VerificarSorteioSiteDTO;

public interface BaixarResultadoServiceLocal {
	BaixarResultadoDTO porNumeroConcurso(Integer numero, String modalidade);
	VerificarSorteioSiteDTO verificarSorteioSite(Integer numeroConcurso, String modalidade);
	List<Short> buscarConcursosSalvosNaFaixa(Short numeroInicial, Short numeroFinal);
	default void salvarResultado(Short numeroConcurso, String modalidade) {
		salvarResultado(numeroConcurso, modalidade, null);
	}

	void salvarResultado(Short numeroConcurso, String modalidade, String previaId);
}