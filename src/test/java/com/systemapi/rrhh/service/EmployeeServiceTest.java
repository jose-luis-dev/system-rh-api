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
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias para EmployeeService.
 *
 * Se verifica el comportamiento de los casos de uso relacionados
 * con la gestión de empleados:
 * - Creación
 * - Búsqueda por número y nombre
 * - Listado
 * - Actualización
 * - Eliminación
 *
 *  Se utiliza Mockito para simular el repositorio y aislar
 *  la lógica del servicio durante las pruebas.
 * */

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    // Permite utilizar el comportamiento real del mapper durante las pruebas.
    @Spy
    private EmployeeMapper employeeMapper = new EmployeeMapper();

    @InjectMocks
    private EmployeeService employeeService;

    private Employee existingEmployee(Long id, String name, String department, String salary) {
        return Employee.builder()
                .id(id)
                .name(name)
                .department(department)
                .salary(new BigDecimal(salary))
                .employeeNumber(String.format("EMP-%04d", id))
                .build();
    }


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


    @Test
    void listEmployee_returnsAllEmployeesAsDtos(){

        // Arrange
        when(employeeRepository.findAll()).thenReturn(List.of(
                existingEmployee(1L, "Juan Pérez", "Logística", "12000.00"),
                existingEmployee(2L, "Maria López", "Operaciones","15000.50")
        ));

        // Act
        List<EmployeeResponseDTO> result = employeeService.listEmployee();

        // Assert
        assertThat(result).extracting(EmployeeResponseDTO::employeeNumber)
                .containsExactly("EMP-0001", "EMP-0002");
    }

    @Test
    void searchEmployeeByName_returnsMatchingEmployee() {
        // Arrange
        when(employeeRepository.findByNameContainingIgnoreCase("maría"))
                .thenReturn(List.of(existingEmployee(2L, "María López", "Operaciones", "15000.50")));

        // Act
        List<EmployeeResponseDTO> result = employeeService.searchEmployeeByName("maría");

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.get(0).name()).isEqualTo("María López");
    }

    @Test
    void searchEmployeeName_returnsEmptyList_whenNothingMatches(){
        // Arrange
        when(employeeRepository.findByNameContainingIgnoreCase("xyz"))
                .thenReturn(List.of());

        // Act
        List<EmployeeResponseDTO> result = employeeService.searchEmployeeByName("xyz");

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    void updateEmployee_changesFieldsAndKeepsEmployeeNumber_whenEmployeeExists(){
        // Arrange
        Employee existing = existingEmployee(1L,"Juan Pérez","Logística", "12000.00");
        EmployeeRequestDTO request =
                new EmployeeRequestDTO("Juan Ruiz", "Operaciones", new BigDecimal("14000.00"));
        when(employeeRepository.findByEmployeeNumber("EMP-0001")).thenReturn(Optional.of(existing));

        // Act
        EmployeeResponseDTO result = employeeService.updateEmployee("EMP-0001", request);

        // Assert
        assertThat(result.name()).isEqualTo("Juan Ruiz");
        assertThat(result.department()).isEqualTo("Operaciones");
        assertThat(result.salary()).isEqualByComparingTo("14000.00");
        assertThat(result.employeeNumber()).isEqualTo("EMP-0001");

    }

    @Test
    void updateEmployee_throwsNotFound_whenEmployeeDoesNotExist(){
        // Arrange
        EmployeeRequestDTO request =
                new EmployeeRequestDTO("Juan Ruiz", "Operaciones", new BigDecimal("14000.00"));

        when(employeeRepository.findByEmployeeNumber("EMP-9999")).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> employeeService.updateEmployee("EMP-9999", request))
                .isInstanceOf(EmployeeNotFoundException.class)
                .hasMessageContaining("EMP-9999");
    }

    @Test
    void deleteEmployee_deletesTheEmployee_whenItExists(){
        // Arrange
        Employee existing = existingEmployee(1L, "Juan Pérez", "Logística", "12000.00");
        when(employeeRepository.findByEmployeeNumber("EMP-0001")).thenReturn(Optional.of(existing));

        // Act
        employeeService.deleteEmployee("EMP-0001");
        // Assert
        verify(employeeRepository).delete(existing);
    }

    @Test
    void deleteEmployee_throwsNotFoundAndDeletesNothing_whenEmployeeDoesNotExist(){
        // Arrange
        when(employeeRepository.findByEmployeeNumber("EMP-9999")).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> employeeService.deleteEmployee("EMP-9999"))
                .isInstanceOf(EmployeeNotFoundException.class)
                .hasMessageContaining("EMP-9999");

        // Assert
        verify(employeeRepository, never()).delete(any(Employee.class));
    }

}
