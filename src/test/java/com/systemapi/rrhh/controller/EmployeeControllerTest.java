package com.systemapi.rrhh.controller;

import com.systemapi.rrhh.dto.EmployeeRequestDTO;
import com.systemapi.rrhh.dto.EmployeeResponseDTO;
import com.systemapi.rrhh.exception.EmployeeNotFoundException;
import com.systemapi.rrhh.service.IEmployeeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@WebMvcTest(EmployeeController.class)
public class EmployeeControllerTest {

    /**
     * Pruebas de integración de la capa web para EmployeeController.
     *
     * Se verifica el comportamiento de los endpoints relacionados
     * con la gestión de empleados:
     *
     * -Creación: 201, 400 y 415.
     * -Búsqueda por número: 200, 404.
     * -Búsqueda por nombre: 200, 400.
     * -Listado: 200, 500.
     * -Actualización: 200, 400 y 404.
     * -Eliminación: 204 y 404.
     *
     * También se comprueba el manejo de errores HTTP,
     * validaciones de entrada y formatos JSON incorrectos.
     *
     * Se utiliza MockMvc para simular solicitudes de HTTP y Mockito
     * para aislar el controlador de la capa de servicio.
     * */

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IEmployeeService employeeService;

    private static final String VALID_BODY = """
            {
                "name": "Juan Ruiz",
                "department": "Operaciones",
                "salary": 14000.00
            }
            """;

    private static final String INVALID_BODY = """
            {
                "name": "",
                "department": "Operaciones",
                "salary": -5
            }
            
            """;


    @Test
    void searchEmployeeNumber_returns200AndEmployee_whenItExists() throws Exception {
        // Arrange
        when(employeeService.searchEmployeeByNumber("EMP-0001"))
                .thenReturn(new EmployeeResponseDTO(
                        "Juan Pérez", "Logística", new BigDecimal("12000.00"), "EMP-0001"));

        // Act + Assert
        mockMvc.perform(get("/employees/EMP-0001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Juan Pérez"))
                .andExpect(jsonPath("$.employeeNumber").value("EMP-0001"));
    }

    @Test
    void searchEmployeeNumber_returns404WithErrorBody_whenEmployeeDoesNotExist() throws Exception{
        // Arrange
        when(employeeService.searchEmployeeByNumber("EMP-9999"))
                .thenThrow(new EmployeeNotFoundException("Empleado no encontrado con el número: EMP-9999"));

        // Act + Assert
        mockMvc.perform(get("/employees/EMP-9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Empleado no encontrado con el número: EMP-9999"));
    }

    @Test
    void createEmployee_returns201WithLocationHeader_whenRequestIsValid() throws Exception {
        // Arrange
        String body = """
                {
                    "name": "Maria López",
                    "department": "Operaciones",
                    "salary": 15000.50
                }
                """;

        when(employeeService.createEmployee(any(EmployeeRequestDTO.class)))
                .thenReturn(new EmployeeResponseDTO(
                        "Maria López", "Operaciones", new BigDecimal("15000.50"), "EMP-0004"));

        // Act + Assert
        mockMvc.perform(post("/employees")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(body))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/employees/EMP-0004"))
                .andExpect(jsonPath("$.employeeNumber").value("EMP-0004"));
    }

