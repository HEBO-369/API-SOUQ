import { Component, HostListener, OnInit,inject,signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import {
  AbstractControl, FormBuilder, FormControl, FormGroup,
  ReactiveFormsModule, ValidationErrors, Validators
} from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { User } from '../../model/user';
import { ProfileService } from '../../service/ProfileService';
import { Auth } from '../../../../core/services/auth';
import { UserProjectsList } from '../../components/user-projects-list/user-projects-list';
type TextField = 'firstName' | 'lastName' | 'email';
type EditField = TextField | 'password';
type ProfileTab = 'profile' | 'published' | 'subscribed';
interface Feedback { type: 'success' | 'error'; text: string; }

@Component({
  selector: 'app-edit-profile',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink, UserProjectsList],
  templateUrl: './profile.html',
  styleUrls: ['./profile.css']
})
export class Profile implements OnInit {
    private auth = inject(Auth);
  userId!: number;
  user: User | null = null;
  loading = true;
  loadError = '';

  private router = inject(Router);
  activeTab = signal<ProfileTab>("profile");
  // modal state
  editing: EditField | null = null;
  saving = false;
  modalError = '';
  pageSuccess = '';
  show = { old: false, new: false, confirm: false };

  textControl = new FormControl('', { nonNullable: true });
  passwordForm!: FormGroup;

  readonly configs: Record<TextField, TextFieldConfig> = {
    firstName: {
      title: 'Update First Name',
      description: 'Update your first name. This change will be reflected across your account.',
      label: 'First name', inputType: 'text', maxLength: 100
    },
    lastName: {
      title: 'Update Last Name',
      description: 'Update your last name. This change will be reflected across your account.',
      label: 'Last name', inputType: 'text', maxLength: 100
    },
    //  username: {
    //   title: 'Update First Name',
    //   description: 'Update your first name. This change will be reflected across your account.',
    //   label: 'First name', inputType: 'text', maxLength: 100
    // },
    email: {
      title: 'Update Email Address',
      description: 'Enter the new email address you want to use for your account.',
      label: 'Email address', inputType: 'email', maxLength: 255
    }
  };

  constructor(
    private fb: FormBuilder,
    private route: ActivatedRoute,
    private profileService: ProfileService
  ) {}

  ngOnInit(): void {
    const initialtab = this.route.snapshot.queryParamMap.get('tab');
    if(initialtab === 'published' || initialtab === 'subscribed' || initialtab === 'profile') {
      this.activeTab.set(initialtab);
    }
    this.passwordForm = this.fb.group(
      {
        oldPassword: ['', Validators.required],
        newPassword: ['', [Validators.required, Validators.minLength(8)]],
        confirmPassword: ['', Validators.required]
      },
      { validators: this.passwordsMatch }
    );

    const id = this.auth.userId;
    if (id === null) {
      this.loadError = 'Session expired. Please log in again.';
      this.loading = false;
      return;
    }
    this.userId = id;
    this.loadUser();
  }

  setTab(tab: ProfileTab): void {
    this.activeTab.set(tab);
    this.router.navigate([], {
      relativeTo: this.route,
      queryParams: { tab },
      queryParamsHandling: 'merge',
      replaceUrl: true,
    });
  }

  get fullName(): string {
    return [this.user?.firstName, this.user?.lastName].filter(Boolean).join(' ') || this.user?.email || '';
  }

  get initial(): string {
    return (this.fullName.charAt(0) || '?').toUpperCase();
  }

  get isLocalUser(): boolean {
    return this.user?.authenticationProvider === 'LOCAL';
  }

  get isSeller(): boolean {
    return Boolean(this.auth.currentUser()?.hasSellerProfile);
  }

  get currentConfig(): TextFieldConfig | null {
    return this.editing && this.editing !== 'password' ? this.configs[this.editing] : null;
  }

  get modalTitle(): string {
    return this.editing === 'password' ? 'Change Password' : this.currentConfig?.title ?? '';
  }

  get modalDescription(): string {
    return this.editing === 'password'
      ? 'Enter your current password, then choose a new one of at least 8 characters.'
      : this.currentConfig?.description ?? '';
  }

  /** Save is enabled only when the value is valid AND actually changed */
  get canSave(): boolean {
    if (this.saving || !this.editing) return false;
    if (this.editing === 'password') return this.passwordForm.valid;
    const original = (this.user?.[this.editing] ?? '') as string;
    const value = this.textControl.value.trim();
    return this.textControl.valid && value.length > 0 && value !== original;
  }

  private passwordsMatch(group: AbstractControl): ValidationErrors | null {
    return group.get('newPassword')?.value === group.get('confirmPassword')?.value
      ? null : { mismatch: true };
  }

  loadUser(): void {
      console.log('loadUser called');
    this.profileService.getUser(this.userId).subscribe({
      next: (user) => { this.user = user; this.loading = false; },
      error: () => { this.loadError = 'Could not load your profile. Please try again.'; this.loading = false; }
    });
  }

  // ---------- modal ----------
  openEdit(field: EditField): void {
    this.editing = field;
    this.modalError = '';
    this.pageSuccess = '';
    this.saving = false;
    this.show = { old: false, new: false, confirm: false };

    if (field === 'password') {
      this.passwordForm.reset();
    } else {
      const cfg = this.configs[field];
      this.textControl.setValidators([
        Validators.required, Validators.maxLength(cfg.maxLength),
        ...(field === 'email' ? [Validators.email] : [])
      ]);
      this.textControl.setValue((this.user?.[field] ?? '') as string);
      this.textControl.updateValueAndValidity();
    }
    setTimeout(() => document.getElementById('modal-first-input')?.focus());
  }

  @HostListener('document:keydown.escape')
  closeModal(): void {
    if (this.saving) return;
    this.editing = null;
    this.modalError = '';
  }

  save(): void {
    if (!this.canSave || !this.editing) return;
    this.saving = true;
    this.modalError = '';

    if (this.editing === 'password') {
      const { oldPassword, newPassword } = this.passwordForm.value;
      this.profileService.updatePassword(this.userId, oldPassword, newPassword).subscribe({
        next: (ok) => ok
          ? this.onSuccess('Password changed successfully.')
          : this.onFail('Current password is incorrect.'),
        error: () => this.onFail('Failed to change password.')
      });
      return;
    }

    const value = this.textControl.value.trim();
    const request$ =
      this.editing === 'firstName' ? this.profileService.updateFirstName(this.userId, value) :
      this.editing === 'lastName'  ? this.profileService.updateLastName(this.userId, value) :
                                     this.profileService.updateEmail(this.userId, value);

 request$.subscribe({
  next: () => {
    if (this.editing === 'email') {
      this.auth.logout();
    } else {
      this.onSuccess(`${this.currentConfig?.label} updated successfully.`);
    }
  },
  error: (err) => this.onFail(
    typeof err?.error === 'string' && err.error
      ? err.error
      : 'Update failed. Please try again.'
  )
});
  }

  private onSuccess(message: string): void {
    this.saving = false;
    this.editing = null;
    this.pageSuccess = message;
    this.loadUser();
  }

  private onFail(message: string): void {
    this.saving = false;
    this.modalError = message;
  }
}
