import {Component, ElementRef, inject, signal} from '@angular/core';
import {AbstractControl, FormBuilder, ReactiveFormsModule, ValidationErrors, Validators} from '@angular/forms';
import {Router, RouterLink} from '@angular/router';
import {Auth} from '../../../../core/services/auth';
import {AuthService} from '@auth0/auth0-angular';
import {HttpErrorResponse} from '@angular/common/http';
import {getErrorMessage} from '../../../../core/utils/http-error';
import {LanguageService} from '../../../../core/services/language.service';


function passwordMatch(group:AbstractControl):ValidationErrors|null{
  return group.get('password')?.value === group.get('confirmPassword')?.value? null
    :{mismatch:true};
}
@Component({
  selector: 'app-sign-up',
  imports: [ReactiveFormsModule,RouterLink],
  templateUrl: './sign-up.html',
  styleUrl: './sign-up.css',
})
export class SignUp {
  private fb = inject(FormBuilder);
  private auth = inject(Auth);
  private auth0 = inject(AuthService);
  private router = inject(Router);
  lang = inject(LanguageService);
  form = this.fb.nonNullable.group({
    username:['',[Validators.required, Validators.minLength(3),Validators.maxLength(50)]],
    email:['',[Validators.required, Validators.email]],
    firstName:[''],
    lastName:[''],
    registerAsSeller:[false],
    password:['',[Validators.required, Validators.minLength(8)]],
    confirmPassword:['',[Validators.required]],
    },
    {validators:passwordMatch}
    );

  loading = signal(false);
  error = signal<string|null>(null);
  serverErrors = signal<Record<string, string>>({});
  private host = inject(ElementRef<HTMLElement>);
  submitted = signal(false);

  showError(name: 'username' | 'email' | 'password' | 'confirmPassword') {
    const c = this.form.controls[name];
    return c.invalid && (c.touched || this.submitted());
  }

  showMismatch() {
    const c = this.form.controls.confirmPassword;
    return this.form.hasError('mismatch') && (c.touched || this.submitted());
  }

  signUpWithGmail() {
    this.auth0.loginWithRedirect({
      appState: { target: '/marketplace' },
      authorizationParams: {
        connection: 'google-oauth2',
      },
    });
  }

  submit(){
    this.submitted.set(true);
    if(this.form.invalid){
      this.form.markAllAsTouched();
      this.host.nativeElement.querySelector('input.ng-invalid')?.focus();
      return;
    }
    this.loading.set(true);
    this.error.set(null);
    this.serverErrors.set({});

    const v = this.form.getRawValue();

    this.auth.register({
      username:v.username,
      email:v.email,
      password:v.password,
      firstName:v.firstName|| undefined,
      lastName:v.lastName || undefined,
      registerAsSeller:v.registerAsSeller,
    })
      .subscribe({
        next: () => this.router.navigate(['/auth/login'], { queryParams: { registered: 'true' } }),
        error: (err: HttpErrorResponse) => {
          this.loading.set(false);
          if (err.error?.errors) {
            this.serverErrors.set(err.error.errors);
            this.error.set(err.error.message);
          } else {
            this.error.set(getErrorMessage(err));
          }
        },
      });
  }
}