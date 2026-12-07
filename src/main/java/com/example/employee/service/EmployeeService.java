package com.example.employee.service;

import com.example.employee.dto.EmployeeDTO;

import java.math.BigDecimal;
import java.util.List;

/** Layer 2: business logic contract. */
public interface EmployeeService {

    EmployeeDTO addEmployee(EmployeeDTO dto);

    List<EmployeeDTO> getAllEmployees();

    EmployeeDTO getEmployeeById(Integer empNo);

    EmployeeDTO updateEmployee(Integer empNo, EmployeeDTO dto);

    void deleteEmployee(Integer empNo);

    List<EmployeeDTO> findByNamePrefix(String letter);

    List<EmployeeDTO> findByMinExperience(int years);

    List<EmployeeDTO> findByMinSalary(BigDecimal minSalary);
}
