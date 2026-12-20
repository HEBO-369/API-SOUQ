
import { Component, OnInit, inject, signal, computed ,HostListener} from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Admin } from '../../model/Admin';
import { CreateAdminRequest } from '../../model/CreateAdminRequest';
import { AdminService } from '../../service/AdminService';
@Component({
  selector: 'app-admin-management',
  standalone: true,
  imports: [ReactiveFormsModule, DatePipe],
  templateUrl: './admin-management-component.html',
  styleUrl: './admin-management-component.css',
})
export class AdminManagementComponent implements OnInit {
  private adminService = inject(AdminService);
  private fb = inject(FormBuilder);

  admins = signal<Admin[]>([]);
  loading = signal(false);
  saving = signal(false);
  showForm = signal(false);
  errorMsg = signal('');
  successMsg = signal('');

  activeCount = computed(
    () => this.admins().filter((a) => a.adminStatus === 'ACTIVE').length
  );

  form = this.fb.nonNullable.group({
    firstName: ['', [Validators.required, Validators.maxLength(100)]],
    lastName: ['', [Validators.required, Validators.maxLength(100)]],
    email: ['', [Validators.required, Validators.email]],
    username: ['', [Validators.required, Validators.maxLength(100)]],

    password: ['', [Validators.required, Validators.minLength(8)]],
  });

  ngOnInit(): void {
    this.loadAdmins();
  }

  loadAdmins(): void {
    this.loading.set(true);
    this.errorMsg.set('');
    this.adminService.getAllAdmins().subscribe({
      next: (data) => {
        this.admins.set(data);
        this.loading.set(false);
      },
      error: () => {
        this.errorMsg.set('Could not load admins. Please try again.');
        this.loading.set(false);
      },
    });
  }

openForm(): void {
  this.form.reset();
  this.errorMsg.set('');
  this.showForm.set(true);
}

closeForm(): void {
  this.showForm.set(false);
  this.form.reset();
  this.errorMsg.set('');
}

@HostListener('document:keydown.escape')
onEscape(): void {
  if (this.showForm()) this.closeForm();
}

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const body: CreateAdminRequest = {
      ...this.form.getRawValue(),
      adminLevel: 'NORMAL_ADMIN', // super admin can only create normal admins
    };

    this.saving.set(true);
    this.errorMsg.set('');

    this.adminService.createAdmin(body).subscribe({
 next: () => {
  this.saving.set(false);
  this.showForm.set(false);
  this.form.reset();
  this.loadAdmins();          
  this.flashSuccess('Admin created successfully.');
},
      error: (err) => {
        this.saving.set(false);
        this.errorMsg.set(
          err.status === 409
            ? 'An account with this email and username  already exists.'
            : 'Could not create admin. Please try again.'
        );
      },
    });
  }

  deactivate(admin: Admin): void {
    if (admin.adminLevel === 'SUPER_ADMIN') return;
    const ok = confirm(
      `Deactivate ${admin.firstName} ${admin.lastName}? They will no longer be able to log in.`
    );
    if (!ok) return;

    this.adminService.deactivateAdmin(admin.id).subscribe({
      next: () => {
        this.admins.update((list) =>
          list.map((a) =>
            a.id === admin.id ? { ...a, adminStatus: 'NOT_ACTIVE' } : a
          )
        );
        this.flashSuccess('Admin deactivated.');
      },
      error: () => this.errorMsg.set('Could not deactivate admin.'),
    });
  }
  activate(admin: Admin): void {
  this.adminService.activateAdmin(admin.id).subscribe({
    next: () => {
      this.admins.update((list) =>
        list.map((a) =>
          a.id === admin.id ? { ...a, adminStatus: 'ACTIVE' } : a
        )
      );
      this.flashSuccess('Admin activated.');
    },
    error: () => this.errorMsg.set('Could not activate admin.'),
  });
}

  trackById(_: number, a: Admin): number {
    return a.id;
  }

  private flashSuccess(msg: string): void {
    this.successMsg.set(msg);
    setTimeout(() => this.successMsg.set(''), 3000);
  }
}