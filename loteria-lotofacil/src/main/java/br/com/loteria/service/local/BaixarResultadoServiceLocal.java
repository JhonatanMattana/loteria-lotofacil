package br.com.loteria.service.local;

import java.util.List;

import br.com.loteria.dto.BaixarResultadoDTO;
import br.com.loteria.dto.VerificarSorteioSiteDTO;

public interface BaixarResultadoServiceLocal {
	BaixarResultadoDTO porNumeroConcurso(Integer numero, String modalidade);
	VerificarSorteioSiteDTO verificarSorteioSite(Integer numeroConcurso, String modalidade);
	List<Short> buscarConcursosSalvosNaFaixa(Short numeroInicial, Short numeroFinal);
	void salvarResultado(Short numeroConcurso, String modalidade);
}