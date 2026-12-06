package br.com.loteria.ia.service.local;

import br.com.loteria.ia.dto.TreinamentoAvaliacaoLotofacilDTO;

public interface TreinamentoAvaliacaoLotofacilServiceLocal {
	TreinamentoAvaliacaoLotofacilDTO avaliar(Integer concursoDe, Integer concursoAte);
}
