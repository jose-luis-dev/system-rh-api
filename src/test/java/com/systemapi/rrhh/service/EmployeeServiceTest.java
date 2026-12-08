package com.systemapi.rrhh.service;

import com.systemapi.rrhh.dto.EmployeeRequestDTO;
import com.systemapi.rrhh.dto.EmployeeResponseDTO;
import com.systemapi.rrhh.exception.EmployeeNotFoundException;
import com.systemapi.rrhh.mapper.EmployeeMapper;
import com.systemapi.rrhh.model.Employee;
import com.systemapi.rrhh.repository.EmployeeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Spy
    private EmployeeMapper employeeMapper = new EmployeeMapper();

    @InjectMocks
    private EmployeeService employeeService;

    @Test
    void createEmployee_assignsEmployeeNumberFromGeneratedId(){
        // Arrange
        EmployeeRequestDTO request =
                new EmployeeRequestDTO("Fernanda López", "Operaciones", new BigDecimal("15000.50"));
        Employee saved = Employee.builder()
                .id(4L)
                .name("Fernanda López")
                .department("Operaciones")
                .salary(new BigDecimal("15000.50"))
                .build();
        when(employeeRepository.save(any(Employee.class))).thenReturn(saved);

        // Act
        EmployeeResponseDTO result = employeeService.createEmployee(request);

        // Assert
        assertThat(result.employeeNumber()).isEqualTo("EMP-0004");
        assertThat(result.name()).isEqualTo("Fernanda López");
        verify(employeeRepository).save(any(Employee.class));
    }

    @Test
    void searchEmployeeByNumber_returnDto_whenEmployeeExists(){
        // Arrange
        Employee employee = Employee.builder()
                .id(1L)
                .name("Juan Pérez")
                .department("Logística")
                .salary(new BigDecimal("12000.00"))
                .employeeNumber("EMP-0001")
                .build();
        when(employeeRepository.findByEmployeeNumber("EMP-0001")).thenReturn(Optional.of(employee));

        // Act
        EmployeeResponseDTO result = employeeService.searchEmployeeByNumber("EMP-0001");

        // Assert
        assertThat(result.employeeNumber()).isEqualTo("EMP-0001");
        assertThat(result.name()).isEqualTo("Juan Pérez");

    }

    @Test
    void searchEmployeeByNumber_throwsNotFound_whenEmployeeDoesNotExist(){
        // Arrange
        when(employeeRepository.findByEmployeeNumber("EMP-9999")).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(()-> employeeService.searchEmployeeByNumber("EMP-9999"))
                .isInstanceOf(EmployeeNotFoundException.class)
                .hasMessageContaining("EMP-9999");
    }

}