    @Test
    void createEmployee_returns400AndDoesNotCallService_whenRequestIsInvalid() throws Exception {

        String invalidBody = """
                {
                "name": "",
                "department": "Operaciones",
                "salary": -5
                }
                """;

        // Act + Assert
        mockMvc.perform(post("/employees")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(invalidBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.details").isArray())
                .andExpect(jsonPath("$.details[?(@.field == 'name')]").exists())
                .andExpect(jsonPath("$.details[?(@.field == 'salary')]").exists());

        verifyNoInteractions(employeeService);
    }

    @Test
    void listEmployee_returns200AndAllEmployees() throws Exception {
        // Arrange
        when(employeeService.listEmployee()).thenReturn(List.of(
                new EmployeeResponseDTO("Juan Pérez", "Logística", new BigDecimal("12000.00"), "EMP-0001"),
                new EmployeeResponseDTO("María López","Operaciones", new BigDecimal("15000.50"), "EMP-0002")
        ));

        // Act + Assert
        mockMvc.perform(get("/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].employeeNumber").value("EMP-0001"))
                .andExpect(jsonPath("$[1].employeeNumber").value("EMP-0002"));
    }

    @Test
    void searchEmployeeByName_returns200AndMatches() throws Exception {
        // Arrange
        when(employeeService.searchEmployeeByName("maría")).thenReturn(List.of(
                new EmployeeResponseDTO("María López", "Operaciones", new BigDecimal("15000.50"), "EMP-0002")
        ));

        // Act + Assert
        mockMvc.perform(get("/employees/search").param("name","maría"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("María López"));
    }

    @Test
    void searchEmployeeByName_returns200AndEmptyList_whenNoMatches() throws Exception{
        // Arrange
        when(employeeService.searchEmployeeByName("xyz"))
                .thenReturn(List.of());

        // Act + Assert
        mockMvc.perform(get("/employees/search").param("name", "xyz"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void searchEmployeeByName_returns400_whenNameParamIsMissing() throws Exception {
        // Act + Assert
        mockMvc.perform(get("/employees/search"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.message").value("El parámetro 'name' es obligatorio"));

        verifyNoInteractions(employeeService);
    }

    @Test
    void updateEmployee_returns200AndUpdatedEmployee_whenRequestIsValid() throws Exception {
        // Arrange
        when(employeeService.updateEmployee(eq("EMP-0001"), any(EmployeeRequestDTO.class)))
                .thenReturn(new EmployeeResponseDTO("Juan Ruiz", "Operaciones", new BigDecimal("14000.00"), "EMP-0001"));

        // Act + Assert
        mockMvc.perform(put("/employees/EMP-0001")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(VALID_BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Juan Ruiz"))
                .andExpect(jsonPath("$.employeeNumber").value("EMP-0001"));
    }

    @Test
    void updateEmployee_returns404_whenEmployeeDoesNotExist() throws Exception {
        // Arrange
        when(employeeService.updateEmployee(eq("EMP-9999"), any(EmployeeRequestDTO.class)))
                    .thenThrow(new EmployeeNotFoundException("Empleado no encontrado con el número: EMP-9999"));

        // Act + Assert
        mockMvc.perform(put("/employees/EMP-9999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID_BODY))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND"));
    }

    @Test
    void updateEmployee_returns400AndDoesNotCallService_whenRequestIsInvalid() throws Exception {
        // Act + Assert
        mockMvc.perform(put("/employees/EMP-0001")
                .contentType(MediaType.APPLICATION_JSON)
                .content(INVALID_BODY))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"));

        verifyNoInteractions(employeeService);
    }

    @Test
    void deleteEmployee_returns204_whenEmployeeExists() throws Exception {
        // Act + Assert
        mockMvc.perform(delete("/employees/EMP-0001"))
                .andExpect(status().isNoContent());

        verify(employeeService).deleteEmployee("EMP-0001");
    }

    @Test
    void deleteEmployee_returns404_whenEmployeeDoesNotExist() throws Exception {
        // Arrange
        doThrow(new EmployeeNotFoundException("Empleado no encontrado con el número: EMP-9999"))
                .when(employeeService).deleteEmployee("EMP-9999");

        // Act + Assert
        mockMvc.perform(delete("/employees/EMP-9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND"));
    }

    @Test
    void createEmployee_returns400_whenJsonIsMalformed() throws Exception {
        // Act + Assert
        mockMvc.perform(post("/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{ esto no es json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("El cuerpo de la petición es inválido o tiene un formato incorrecto."))
                .andExpect(jsonPath("$.details").isEmpty());

        verifyNoInteractions(employeeService);
    }

    @Test
    void createEmployee_returns400_whenBodyHasUnknownProperty() throws Exception {
        String bodyWithExtraField = """
                {
                    "name": "Maria López",
                    "department": "Operaciones",
                    "salary": 15000.50,
                    "bonus": 100
                }
                """;

        // Act + Assert
        mockMvc.perform(post("/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(bodyWithExtraField))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("El cuerpo de la petición contiene uno o más campos no permitidos."))
                .andExpect(jsonPath("$.details[0].field").value("bonus"))
                .andExpect(jsonPath("$.details[0].message").value("Campo no permitido"));

        verifyNoInteractions(employeeService);
    }

    @Test
    void deleteOnCollection_returns405() throws Exception {
        // Act + Assert
        mockMvc.perform(delete("/employees"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.error").value("METHOD_NOT_ALLOWED"))
                .andExpect(jsonPath("$.message").value("El método 'DELETE' no está permitido para esta ruta"));
    }

    @Test
    void createEmployee_returns415_whenContentTypeIsNotJson() throws Exception {
        // Act + Assert
        mockMvc.perform(post("/employees")
                .contentType(MediaType.TEXT_PLAIN)
                .content("hola"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.error").value("UNSUPPORTED_MEDIA_TYPE"));
    }

    @Test
    void listEmployee_returns500WithoutLeakingDetails_whenUnexpectedErrorOccurs() throws Exception {
        // Arrange
        when(employeeService.listEmployee())
                .thenThrow(new RuntimeException("fallo interno con datos sensibles"));
        // Act + Assert
        mockMvc.perform(get("/employees"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("INTERNAL_ERROR"))
                .andExpect(jsonPath("$.message").value("Error interno del servidor"));
    }



}
