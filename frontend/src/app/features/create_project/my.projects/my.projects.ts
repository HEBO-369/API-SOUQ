import { Component, computed, inject, signal } from '@angular/core';
import { AbstractControl, FormBuilder, ReactiveFormsModule, ValidationErrors, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { DatePipe } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { Project } from '../model';
import { ProjectService } from '../ProjectService';

const RESERVED_SLUGS = ['admin', 'api', 'login', 'register'];
const SLUG_REGEX = /^[a-z0-9]+(?:-[a-z0-9]+)*$/;

/** Mirrors the backend slug generation: non letter/digit -> "-", trim "-" from both ends. */
export function slugify(title: string): string {
  return title
    .toLowerCase()
    .replace(/[^a-z0-9]+/g, '-')
    .replace(/^-+|-+$/g, '')
    .slice(0, 40)
    .replace(/-+$/g, '');
}

function slugValidator(c: AbstractControl): ValidationErrors | null {
  const v = (c.value ?? '') as string;
  if (!v) return null; // "required" handles empty
  if (v.length < 3) return { slugMin: true };
  if (v.length > 40) return { slugMax: true };
  if (RESERVED_SLUGS.includes(v)) return { slugReserved: true };
  if (!SLUG_REGEX.test(v)) return { slugPattern: true };
  return null;
}

/** Syntax rules only (https, no query/userinfo/fragment). IP checks stay on the server. */
function baseUrlValidator(c: AbstractControl): ValidationErrors | null {
  const v = ((c.value ?? '') as string).trim();
  if (!v) return null;
  let url: URL;
  try {
    url = new URL(v);
  } catch {
    return { urlInvalid: true };
  }
  // if (url.protocol !== 'https:') return { urlHttps: true }; ////////////////////////
  // if (url.search || v.includes('?')) return { urlQuery: true };///////////////////////////////
  // if (url.username || url.password) return { urlUserInfo: true };//////////////////////
  // if (url.hash || v.includes('#')) return { urlFragment: true };//////////////?????/////////
  return null;
}

@Component({
  selector: 'app-my-projects',
  standalone: true,
  imports: [ReactiveFormsModule, DatePipe],
  templateUrl: './my.projects.html',
  styleUrl: './my.projects.css',
})
export class MyProjects {
    readonly title = inject(ActivatedRoute).snapshot.data['title'] ?? 'Coming Soon';

  private readonly fb = inject(FormBuilder);
  private readonly service = inject(ProjectService);
  private readonly router = inject(Router);

  readonly projects = signal<Project[]>([]);
  readonly loading = signal(true);
  readonly loadError = signal<string | null>(null);

  readonly modalOpen = signal(false);
  readonly saving = signal(false);
  readonly serverError = signal<string | null>(null);

  readonly count = computed(() => this.projects().length);

  /** Once the user edits the slug by hand we stop auto-generating it from the title. */
  private slugTouched = false;

  readonly form = this.fb.nonNullable.group({
    title: ['', [Validators.required, Validators.maxLength(100) ]],
    shortDescription: ['', [Validators.required, Validators.maxLength(200)]],
    slug: ['', [Validators.required, slugValidator]],
    externalBaseUrl: ['', [Validators.nullValidator,  Validators.maxLength(100) ]],//baseUrlValidator //////////////////////////////
  });

  constructor() {
    this.load();
    this.form.controls.title.valueChanges.subscribe((t) => {
      if (!this.slugTouched) this.form.controls.slug.setValue(slugify(t), { emitEvent: false });
    });
  }

  load(): void {
    this.loading.set(true);
    this.loadError.set(null);
    this.service.getMyProjects().subscribe({
      next: (list) => {
        this.projects.set(list ?? []);
        this.loading.set(false);
      },
      error: (e: HttpErrorResponse) => {
        this.loadError.set(this.extractError(e, 'Could not load your projects.'));
        this.loading.set(false);
      },
    });
  }

  openModal(): void {
    this.form.reset({ title: '', shortDescription: '', slug: '', externalBaseUrl: '' });
    this.slugTouched = false;
    this.serverError.set(null);
    this.modalOpen.set(true);
  }

  closeModal(): void {
    if (this.saving()) return;
    this.modalOpen.set(false);
  }

  onSlugInput(): void {
    this.slugTouched = true;
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.getRawValue();
    this.saving.set(true);
    this.serverError.set(null);
    this.service
      .initializeProject({
        title: v.title.trim(),
        shortDescription: v.shortDescription.trim(),
        slug: v.slug,
        externalBaseUrl: v.externalBaseUrl.trim(),
      })
      .subscribe({
        next: (created) => {
          this.saving.set(false);
          this.modalOpen.set(false);
          this.projects.update((l) => [created, ...l]);
        },
        error: (e: HttpErrorResponse) => {
          this.saving.set(false);
          this.serverError.set(this.extractError(e, 'Could not create the project.'));
        },
      });
  }

  openProject(p: Project): void {
    // TODO: final route comes with the project details page
    this.router.navigate(['/projects', p.id]);
  }

  badge(p: Project): string {
    return (p.state ?? p.status ?? 'draft').toString();
  }

  fieldError(name: 'title' | 'shortDescription' | 'slug' | 'externalBaseUrl'): string | null {
    const c = this.form.controls[name];
    if (!c.touched || !c.errors) return null;
    const e = c.errors;
    if (e['required']) return 'This field is required.';
    if (e['maxlength']) return `Maximum ${e['maxlength'].requiredLength} characters.`;
    if (e['slugMin']) return 'Slug must be at least 3 characters.';
    if (e['slugMax']) return 'Slug must be at most 40 characters.';
    if (e['slugReserved']) return 'This slug is reserved. Pick another one.';
    if (e['slugPattern']) return 'Use lowercase letters and digits, separated by single hyphens.';
    if (e['urlInvalid']) return 'Enter a valid URL.';
    if (e['urlHttps']) return 'The URL must start with https://';
    if (e['urlQuery']) return 'Remove the query parameters from the URL.';
    if (e['urlUserInfo']) return 'Remove the username/password from the URL.';
    if (e['urlFragment']) return 'Remove the #fragment from the URL.';
    return null;
  }

  /** The backend error shape is not final; this reads the common fields and falls back safely. */
  private extractError(e: HttpErrorResponse, fallback: string): string {
    if (e.status === 0) return 'Cannot reach the server. Check your connection.';
    const body = e.error;
    if (typeof body === 'string' && body.trim()) return body;
    if (body?.message) return body.code ? `${body.message} (${body.code})` : body.message;
    if (body?.code) return body.code;
    if (e.status === 401 || e.status === 403) return 'You are not allowed to do this. Sign in again.';
    return fallback;
  }
}