import {Component, ElementRef, inject, signal} from '@angular/core';
import {FormBuilder, ReactiveFormsModule, Validators} from '@angular/forms';
import {ActivatedRoute, Router, RouterLink} from '@angular/router';
import {Auth} from '../../../../core/services/auth';
import {AuthService} from '@auth0/auth0-angular';
import {HttpErrorResponse} from '@angular/common/http';
import {getErrorMessage} from '../../../../core/utils/http-error';
import {LanguageService} from '../../../../core/services/language.service';

@Component({
  selector: 'app-login',
  imports: [
    ReactiveFormsModule,RouterLink
  ],
  templateUrl: './login.html',
  styleUrl: './login.css',
})
export class Login {

  private fb = inject(FormBuilder);
  private auth = inject(Auth);
  private auth0 = inject(AuthService);
  private router = inject(Router);
  lang = inject(LanguageService);
  private host = inject(ElementRef<HTMLElement>)

  registered = inject(ActivatedRoute).snapshot.queryParamMap.has('registered');

  form = this.fb.nonNullable.group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', Validators.required],
  });

  loading = signal(false);
  error = signal<string | null>(null);

  submitted = signal(false);

  showError(name:'email'|'password'){
    const c = this.form.controls[name];
    return c.invalid && (c.touched || this.submitted());
  }

  signInWithGmail() {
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
      this.form.markAsTouched();
      this.host.nativeElement.querySelector('input.ng-invalid')?.focus();
      return;
    }
    this.auth.login(this.form.getRawValue()).subscribe({
      next: () => this.router.navigate(['/marketplace']),
      error: (err: HttpErrorResponse)=> {
        this.loading.set(false);
        this.error.set(getErrorMessage(err));
      }
    });
  }
}