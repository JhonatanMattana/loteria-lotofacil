package br.com.loteria.service;

import java.util.List;
import java.util.stream.Collectors;

import br.com.loteria.dto.DezenaSorteioLotofacilDTO;
import br.com.loteria.entidade.DezenaSorteioLotofacil;
import br.com.loteria.enums.FiltroGanhadoresPremioPrincipalEnum;
import br.com.loteria.enums.HttpErrorStatusEnum;
import br.com.loteria.enums.OrdenacaoDezenaLotofacilEnum;
import br.com.loteria.exception.LoteriaException;
import br.com.loteria.repository.local.DezenaSorteioLotofacilRepositoryLocal;
import br.com.loteria.service.local.DezenaSorteioLotofacilServiceLocal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class DezenaSorteioLotofacilService implements DezenaSorteioLotofacilServiceLocal {

	private final DezenaSorteioLotofacilRepositoryLocal repository;

	public DezenaSorteioLotofacilService(DezenaSorteioLotofacilRepositoryLocal repository) {
		this.repository = repository;
	}

	@Override
	public List<DezenaSorteioLotofacilDTO> buscarDezenas(Short numeroConcurso, Short numeroConcursoDe,
			Short numeroConcursoAte, Boolean teveGanhadorPremioPrincipal,
			FiltroGanhadoresPremioPrincipalEnum filtroGanhadoresPremioPrincipal,
			OrdenacaoDezenaLotofacilEnum ordenacao) {
		validarFiltros(numeroConcurso, numeroConcursoDe, numeroConcursoAte);
		if (filtroGanhadoresPremioPrincipal != null
				&& filtroGanhadoresPremioPrincipal != FiltroGanhadoresPremioPrincipalEnum.TODOS
				&& !Boolean.TRUE.equals(teveGanhadorPremioPrincipal)) {
			throw new LoteriaException(
					"O filtro por quantidade de ganhadores exige selecionar concursos com ganhadores.",
					HttpErrorStatusEnum.BAD_REQUEST);
		}
		return repository.buscarDezenas(numeroConcurso, numeroConcursoDe, numeroConcursoAte,
				teveGanhadorPremioPrincipal, filtroGanhadoresPremioPrincipal, ordenacao)
				.stream().map(this::converterParaDTO).collect(Collectors.toList());
	}

	private void validarFiltros(Short numeroConcurso, Short numeroConcursoDe, Short numeroConcursoAte) {
		if (numeroConcurso == null && numeroConcursoDe == null && numeroConcursoAte == null) {
			throw new LoteriaException("Informe um concurso ou uma faixa de concursos.", HttpErrorStatusEnum.BAD_REQUEST);
		}
		if (numeroConcurso != null && (numeroConcursoDe != null || numeroConcursoAte != null)) {
			throw new LoteriaException("Use o concurso individual ou a faixa, não ambos.", HttpErrorStatusEnum.BAD_REQUEST);
		}
		if ((numeroConcursoDe == null) != (numeroConcursoAte == null)) {
			throw new LoteriaException("Informe os concursos inicial e final da faixa.", HttpErrorStatusEnum.BAD_REQUEST);
		}
		if (numeroConcurso != null && numeroConcurso < 1) {
			throw new LoteriaException("O número do concurso deve ser positivo.", HttpErrorStatusEnum.BAD_REQUEST);
		}
		if (numeroConcursoDe != null && (numeroConcursoDe < 1 || numeroConcursoAte < numeroConcursoDe)) {
			throw new LoteriaException("A faixa de concursos informada é inválida.", HttpErrorStatusEnum.BAD_REQUEST);
		}
	}

	private DezenaSorteioLotofacilDTO converterParaDTO(DezenaSorteioLotofacil entidade) {
		DezenaSorteioLotofacilDTO dto = new DezenaSorteioLotofacilDTO();
		dto.setId(entidade.getId());
		dto.setDezena(entidade.getDezena());
		dto.setOrdem(entidade.getOrdem());
		dto.setDataSorteio(entidade.getDataSorteio());
		var concurso = entidade.getSorteioLotofacil().getConcursoLotofacil();
		dto.setNumeroConcurso(concurso.getNumero());
		dto.setTeveGanhadorPremioPrincipal(concurso.getTeveGanhadorPremioPrincipal() != null
				? concurso.getTeveGanhadorPremioPrincipal()
				: !concurso.isAcumulado());
		return dto;
	}
}