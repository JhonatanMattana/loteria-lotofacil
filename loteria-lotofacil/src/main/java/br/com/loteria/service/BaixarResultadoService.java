package br.com.loteria.service;

import java.util.List;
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
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class BaixarResultadoService implements BaixarResultadoServiceLocal {

	private final BaixarResultadoRepositoryLocal baixarResultadoRepository;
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
		return lotofacilClient.buscarResultado(numero, modalidade);
	}

	@Override
	public VerificarSorteioSiteDTO verificarSorteioSite(Integer numeroConcurso, String modalidade) {
		try {
			lotofacilClient.verificarSorteioSite(numeroConcurso, modalidade);
			String message = String.format("Sorteio da %s, número %d, está disponível!", modalidade, numeroConcurso);
			return new VerificarSorteioSiteDTO(message);
		} catch (Exception e) {
			String message = String.format("Sorteio da %s, número %d, não está disponível!", modalidade, numeroConcurso);
			return new VerificarSorteioSiteDTO(message);
		}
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
	public void salvarResultado(Short numeroConcurso, String modalidade) {
		validarSalvarResultado(numeroConcurso);
		BaixarResultadoDTO dto = lotofacilClient.buscarResultado(numeroConcurso.intValue(), modalidade);
		validarResultadoConsultado(numeroConcurso, dto);
		
        ConcursoLotofacil concurso = montarObjetoParaSalvar(dto);

        baixarResultadoRepository.salvarConcurso(concurso);
    }
	
	private void validarSalvarResultado(Short numeroConcurso) {
		Optional<ConcursoLotofacil> concursoOptional = concursoService.buscarPorNumeroConcurso(numeroConcurso);
		
		if (concursoOptional.isPresent()) {
			String message = String.format("Concurso N° \"%d\" já esta salvo.", numeroConcurso);
			throw new LoteriaException(message, HttpErrorStatusEnum.CONFLICT);
		}
		
	}

	private void validarResultadoConsultado(Short numeroConcurso, BaixarResultadoDTO dto) {
		if (dto == null || dto.getNumero() == null || !numeroConcurso.equals(dto.getNumero())) {
			String message = String.format("A API da Caixa não retornou o resultado esperado para o concurso N° \"%d\".", numeroConcurso);
			throw new LoteriaException(message, HttpErrorStatusEnum.INTERNAL_ERROR);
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

        if (dto.getDezenasSorteadasOrdemSorteio() != null) {
        	Byte ordem = 1;
            for (Byte dezena : dto.getDezenasSorteadasOrdemSorteio()) {

                DezenaSorteioLotofacil dezenaSorteioLotofacil = new DezenaSorteioLotofacil();

                dezenaSorteioLotofacil.setDezena(dezena);
                dezenaSorteioLotofacil.setOrdem(ordem);
                dezenaSorteioLotofacil.setDataSorteio(DateUtil.converterParaLocalDate(dto.getDataApuracao()));

                sorteio.addDezenasLotofacil(dezenaSorteioLotofacil);
                
                ordem++;
            }
        }
		return concurso;
	}

}