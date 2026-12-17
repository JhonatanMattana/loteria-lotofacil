package br.com.loteria.service;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.UUID;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import java.util.Optional;

import br.com.loteria.api.LoteriaClient;
import br.com.loteria.dto.BaixarResultadoDTO;
import br.com.loteria.dto.MunicipioUFGanhadorDTO;
import br.com.loteria.dto.VerificarSorteioSiteDTO;
import br.com.loteria.entidade.ConcursoLotofacil;
import br.com.loteria.entidade.DezenaSorteioLotofacil;
import br.com.loteria.entidade.ListaRateioPremioLotofacil;
import br.com.loteria.entidade.MunicipioUFGanhadorLotofacil;
import br.com.loteria.entidade.SorteioLotofacil;
import br.com.loteria.enums.HttpErrorStatusEnum;
import br.com.loteria.exception.LoteriaException;
import br.com.loteria.repository.local.BaixarResultadoRepositoryLocal;
import br.com.loteria.service.local.BaixarResultadoServiceLocal;
import br.com.loteria.service.local.ConcursoServiceLocal;
import br.com.loteria.util.DateUtil;
import org.springframework.stereotype.Service;

@Service
public class BaixarResultadoService implements BaixarResultadoServiceLocal {

	private final BaixarResultadoRepositoryLocal baixarResultadoRepository;
	private record Previa(BaixarResultadoDTO resultado, Instant expira) {}
	private final LinkedHashMap<String, Previa> previas = new LinkedHashMap<>();
	private final LoteriaClient lotofacilClient;
	private final ConcursoServiceLocal concursoService;

	public BaixarResultadoService(BaixarResultadoRepositoryLocal baixarResultadoRepository,
			LoteriaClient lotofacilClient, ConcursoServiceLocal concursoService) {
		this.baixarResultadoRepository = baixarResultadoRepository;
		this.lotofacilClient = lotofacilClient;
		this.concursoService = concursoService;
	}
	
	@Override
	public BaixarResultadoDTO porNumeroConcurso(Integer numero, String modalidade) {
		var resultado = lotofacilClient.buscarResultado(numero, modalidade);
		resultado.setPreviaId(UUID.randomUUID().toString());
		synchronized (previas) {
			var agora = Instant.now();
			previas.values().removeIf(p -> !p.expira().isAfter(agora));
			if (previas.size() >= 1000) previas.remove(previas.keySet().iterator().next());
			previas.put(resultado.getPreviaId(), new Previa(resultado, agora.plusSeconds(900)));
		}
		return resultado;
	}

	@Override
	public VerificarSorteioSiteDTO verificarSorteioSite(Integer numeroConcurso, String modalidade) {
		boolean disponivel = lotofacilClient.verificarSorteioSite(numeroConcurso, modalidade);
		String estado = disponivel ? "está disponível" : "não está disponível";
		return new VerificarSorteioSiteDTO(
				String.format("Sorteio da %s, número %d, %s!", modalidade, numeroConcurso, estado), disponivel);
	}

	@Override
	public List<Short> buscarConcursosSalvosNaFaixa(Short numeroInicial, Short numeroFinal) {
		if (numeroInicial == null || numeroFinal == null || numeroInicial < 1 || numeroFinal < numeroInicial) {
			throw new LoteriaException("A faixa de concursos informada é inválida.", HttpErrorStatusEnum.BAD_REQUEST);
		}
		if (numeroFinal - numeroInicial + 1 > 100) {
			throw new LoteriaException("A faixa deve conter no máximo 100 concursos.", HttpErrorStatusEnum.BAD_REQUEST);
		}
		return concursoService.buscarNumerosSalvosNaFaixa(numeroInicial, numeroFinal);
	}
	
	@Override
	public void salvarResultado(Short numeroConcurso, String modalidade, String previaId) {
		validarSalvarResultado(numeroConcurso);
		BaixarResultadoDTO dto;
		if (previaId == null) {
			dto = lotofacilClient.buscarResultado(numeroConcurso.intValue(), modalidade);
		} else {
			synchronized (previas) {
				var previa = previas.get(previaId);
				if (previa == null || !previa.expira().isAfter(Instant.now())
						|| !numeroConcurso.equals(previa.resultado().getNumero())
						|| !previa.resultado().getModalidade().getDescricao().equalsIgnoreCase(modalidade)) {
					throw new LoteriaException("Prévia inválida ou expirada. Baixe o resultado novamente.",
							HttpErrorStatusEnum.UNPROCESSABLE_ENTITY);
				}
				dto = previa.resultado();
			}
		}
		try {
			baixarResultadoRepository.salvarConcurso(montarObjetoParaSalvar(dto));
		} catch (DataIntegrityViolationException e) {
			String causa = String.valueOf(e.getMostSpecificCause().getMessage()).toUpperCase(java.util.Locale.ROOT);
			if (!causa.contains("UK_CONCURSOLF_NUM_MODALIDADE")) throw e;
			throw new LoteriaException("Concurso já salvo.", HttpErrorStatusEnum.CONFLICT);
		}
		synchronized (previas) {
			previas.remove(previaId);
		}
	}
	
