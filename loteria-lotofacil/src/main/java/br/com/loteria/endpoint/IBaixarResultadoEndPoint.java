package br.com.loteria.endpoint;

import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Response;

import br.com.loteria.security.service.Secured;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

public interface IBaixarResultadoEndPoint {

	@GET
	@Secured
	@Path("/verificar-sorteio")
	@ApiOperation(value = "EndPoint para verificar se houve sorteio")
	@ApiResponses(value = {
        @ApiResponse(code = 200, message = "Sorteio verificado com sucesso"),
        @ApiResponse(code = 401, message = "Verificar Sorteio, acesso não autorizado"),
        @ApiResponse(code = 404, message = "Ocorreu um erro ao verificar sorteio")
    })
	public Response verificarSorteioSite(
			@ApiParam(value = "Número do concurso", required = true)
			@QueryParam("numeroConcurso") @Valid @NotNull Integer numeroConcurso,
			@ApiParam(value = "Modalidade concurso", required = true)
			@QueryParam("modalidade") @Valid @NotBlank String modalidade);

	@GET
	@Secured
	@Path("/por-numero-concurso")
	@ApiOperation(value = "EndPoint para baixar resultado dos jogos")
	@ApiResponses(value = {
			@ApiResponse(code = 200, message = "Resultado baixado com sucesso"),
			@ApiResponse(code = 401, message = "Baixar resultado, acesso não autorizado"),
			@ApiResponse(code = 404, message = "Ocorreu um erro ao baixar resultado")
	})
	public Response porNumeroConcurso(
			@ApiParam(value = "Número do concurso", required = true)
			@QueryParam("numeroConcurso") @Valid @NotNull Integer numeroConcurso,
			@ApiParam(value = "Modalidade concurso", required = true)
			@QueryParam("modalidade") @Valid @NotBlank String modalidade);

	@GET
	@Secured
	@Path("/concursos-salvos-na-faixa")
	@ApiOperation(value = "Consulta concursos da Lotofácil salvos em uma faixa")
	@ApiResponses(value = {
			@ApiResponse(code = 200, message = "Concursos consultados com sucesso"),
			@ApiResponse(code = 400, message = "Faixa de concursos inválida"),
			@ApiResponse(code = 401, message = "Acesso não autorizado")
	})
	public Response buscarConcursosSalvosNaFaixa(
			@ApiParam(value = "Número inicial da faixa", required = true)
			@QueryParam("numeroInicial") @Valid @NotNull @Min(1) Short numeroInicial,
			@ApiParam(value = "Número final da faixa", required = true)
			@QueryParam("numeroFinal") @Valid @NotNull @Min(1) Short numeroFinal);
	
	@POST
	@Secured
	@Path("/salvar")
	@ApiOperation(value = "EndPoint para salvar resultado do jogo")
	@ApiResponses(value = {
			@ApiResponse(code = 200, message = "Resultado salvo com sucesso"),
			@ApiResponse(code = 401, message = "Salvar resultado, acesso não autorizado"),
			@ApiResponse(code = 404, message = "Ocorreu um erro ao salvar resultado")
	})
	public Response salvarResultado(
			@ApiParam(value = "Número do concurso", required = true)
			@QueryParam("numeroConcurso") @Valid @NotNull @Min(1) Short numeroConcurso,
			@ApiParam(value = "Modalidade concurso", required = true)
			@QueryParam("modalidade") @Valid @NotBlank String modalidade);

}