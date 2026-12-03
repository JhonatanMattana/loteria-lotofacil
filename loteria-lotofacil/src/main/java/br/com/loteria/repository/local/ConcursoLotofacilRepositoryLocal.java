package br.com.loteria.repository.local;

import java.util.List;

import br.com.loteria.entidade.ConcursoLotofacil;

public interface ConcursoLotofacilRepositoryLocal {
	boolean isConcursoSalvo(Short numeroConcurso);
	ConcursoLotofacil buscarPorNumeroConcurso(Short numeroConcurso);
	List<Short> buscarNumerosSalvosNaFaixa(Short numeroInicial, Short numeroFinal);
}