package br.com.loteria.ia.service.local;

import br.com.loteria.ia.dto.AnaliseEstatisticaLotofacilDTO;

public interface AnaliseEstatisticaLotofacilServiceLocal {
	AnaliseEstatisticaLotofacilDTO analisar(Integer concursoDe, Integer concursoAte);
}
