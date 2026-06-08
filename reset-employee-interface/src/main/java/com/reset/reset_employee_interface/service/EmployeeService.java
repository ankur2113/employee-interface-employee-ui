package com.reset.reset_employee_interface.service;

import com.reset.reset_employee_interface.dto.EmployeeRequest;
import com.reset.reset_employee_interface.dto.EmployeeResponse;
import com.reset.reset_employee_interface.entity.Employee;
import com.reset.reset_employee_interface.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    public Flux<EmployeeResponse> getAllEmployees() {
        return employeeRepository.findAll()
                .map(this::toResponse);
    }

    public Mono<EmployeeResponse> getEmployeeById(Long id) {
        return employeeRepository.findById(id)
                .switchIfEmpty(Mono.error(new RuntimeException("Employee not found with id: " + id)))
                .map(this::toResponse);
    }

    public Mono<EmployeeResponse> createEmployee(EmployeeRequest request) {
        Employee employee = Employee.builder()
                .firstName(request.firstName())
                .lastName(request.lastName())
                .email(request.email())
                .department(request.department())
                .salary(request.salary())
                .active(request.active() != null ? request.active() : true)
                .build();

        return employeeRepository.save(employee)
                .map(this::toResponse);
    }

    public Mono<EmployeeResponse> updateEmployee(Long id, EmployeeRequest request) {
        return employeeRepository.findById(id)
                .switchIfEmpty(Mono.error(new RuntimeException("Employee not found with id: " + id)))
                .flatMap(existingEmployee -> {
                    existingEmployee.setFirstName(request.firstName());
                    existingEmployee.setLastName(request.lastName());
                    existingEmployee.setEmail(request.email());
                    existingEmployee.setDepartment(request.department());
                    existingEmployee.setSalary(request.salary());
                    existingEmployee.setActive(request.active() != null ? request.active() : existingEmployee.getActive());

                    return employeeRepository.save(existingEmployee);
                })
                .map(this::toResponse);
    }

    public Mono<Void> deleteEmployee(Long id) {
        return employeeRepository.findById(id)
                .switchIfEmpty(Mono.error(new RuntimeException("Employee not found with id: " + id)))
                .flatMap(employeeRepository::delete);
    }

    private EmployeeResponse toResponse(Employee employee) {
        return new EmployeeResponse(
                employee.getId(),
                employee.getFirstName(),
                employee.getLastName(),
                employee.getEmail(),
                employee.getDepartment(),
                employee.getSalary(),
                employee.getActive()
        );
    }
}
