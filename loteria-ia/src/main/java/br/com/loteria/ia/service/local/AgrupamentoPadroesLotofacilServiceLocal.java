package br.com.loteria.ia.service.local;

import br.com.loteria.ia.dto.AgrupamentoPadroesLotofacilDTO;

public interface AgrupamentoPadroesLotofacilServiceLocal {
	AgrupamentoPadroesLotofacilDTO agrupar(Integer concursoDe, Integer concursoAte, Integer quantidadeClusters);
}
