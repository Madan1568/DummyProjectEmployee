package com.stackly.cloud.service;

import com.stackly.cloud.dto.DocumentDto;
import com.stackly.cloud.dto.EmployeeDto;
import com.stackly.cloud.dto.EmploymentDetailDto;
import com.stackly.cloud.dto.SkillDto;
import com.stackly.cloud.model.Document;
import com.stackly.cloud.model.Employee;
import com.stackly.cloud.model.EmploymentDetail;
import com.stackly.cloud.model.Skill;
import com.stackly.cloud.repository.DocumentRepository;
import com.stackly.cloud.repository.EmployeeRepository;
import com.stackly.cloud.repository.SkillRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DocumentRepository documentRepository;
    private final SkillRepository skillRepository;

    public EmployeeService(EmployeeRepository employeeRepository,
                           DocumentRepository documentRepository,
                           SkillRepository skillRepository) {
        this.employeeRepository = employeeRepository;
        this.documentRepository = documentRepository;
        this.skillRepository = skillRepository;
    }

    @Transactional
    public EmployeeDto createEmployee(EmployeeDto dto) {
        Employee employee = new Employee();
        employee.setFirstName(dto.firstName());
        employee.setLastName(dto.lastName());
        employee.setEmail(dto.email());
        employee.setPhoneNumber(dto.phoneNumber());
        employee.setGender(dto.gender());
        employee.setDateOfBirth(dto.dateOfBirth());

        Employee saved = employeeRepository.save(employee);
        return mapToDto(saved);
    }

    @Transactional(readOnly = true)
    public List<EmployeeDto> getAllEmployees() {
        return employeeRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public EmployeeDto getEmployeeById(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found"));
        return mapToDto(employee);
    }

    @Transactional
    public EmployeeDto updateEmploymentDetails(Long employeeId, EmploymentDetailDto detailDto) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        EmploymentDetail detail = employee.getEmploymentDetail();
        if (detail == null) {
            detail = new EmploymentDetail();
        }

        detail.setJobTitle(detailDto.jobTitle());
        detail.setDepartment(detailDto.department());
        detail.setHireDate(detailDto.hireDate());
        detail.setEmploymentType(detailDto.employmentType());
        detail.setSalary(detailDto.salary());

        employee.setEmploymentDetail(detail);

        return mapToDto(employeeRepository.save(employee));
    }

    @Transactional
    public EmployeeDto addDocument(Long employeeId, DocumentDto docDto) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        Document document = new Document();
        document.setDocumentType(docDto.documentType());
        document.setDocumentName(docDto.documentName());
        document.setDocumentUrl(docDto.documentUrl());

        employee.addDocument(document);
        employeeRepository.save(employee);

        return mapToDto(employee);
    }

    @Transactional
    public EmployeeDto addSkill(Long employeeId, SkillDto skillDto) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        Skill skill = new Skill();
        skill.setName(skillDto.name());
        skill.setLevel(skillDto.level());
        skill.setCertificationName(skillDto.certificationName());
        skill.setIssueDate(skillDto.issueDate());

        employee.addSkill(skill);
        employeeRepository.save(employee);

        return mapToDto(employee);
    }


    @Transactional
    public EmployeeDto updateSkill(Long employeeId, Long skillId, SkillDto skillDto) {

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        Skill skill = employee.getSkills().stream()
                .filter(s -> s.getId().equals(skillId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Skill not found with id: " + skillId));

        skill.setName(skillDto.name());
        skill.setLevel(skillDto.level());
        skill.setCertificationName(skillDto.certificationName());
        skill.setIssueDate(skillDto.issueDate());

        employeeRepository.save(employee);

        return mapToDto(employee);
    }

    private EmployeeDto mapToDto(Employee e) {
        EmploymentDetailDto detailDto = null;
        if (e.getEmploymentDetail() != null) {
            var d = e.getEmploymentDetail();
            detailDto = new EmploymentDetailDto(d.getId(), d.getJobTitle(), d.getDepartment(), d.getHireDate(), d.getEmploymentType(), d.getSalary());
        }

        List<DocumentDto> docDtos = e.getDocuments().stream()
                .map(doc -> new DocumentDto(doc.getId(), doc.getDocumentType(), doc.getDocumentName(), doc.getDocumentUrl(), doc.getUploadDate()))
                .collect(Collectors.toList());

        List<SkillDto> skillDtos = e.getSkills().stream()
                .map(s -> new SkillDto(s.getId(), s.getName(), s.getLevel(), s.getCertificationName(), s.getIssueDate()))
                .collect(Collectors.toList());

        return new EmployeeDto(
                e.getId(), e.getFirstName(), e.getLastName(), e.getEmail(),
                e.getPhoneNumber(), e.getGender(), e.getDateOfBirth(),
                detailDto, docDtos, skillDtos
        );
    }

}
