package com.example.employee.controller;

import com.example.employee.dto.EmployeeDTO;
import com.example.employee.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/** Layer 1 - REST endpoints under /api/v1/employees. */
@RestController
@RequestMapping("/api/v1/employees")
public class EmployeeController {

    private final EmployeeService service;

    public EmployeeController(EmployeeService service) {
        this.service = service;
    }

    /** EmpAdd - 201 Created. */
    @PostMapping
    public ResponseEntity<EmployeeDTO> empAdd(@Valid @RequestBody EmployeeDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addEmployee(dto));
    }

    /** EmpDisplay - 200 OK. */
    @GetMapping
    public ResponseEntity<List<EmployeeDTO>> empDisplay() {
        return ResponseEntity.ok(service.getAllEmployees());
    }

    /** EmpGetById - 200 OK / 404 Not Found. */
    @GetMapping("/{empNo}")
    public ResponseEntity<EmployeeDTO> empGetById(@PathVariable Integer empNo) {
        return ResponseEntity.ok(service.getEmployeeById(empNo));
    }

    /** EmpUpdate - 200 OK / 404 Not Found. */
    @PutMapping("/{empNo}")
    public ResponseEntity<EmployeeDTO> empUpdate(@PathVariable Integer empNo,
                                                 @Valid @RequestBody EmployeeDTO dto) {
        return ResponseEntity.ok(service.updateEmployee(empNo, dto));
    }

    /** EmpDelete - 204 No Content / 404 Not Found. */
    @DeleteMapping("/{empNo}")
    public ResponseEntity<Void> empDelete(@PathVariable Integer empNo) {
        service.deleteEmployee(empNo);
        return ResponseEntity.noContent().build();
    }

    /** Report: names starting with a letter/prefix (case-insensitive). */
    @GetMapping("/reports/prefix")
    public ResponseEntity<List<EmployeeDTO>> reportPrefix(@RequestParam String letter) {
        return ResponseEntity.ok(service.findByNamePrefix(letter));
    }

    /** Report: employees with at least N years of service. */
    @GetMapping("/reports/experience")
    public ResponseEntity<List<EmployeeDTO>> reportExperience(@RequestParam int years) {
        return ResponseEntity.ok(service.findByMinExperience(years));
    }

    /** Report: employees earning at least a given salary. */
    @GetMapping("/reports/salary")
    public ResponseEntity<List<EmployeeDTO>> reportSalary(@RequestParam BigDecimal minSalary) {
        return ResponseEntity.ok(service.findByMinSalary(minSalary));
    }
}
