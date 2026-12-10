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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@WebMvcTest(EmployeeController.class)
public class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IEmployeeService employeeService;

    @Test
    void searchEmployeeNumber_returns200AndEmployee_whenItExists() throws Exception {
        when(employeeService.searchEmployeeByNumber("EMP-0001"))
                .thenReturn(new EmployeeResponseDTO(
                        "Juan Pérez", "Logística", new BigDecimal("12000.00"), "EMP-0001"));

        mockMvc.perform(get("/employees/EMP-0001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Juan Pérez"))
                .andExpect(jsonPath("$.employeeNumber").value("EMP-0001"));
    }

    @Test
    void searchEmployeeNumber_returns404WithErrorBody_whenEmployeeDoesNotExist() throws Exception{
        when(employeeService.searchEmployeeByNumber("EMP-9999"))
                .thenThrow(new EmployeeNotFoundException("Empleado no encontrado con el número: EMP-9999"));

        mockMvc.perform(get("/employees/EMP-9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Empleado no encontrado con el número: EMP-9999"));
    }

    @Test
    void createEmployee_returns201WithLocationHeader_whenRequestIsValid() throws Exception {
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


}
