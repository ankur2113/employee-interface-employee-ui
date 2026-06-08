import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { Employee } from 'src/app/core/models/employee.model';
import { EmployeeService } from 'src/app/core/services/employee.service';

@Component({
  selector: 'app-employee-form',
  templateUrl: './employee-form.component.html',
  styleUrls: ['./employee-form.component.scss']
})
export class EmployeeFormComponent implements OnInit{

  employeeForm!: FormGroup;
  employeeId!: number;
  isEditMode = false;
  loading = false;
  errorMessage = '';

  constructor(
    private fb: FormBuilder,
    private employeeService: EmployeeService,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.createForm();

    const id = this.route.snapshot.paramMap.get('id');

    if (id) {
      this.employeeId = Number(id);
      this.isEditMode = true;
      this.loadEmployee(this.employeeId);
    }
  }

  createForm(): void {
    this.employeeForm = this.fb.group({
      firstName: ['', [Validators.required]],
      lastName: ['', [Validators.required]],
      email: ['', [Validators.required, Validators.email]],
      department: ['', [Validators.required]],
      salary: [null, [Validators.required, Validators.min(1)]],
      active: [true]
    });
  }

  loadEmployee(id: number): void {
    this.loading = true;

    this.employeeService.getEmployeeById(id).subscribe({
      next: (employee: Employee) => {
        this.employeeForm.patchValue(employee);
        this.loading = false;
      },
      error: () => {
        this.errorMessage = 'Failed to load employee';
        this.loading = false;
      }
    });
  }

  onSubmit(): void {
    if (this.employeeForm.invalid) {
      this.employeeForm.markAllAsTouched();
      return;
    }

    const employee: Employee = this.employeeForm.value;

    if (this.isEditMode) {
      this.employeeService.updateEmployee(this.employeeId, employee).subscribe({
        next: () => this.router.navigate(['/employees']),
        error: () => this.errorMessage = 'Failed to update employee'
      });
    } else {
      this.employeeService.createEmployee(employee).subscribe({
        next: () => this.router.navigate(['/employees']),
        error: () => this.errorMessage = 'Failed to create employee'
      });
    }
  }

  get firstName() {
    return this.employeeForm.get('firstName');
  }

  get lastName() {
    return this.employeeForm.get('lastName');
  }

  get email() {
    return this.employeeForm.get('email');
  }

  get department() {
    return this.employeeForm.get('department');
  }

   get salary() {
    return this.employeeForm.get('salary');
  }

}