	private void validarSalvarResultado(Short numeroConcurso) {
		Optional<ConcursoLotofacil> concursoOptional = concursoService.buscarPorNumeroConcurso(numeroConcurso);
		
		if (concursoOptional.isPresent()) {
			String message = String.format("Concurso N° \"%d\" já esta salvo.", numeroConcurso);
			throw new LoteriaException(message, HttpErrorStatusEnum.CONFLICT);
		}
		
	}

	private ConcursoLotofacil montarObjetoParaSalvar(BaixarResultadoDTO dto) {
		ConcursoLotofacil concurso = new ConcursoLotofacil();

        concurso.setNumero(dto.getNumero());
        concurso.setDataProximoConcurso(DateUtil.converterParaLocalDate(dto.getDataProximoConcurso()));
        concurso.setNumeroConcursoAnterior(dto.getNumeroConcursoAnterior());
        concurso.setNumeroConcursoProximo(dto.getNumeroConcursoProximo());
        concurso.setModalidade(dto.getModalidade());
        concurso.setValorAcumuladoConcursoEspecial(dto.getValorAcumuladoConcursoEspecial());
        concurso.setValorAcumuladoProximoConcurso(dto.getValorAcumuladoProximoConcurso());
        concurso.setValorEstimadoProximoConcurso(dto.getValorEstimadoProximoConcurso());
        concurso.setValorArrecadado(dto.getValorArrecadado());
        concurso.setAcumulado(dto.isAcumulado());
        concurso.setTeveGanhadorPremioPrincipal(dto.getTeveGanhadorPremioPrincipal());

        if (dto.getListaRateioPremio() != null) {
            dto.getListaRateioPremio().forEach(rateioDto -> {
                ListaRateioPremioLotofacil rateio = new ListaRateioPremioLotofacil();
                rateio.setFaixa(rateioDto.getFaixa());
                rateio.setDescricaoFaixa(rateioDto.getDescricaoFaixa());
                rateio.setNumeroDeGanhadores(rateioDto.getNumeroDeGanhadores());
                rateio.setValorPremio(rateioDto.getValorPremio());
                concurso.addRateioPremioLotofacil(rateio);
            });
        }

        if (dto.getListaMunicipioUFGanhadores() != null) {
            dto.getListaMunicipioUFGanhadores().forEach(ganhadorDto -> {
                MunicipioUFGanhadorLotofacil ganhador = new MunicipioUFGanhadorLotofacil();
                ganhador.setGanhadores(ganhadorDto.getGanhadores());
                ganhador.setMunicipio(ganhadorDto.getMunicipio());
                ganhador.setNomeFantasiaUL(ganhadorDto.getNomeFantasiaUL());
                ganhador.setPosicao(ganhadorDto.getPosicao());
                ganhador.setSerie(ganhadorDto.getSerie());
                ganhador.setUf(ganhadorDto.getUf());
                concurso.addMunicipioUFGanhador(ganhador);
            });
        }

        SorteioLotofacil sorteio = new SorteioLotofacil();

        sorteio.setNumero(dto.getNumero());
        sorteio.setLocalSorteio(dto.getLocalSorteio());
        sorteio.setNomeMunicipioUFSorteio(dto.getNomeMunicipioUFSorteio());
        var dataApuracao = DateUtil.converterParaLocalDate(dto.getDataApuracao());
        sorteio.setDataApuracao(dataApuracao);
        sorteio.setDiaApuracao(DateUtil.obterDiaDaSemana(dataApuracao));
        sorteio.setModalidade(dto.getModalidade());

        concurso.setSorteioLotofacil(sorteio);
        sorteio.setConcursoLotofacil(concurso);

        byte ordem = 1;
        for (Byte dezena : dto.getDezenasSorteadasOrdemSorteio()) {
            DezenaSorteioLotofacil item = new DezenaSorteioLotofacil();
            item.setDezena(dezena);
            item.setOrdem(ordem++);
            item.setDataSorteio(dataApuracao);
            sorteio.addDezenasLotofacil(item);
        }
		return concurso;
	}

}