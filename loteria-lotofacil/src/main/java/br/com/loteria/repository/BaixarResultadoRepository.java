package br.com.loteria.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import br.com.loteria.entidade.ConcursoLotofacil;
import br.com.loteria.repository.local.BaixarResultadoRepositoryLocal;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional
public class BaixarResultadoRepository implements BaixarResultadoRepositoryLocal {

	@PersistenceContext
    private EntityManager entityManager;
	
	@Override
	public void salvarConcurso(ConcursoLotofacil concurso) {
		entityManager.persist(concurso);
	}

}