package br.com.loteria.repository;

import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;

import br.com.loteria.entidade.ConcursoLotofacil;
import br.com.loteria.repository.local.ConcursoLotofacilRepositoryLocal;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional
public class ConcursoLotofacilRepository implements ConcursoLotofacilRepositoryLocal {
	
	@PersistenceContext
    private EntityManager entityManager;

	@Override
	public boolean isConcursoSalvo(Short numeroConcurso) {
		Long quantidade = entityManager.createQuery(
	                " SELECT COUNT(c) " +
	                " FROM ConcursoLotofacil c " +
	                " WHERE c.numero = :numeroConcurso",
                Long.class)
                .setParameter("numeroConcurso", numeroConcurso)
                .getSingleResult();

        return quantidade > 0;
	}

	@Override
	public ConcursoLotofacil buscarPorNumeroConcurso(Short numeroConcurso) {
		try {

            return entityManager.createQuery(
	                    " SELECT c " +
	                    " FROM ConcursoLotofacil c " +
	                    " WHERE c.numero= :numeroConcurso",
                    ConcursoLotofacil.class)
                    .setParameter("numeroConcurso", numeroConcurso)
                    .getSingleResult();

        } catch (NoResultException e) {
            return null;
        }
	}

	@Override
	public List<Short> buscarNumerosSalvosNaFaixa(Short numeroInicial, Short numeroFinal) {
		return entityManager.createQuery(
				"SELECT c.numero FROM ConcursoLotofacil c " +
				"WHERE c.numero BETWEEN :numeroInicial AND :numeroFinal " +
				"ORDER BY c.numero",
				Short.class)
				.setParameter("numeroInicial", numeroInicial)
				.setParameter("numeroFinal", numeroFinal)
				.getResultList();
	}
	
}