import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import {
  AbstractControl, FormBuilder, FormGroup, ReactiveFormsModule,
  ValidationErrors, Validators
} from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { User } from '../../model/user';
import { ProfileService } from '../../service/ProfileService';


interface Feedback { type: 'success' | 'error'; text: string; }

@Component({
  selector: 'app-edit-profile',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './profile.html',
  styleUrls: ['./profile.css']
})
export class Profile implements OnInit {
  userId: number=3;
  user: User | null = null;
  loading = true;
  loadError = '';

  nameForm!: FormGroup;
  emailForm!: FormGroup;
  passwordForm!: FormGroup;

  savingName = false;
  savingEmail = false;
  savingPassword = false;

  nameFeedback: Feedback | null = null;
  emailFeedback: Feedback | null = null;
  passwordFeedback: Feedback | null = null;

  constructor(
    private fb: FormBuilder,
    private route: ActivatedRoute,
    private profileService: ProfileService
  ) {}

  ngOnInit(): void {
    this.nameForm = this.fb.group({
      firstName: ['', [Validators.required, Validators.maxLength(100)]],
      lastName: ['', [Validators.required, Validators.maxLength(100)]]
    });

    this.emailForm = this.fb.group({
      email: ['', [Validators.required, Validators.email, Validators.maxLength(255)]]
    });

    this.passwordForm = this.fb.group(
      {
        oldPassword: ['', Validators.required],
        newPassword: ['', [Validators.required, Validators.minLength(8)]],
        confirmPassword: ['', Validators.required]
      },
      { validators: this.passwordsMatch }
    );

    // Route example: { path: 'profile/:id', component: EditProfileComponent }
    // Replace with the logged-in user's id from your auth service if you have one.
    // this.userId = Number(this.route.snapshot.paramMap.get('id'));
    //i use hard-coded one now 
    this.loadUser();
  }

  get isLocalUser(): boolean {
    return this.user?.authenticationProvider === 'LOCAL';
  }

  private passwordsMatch(group: AbstractControl): ValidationErrors | null {
    const np = group.get('newPassword')?.value;
    const cp = group.get('confirmPassword')?.value;
    return np === cp ? null : { mismatch: true };
  }

  loadUser(): void {
    this.loading = true;
    this.profileService.getUser(this.userId).subscribe({
      next: (user) => {
        this.user = user;
        this.nameForm.patchValue({ firstName: user.firstName ?? '', lastName: user.lastName ?? '' });
        this.emailForm.patchValue({ email: user.email });
        this.loading = false;
      },
      error: () => {
        this.loadError = 'Could not load your profile. Please try again.';
        this.loading = false;
      }
    });
  }

  saveName(): void {
    if (this.nameForm.invalid) { this.nameForm.markAllAsTouched(); return; }
    const { firstName, lastName } = this.nameForm.value;
    this.savingName = true;
    this.nameFeedback = null;

    // Two endpoints: only call the ones whose value changed
    const calls = [];
    if (firstName !== (this.user?.firstName ?? '')) {
      calls.push(this.profileService.updateFirstName(this.userId, firstName));
    }
    if (lastName !== (this.user?.lastName ?? '')) {
      calls.push(this.profileService.updateLastName(this.userId, lastName));
    }
    if (calls.length === 0) {
      this.savingName = false;
      this.nameFeedback = { type: 'success', text: 'Nothing to update.' };
      return;
    }

    let done = 0;
    let failed = false;
    calls.forEach((call) =>
      call.subscribe({
        next: () => {},
        error: () => { failed = true; this.finishName(++done, calls.length, failed); },
        complete: () => { this.finishName(++done, calls.length, failed); }
      })
    );
  }

  private finishName(done: number, total: number, failed: boolean): void {
    if (done < total) return;
    this.savingName = false;
    if (failed) {
      this.nameFeedback = { type: 'error', text: 'Failed to update name.' };
    } else {
      this.nameFeedback = { type: 'success', text: 'Name updated successfully.' };
      this.loadUser();
    }
  }

  saveEmail(): void {
    if (this.emailForm.invalid) { this.emailForm.markAllAsTouched(); return; }
    this.savingEmail = true;
    this.emailFeedback = null;
    this.profileService.updateEmail(this.userId, this.emailForm.value.email).subscribe({
      next: (msg) => {
        this.savingEmail = false;
        this.emailFeedback = { type: 'success', text: msg || 'Email updated successfully.' };
        this.loadUser();
      },
      error: (err) => {
        this.savingEmail = false;
        this.emailFeedback = { type: 'error', text: err?.error || 'Failed to update email.' };
      }
    });
  }

  savePassword(): void {
    if (this.passwordForm.invalid) { this.passwordForm.markAllAsTouched(); return; }
    const { oldPassword, newPassword } = this.passwordForm.value;
    this.savingPassword = true;
    this.passwordFeedback = null;
    this.profileService.updatePassword(this.userId, oldPassword, newPassword).subscribe({
      next: (ok) => {
        this.savingPassword = false;
        if (ok) {
          this.passwordFeedback = { type: 'success', text: 'Password changed successfully.' };
          this.passwordForm.reset();
        } else {
          this.passwordFeedback = { type: 'error', text: 'Old password is incorrect.' };
        }
      },
      error: () => {
        this.savingPassword = false;
        this.passwordFeedback = { type: 'error', text: 'Failed to change password.' };
      }
    });
  }

  showError(form: FormGroup, field: string): boolean {
    const c = form.get(field);
    return !!c && c.invalid && (c.touched || c.dirty);
  }
}