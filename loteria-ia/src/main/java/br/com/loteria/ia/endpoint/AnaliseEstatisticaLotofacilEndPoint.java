package br.com.loteria.ia.endpoint;

import javax.ejb.EJB;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import br.com.loteria.ia.service.local.AnaliseEstatisticaLotofacilServiceLocal;
import br.com.loteria.security.service.Secured;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

@Path("/ia/analise-estatistica-lotofacil")
@Api(value = "Análise estatística com IA", tags = {"IA"})
@Produces(MediaType.APPLICATION_JSON)
public class AnaliseEstatisticaLotofacilEndPoint {

	@EJB
	private AnaliseEstatisticaLotofacilServiceLocal service;

	@GET
	@Secured
	@ApiOperation(value = "Analisa frequência e distribuição histórica da Lotofácil com Smile")
	public Response analisar(@QueryParam("concursoDe") Integer concursoDe,
			@QueryParam("concursoAte") Integer concursoAte) {
		return Response.ok(service.analisar(concursoDe, concursoAte)).build();
	}
}
