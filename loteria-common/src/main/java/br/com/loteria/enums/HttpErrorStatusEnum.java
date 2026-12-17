package br.com.loteria.enums;

public enum HttpErrorStatusEnum {
	BAD_REQUEST(400, "BAD_REQUEST"),
    NOT_FOUND(404, "NOT_FOUND"),
    CONFLICT(409, "CONFLICT"),
    UNPROCESSABLE_ENTITY(422, "UNPROCESSABLE_ENTITY"),
    TOO_MANY_REQUESTS(429, "TOO_MANY_REQUESTS"),
    INTERNAL_ERROR(500, "INTERNAL_ERROR"),
    BAD_GATEWAY(502, "BAD_GATEWAY"),
    GATEWAY_TIMEOUT(504, "GATEWAY_TIMEOUT");

	private final int statusCode;
	private final String descicao;

    HttpErrorStatusEnum(int statusCode, String descrico) {
        this.statusCode = statusCode;
        this.descicao = descrico;
    }

    public int getStatusCode() {
        return statusCode;
    }
    
    public String getDescicao() {
		return descicao;
	}
}
