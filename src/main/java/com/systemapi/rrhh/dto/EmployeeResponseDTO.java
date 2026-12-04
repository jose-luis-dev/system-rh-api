package com.systemapi.rrhh.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Datos de un empleado registrado")
public record EmployeeResponseDTO(
        @Schema(description = "Nombre completo del empleado", example = "Maria López")
        String name,
        @Schema(description = "Departamento al que pertenece", example = "Operaciones")
        String department,
        @Schema(description = "Salario del empleado", example = "15000.50")
        BigDecimal salary,
        @Schema(description = "Número del empleado asignado por el sistema", example = "EMP-0050")
        String employeeNumber
) {}
