package br.com.loteria.repository.local;

import java.util.List;

import br.com.loteria.dto.DezenaSorteioLotofacilDTO;
import br.com.loteria.enums.FiltroGanhadoresPremioPrincipalEnum;
import br.com.loteria.enums.OrdenacaoDezenaLotofacilEnum;

public interface DezenaSorteioLotofacilRepositoryLocal {
	List<DezenaSorteioLotofacilDTO> buscarDezenas(Short numeroConcurso, Short numeroConcursoDe,
			Short numeroConcursoAte, Boolean teveGanhadorPremioPrincipal,
			FiltroGanhadoresPremioPrincipalEnum filtroGanhadoresPremioPrincipal,
			OrdenacaoDezenaLotofacilEnum ordenacao);

	List<DezenaSorteioLotofacilDTO> buscarParaAnalise(Short inicio, Short fim);
}
