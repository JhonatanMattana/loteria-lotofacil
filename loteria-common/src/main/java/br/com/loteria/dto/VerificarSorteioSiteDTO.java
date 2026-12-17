package br.com.loteria.dto;

import java.io.Serializable;

public record VerificarSorteioSiteDTO(String message, boolean disponivel) implements Serializable {
}
