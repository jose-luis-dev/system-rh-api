package com.systemapi.rrhh.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

@Schema(description = "Datos para registrar un empleado")
public record EmployeeRequestDTO (
        @Schema(description = "Nombre completo del empleado", example = "Maria López")
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
        String name,

        @Schema(description = "Departamento al que pertenece",  example = "Operaciones")
        @Size(max = 50, message = "El departamento no puede superar los 50 caracteres")
        String department,

        @Schema(description = "Salario del empleado", example = "15000.50")
        @NotNull(message = "El salario es obligatorio")
        @Positive(message = "El salario debe ser mayor a cero")
        @Digits(integer = 8, fraction = 2, message = "El formato del salario es inválido (máximo 8 enteros y 2 decimales)")
        BigDecimal salary) {
}
