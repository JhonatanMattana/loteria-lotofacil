package br.com.loteria.endpoint.impl;

import java.util.List;

import javax.ejb.EJB;
import javax.ws.rs.Consumes;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import br.com.loteria.dto.BaixarResultadoDTO;
import br.com.loteria.dto.VerificarSorteioSiteDTO;
import br.com.loteria.endpoint.IBaixarResultadoEndPoint;
import br.com.loteria.service.local.BaixarResultadoServiceLocal;
import io.swagger.annotations.Api;

@Path("/baixar-resultado")
@Api(value = "Baixar Resultado", tags = {"Baixar Resultado"})
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class BaixarResultadoEndPoint implements IBaixarResultadoEndPoint {
	
	@EJB
	private BaixarResultadoServiceLocal baixarResultadoService;

	@Override
	public Response verificarSorteioSite(Integer numeroConcurso, String modalidade) {
		VerificarSorteioSiteDTO resultado = baixarResultadoService.verificarSorteioSite(numeroConcurso, modalidade);
		return Response.ok(resultado).build();
	}

	@Override
    public Response porNumeroConcurso(Integer numeroConcurso, String modalidade) {
		BaixarResultadoDTO porNumeroConcurso = baixarResultadoService.porNumeroConcurso(numeroConcurso, modalidade);
		return Response.ok(porNumeroConcurso).build();
	}

	@Override
	public Response buscarConcursosSalvosNaFaixa(Short numeroInicial, Short numeroFinal) {
		List<Short> concursos = baixarResultadoService.buscarConcursosSalvosNaFaixa(numeroInicial, numeroFinal);
		return Response.ok(concursos).build();
	}

	@Override
	public Response salvarResultado(Short numeroConcurso, String modalidade) {
		baixarResultadoService.salvarResultado(numeroConcurso, modalidade);
	    return Response.noContent().build();
	}

}