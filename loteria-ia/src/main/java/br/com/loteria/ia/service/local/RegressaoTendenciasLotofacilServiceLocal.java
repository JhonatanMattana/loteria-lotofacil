package br.com.loteria.ia.service.local;

import br.com.loteria.ia.dto.RegressaoTendenciasLotofacilDTO;

public interface RegressaoTendenciasLotofacilServiceLocal {
	RegressaoTendenciasLotofacilDTO analisar(Integer concursoDe, Integer concursoAte);
}
