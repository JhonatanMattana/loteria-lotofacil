package br.com.loteria.dto;

import com.fasterxml.jackson.annotation.JsonAlias;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MunicipioUFGanhadorDTO {

	private Integer ganhadores;

	private String municipio;

	@JsonAlias("nomeFatansiaUL")
	private String nomeFantasiaUL;

	private Integer posicao;

	private String serie;

	private String uf;
}
