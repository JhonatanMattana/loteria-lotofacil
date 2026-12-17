package br.com.loteria.ia.repository;

import java.util.List;

import br.com.loteria.ia.entidade.ExecucaoAvaliacaoLotofacil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional
public class ExecucaoAvaliacaoLotofacilRepository {

	private static final int LIMITE_HISTORICO = 50;

	@PersistenceContext
	private EntityManager entityManager;

	public void salvar(ExecucaoAvaliacaoLotofacil execucao) {
		entityManager.persist(execucao);
	}

	public List<ExecucaoAvaliacaoLotofacil> buscarRecentesPorUsuario(String usuarioLogin) {
		TypedQuery<ExecucaoAvaliacaoLotofacil> query = entityManager.createQuery(
				"SELECT new br.com.loteria.ia.entidade.ExecucaoAvaliacaoLotofacil(e.id, e.usuarioLogin, e.dataExecucao, e.resultadoJson) FROM ExecucaoAvaliacaoLotofacil e "
						+ "WHERE e.usuarioLogin = :usuarioLogin "
						+ "ORDER BY e.dataExecucao DESC, e.id DESC",
				ExecucaoAvaliacaoLotofacil.class);
		query.setParameter("usuarioLogin", usuarioLogin);
		query.setMaxResults(LIMITE_HISTORICO);
		return query.getResultList();
	}
	public java.util.Optional<String> previsoes(String login, Long id) {
		return entityManager.createQuery("select e.previsoesJson from ExecucaoAvaliacaoLotofacil e "
				+ "where e.id = :id and e.usuarioLogin = :login and e.previsoesJson is not null", String.class)
				.setParameter("id", id).setParameter("login", login).getResultList().stream().findFirst();
	}
}
