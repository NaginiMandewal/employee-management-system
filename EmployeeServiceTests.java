package com.example.employee;

import com.example.employee.dto.EmployeeDTO;
import com.example.employee.service.EmployeeServiceImpl;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertThrows;

/** Business-rule tests. Every rule fails before the repository is touched, so no database is needed. */
class EmployeeServiceTests {

    private final EmployeeServiceImpl service = new EmployeeServiceImpl(null);

    private EmployeeDTO dto(String name, LocalDate doj, String salary) {
        return new EmployeeDTO(null, name, doj, "Male", salary == null ? null : new BigDecimal(salary));
    }

    @Test
    void rejectsBlankName() {
        assertThrows(IllegalArgumentException.class, () -> service.addEmployee(dto("  ", LocalDate.now(), "1000")));
    }

    @Test
    void rejectsFutureJoiningDate() {
        assertThrows(IllegalArgumentException.class,
                () -> service.addEmployee(dto("Test", LocalDate.now().plusDays(1), "1000")));
    }

    @Test
    void rejectsZeroSalary() {
        assertThrows(IllegalArgumentException.class, () -> service.addEmployee(dto("Test", LocalDate.now(), "0")));
    }

    @Test
    void rejectsNegativeYears() {
        assertThrows(IllegalArgumentException.class, () -> service.findByMinExperience(-1));
    }

    @Test
    void rejectsNonPositiveMinSalary() {
        assertThrows(IllegalArgumentException.class, () -> service.findByMinSalary(BigDecimal.ZERO));
    }

    @Test
    void rejectsBlankPrefix() {
        assertThrows(IllegalArgumentException.class, () -> service.findByNamePrefix(" "));
    }
}
