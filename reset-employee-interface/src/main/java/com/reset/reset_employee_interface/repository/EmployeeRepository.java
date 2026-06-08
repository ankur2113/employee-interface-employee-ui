package com.reset.reset_employee_interface.repository;

import com.reset.reset_employee_interface.entity.Employee;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

public interface EmployeeRepository extends ReactiveCrudRepository<Employee, Long> {

    Flux<Employee> findByDepartment(String department);

    Flux<Employee> findByActive(Boolean active);
}
