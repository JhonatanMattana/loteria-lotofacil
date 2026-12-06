package br.com.loteria.ia.service.local;

import br.com.loteria.ia.dto.ClassificacaoLotofacilDTO;

public interface ClassificacaoLotofacilServiceLocal {
	ClassificacaoLotofacilDTO classificar(Integer concursoDe, Integer concursoAte);
}
