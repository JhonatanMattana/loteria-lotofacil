package br.com.loteria.repository;

import java.util.Optional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import br.com.loteria.entidade.SorteioLotofacil;
import br.com.loteria.repository.local.SorteioLotofacilRepositoryLocal;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional
public class SorteioLotofacilRepository implements SorteioLotofacilRepositoryLocal {
	
	@PersistenceContext
    private EntityManager entityManager;

	@Override
	public Optional<SorteioLotofacil> buscarSorteioPorNumero(Short numero) {
		return entityManager.createQuery(
				"SELECT s FROM SorteioLotofacil s WHERE s.numero = :numero", SorteioLotofacil.class)
				.setParameter("numero", numero)
				.getResultList().stream().findFirst();
	}

	@Override
	public Optional<SorteioLotofacil> buscarUltimoSorteioRealizado() {
		return entityManager.createQuery(
				"SELECT s FROM SorteioLotofacil s ORDER BY s.numero DESC", SorteioLotofacil.class)
				.setMaxResults(1)
				.getResultList().stream().findFirst();
	}
}
