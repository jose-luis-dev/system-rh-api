package com.systemapi.rrhh.exception.dto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.List;

@Getter
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
@JsonPropertyOrder({"success", "error","message", "details"})
@Schema(description = "Formato estándar de error de la API")
public class ErrorResponse {

    @Schema(example = "false")
    private final boolean success;
    @Schema(description = "Código del error", example = "BAD_REQUEST")
    private final String error;
    @Schema(example = "Uno o más campos contienen datos inválidos")
    private final String message;
    private final List<DetalleError> details;

    public static ErrorResponse of(String errorCodigo, String message, List<DetalleError> details) {
        return new ErrorResponse(false, errorCodigo, message, details);
    }

    public record DetalleError(
            String field,
            String message
    ){}
}
