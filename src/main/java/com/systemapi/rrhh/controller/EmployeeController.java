package com.systemapi.rrhh.controller;

import com.systemapi.rrhh.dto.EmployeeRequestDTO;
import com.systemapi.rrhh.dto.EmployeeResponseDTO;
import com.systemapi.rrhh.exception.dto.ErrorResponse;
import com.systemapi.rrhh.service.IEmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/employees")
@Tag(name = "Empleados")
public class EmployeeController {

    private final IEmployeeService employeeService;

    // Listar empleados
    @Operation(summary = "Listar Empleados", description = "Devuelve todos los empleados registrados.")
    @ApiResponse(responseCode = "200", description = "Listado de empleados")
    @GetMapping
    public List<EmployeeResponseDTO> listEmployee(){ return employeeService.listEmployee();}

    // Buscar por número de empleado
    @Operation(summary = "Buscar empleado por número de empleado")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Empleado encontrado"),
            @ApiResponse(responseCode = "404", description = "El empleado no existe",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{employeeNumber}")
    public ResponseEntity<EmployeeResponseDTO> searchEmployeeNumber(
            @Parameter(description = "Número de empleado") @PathVariable String employeeNumber){
        return ResponseEntity.ok(employeeService.searchEmployeeByNumber(employeeNumber));
    }

    // Buscar empleado por nombre
    @Operation(summary = "Buscar empleados por nombre")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Empleados que coinciden (lista vacía si no hay"),
            @ApiResponse(responseCode = "400", description = "Falta el parámetro 'name'",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/search")
    public ResponseEntity<List<EmployeeResponseDTO>> searchEmployeeByName(
            @Parameter(description = "Nombre a buscar") @RequestParam String name){
        return ResponseEntity.ok(employeeService.searchEmployeeByName(name));
    }

    // Crear empleado
    @Operation(summary = "Crear empleado", description = "Registrar un nuevo empleado y devuelve el recurso creado.")
    @ApiResponses({
                @ApiResponse(responseCode = "201", description = "Empleado creado",
                    headers = @Header(name = "Location", description = "URI del empleado creado")),
                @ApiResponse(responseCode = "400", description = "Datos inválidos",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping
    public ResponseEntity<EmployeeResponseDTO> createEmployee(@RequestBody @Valid EmployeeRequestDTO request) {

        EmployeeResponseDTO responseDTO = employeeService.createEmployee(request);

        URI uri = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{employeeNumber}")
                .buildAndExpand(responseDTO.employeeNumber())
                .toUri();

        return ResponseEntity.created(uri).body(responseDTO);
    }
    
    // Actualizar empleado
    @Operation(summary = "Actualizar empleado", description = "Reemplaza los datos del empleado indicado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Empleado actualizado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "El empleado no existe",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PutMapping("/{employeeNumber}")
    public ResponseEntity<EmployeeResponseDTO> updateEmployee(
            @Parameter(description = "Número de empleado")
            @PathVariable String employeeNumber,
            @Valid @RequestBody EmployeeRequestDTO requestDTO){
        EmployeeResponseDTO updated = employeeService.updateEmployee(employeeNumber, requestDTO);
        return ResponseEntity.ok(updated);
    }

    // Eliminar empleado
    @Operation(summary = "Eliminar empleado")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Empleado eliminado"),
            @ApiResponse(responseCode = "404", description = "El empleado no existe",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @DeleteMapping("/{employeeNumber}")
    public ResponseEntity<Void> deleteEmployee(
            @Parameter(description = "Número de empleado")
            @PathVariable String employeeNumber){
        employeeService.deleteEmployee(employeeNumber);
        return ResponseEntity.noContent().build();
    }

}
