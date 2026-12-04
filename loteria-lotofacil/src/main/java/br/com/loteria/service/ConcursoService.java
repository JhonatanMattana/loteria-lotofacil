package br.com.loteria.service;

import java.util.List;
import java.util.Optional;

import br.com.loteria.entidade.ConcursoLotofacil;
import br.com.loteria.repository.local.ConcursoLotofacilRepositoryLocal;
import br.com.loteria.service.local.ConcursoServiceLocal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@Transactional
public class ConcursoService implements ConcursoServiceLocal {

	private final ConcursoLotofacilRepositoryLocal concursoRepository;

	public ConcursoService(ConcursoLotofacilRepositoryLocal concursoRepository) {
		this.concursoRepository = concursoRepository;
	}
	
	@Override
	public boolean isConcursoSalvo(Short numeroConcurso) {
		return concursoRepository.isConcursoSalvo(numeroConcurso);
	}

	@Override
	public Optional<ConcursoLotofacil> buscarPorNumeroConcurso(Short numeroConcurso) {		
		return Optional.ofNullable(concursoRepository.buscarPorNumeroConcurso(numeroConcurso));
	}

	@Override
	public List<Short> buscarNumerosSalvosNaFaixa(Short numeroInicial, Short numeroFinal) {
		return concursoRepository.buscarNumerosSalvosNaFaixa(numeroInicial, numeroFinal);
	}

}