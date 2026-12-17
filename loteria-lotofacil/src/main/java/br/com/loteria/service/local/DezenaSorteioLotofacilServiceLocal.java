package br.com.loteria.service.local;

import java.util.List;

import br.com.loteria.dto.DezenaSorteioLotofacilDTO;
import br.com.loteria.enums.FiltroGanhadoresPremioPrincipalEnum;
import br.com.loteria.enums.OrdenacaoDezenaLotofacilEnum;

public interface DezenaSorteioLotofacilServiceLocal {
	List<DezenaSorteioLotofacilDTO> buscarDezenas(Short numeroConcurso, Short numeroConcursoDe,
			Short numeroConcursoAte, Boolean teveGanhadorPremioPrincipal,
			FiltroGanhadoresPremioPrincipalEnum filtroGanhadoresPremioPrincipal,
			OrdenacaoDezenaLotofacilEnum ordenacao);

	default List<DezenaSorteioLotofacilDTO> buscarParaAnalise(Short inicio, Short fim) {
		return buscarDezenas(null, inicio, fim, null, null, OrdenacaoDezenaLotofacilEnum.ASCENDENTE);
	}
}
