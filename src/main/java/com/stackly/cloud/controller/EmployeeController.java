package com.stackly.cloud.controller;

import com.stackly.cloud.dto.DocumentDto;
import com.stackly.cloud.dto.EmployeeDto;
import com.stackly.cloud.dto.EmploymentDetailDto;
import com.stackly.cloud.dto.SkillDto;
import com.stackly.cloud.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    @PostMapping("/create")
    public ResponseEntity<EmployeeDto> createEmployee(@Valid @RequestBody EmployeeDto employeeDto) {
        return new ResponseEntity<>(employeeService.createEmployee(employeeDto), HttpStatus.CREATED);
    }

    @GetMapping("/getAll")
    public ResponseEntity<List<EmployeeDto>> getAllEmployees() {
        return ResponseEntity.ok(employeeService.getAllEmployees());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmployeeDto> getEmployeeById(@PathVariable Long id) {
        return ResponseEntity.ok(employeeService.getEmployeeById(id));
    }

    @PutMapping("/{id}/employment-details")
    public ResponseEntity<EmployeeDto> updateEmploymentDetails(
            @PathVariable Long id,
            @Valid @RequestBody EmploymentDetailDto detailDto) {
        return ResponseEntity.ok(employeeService.updateEmploymentDetails(id, detailDto));
    }

    @PostMapping("/{id}/documents")
    public ResponseEntity<EmployeeDto> addDocument(
            @PathVariable Long id,
            @Valid @RequestBody DocumentDto docDto) {
        return ResponseEntity.ok(employeeService.addDocument(id, docDto));
    }

    @PostMapping("/{id}/skills")
    public ResponseEntity<EmployeeDto> addSkill(
            @PathVariable Long id,
            @Valid @RequestBody SkillDto skillDto) {
        return ResponseEntity.ok(employeeService.addSkill(id, skillDto));
    }

    @PutMapping("/{id}/skills/{skillId}")
    public ResponseEntity<EmployeeDto> updateSkill(
            @PathVariable Long id,
            @PathVariable Long skillId,
            @Valid @RequestBody SkillDto skillDto) {

        return ResponseEntity.ok(employeeService.updateSkill(id, skillId, skillDto));
    }
}
