import { Component, computed, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
// import { HTTP_METHODS } from '../EndpointModel';
// import { EndPointCard } from '../EndPointModel';
import { EndpointService } from '../EndpointService ';
import { extractError, extractErrors } from '../ErrorUtil';
import { HTTP_METHODS, EndPointCard } from '../EndpointModel';

@Component({
  selector: 'app-endpoints-list',
  standalone: true,
  imports: [DatePipe, ReactiveFormsModule],
  templateUrl: './endpoints.list.html',
  styleUrl: './endpoints.list.css',
})
export class EndpointsList {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly fb = inject(FormBuilder);
  private readonly service = inject(EndpointService);

  /** The id comes from the parent route: /projects/:id/endpoints */
  readonly projectId = Number(this.route.parent?.snapshot.paramMap.get('id'));
  readonly methods = HTTP_METHODS;

  readonly endpoints = signal<EndPointCard[]>([]);
  readonly loading = signal(true);
  readonly error = signal<string | null>(null);
  readonly count = computed(() => this.endpoints().length);

  readonly modalOpen = signal(false);
  readonly saving = signal(false);
  readonly serverErrors = signal<string[]>([]);

  // No validation here: the backend validates everything and we show its answer.
  readonly form = this.fb.nonNullable.group({
    httpMethod: ['GET'],
    name: [''],
    path: [''],
    description: [''],
  });

  constructor() {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.error.set(null);
    this.service.getAllEndpointsOfProject(this.projectId).subscribe({
      next: (list) => {
        this.endpoints.set(list ?? []);
        this.loading.set(false);
      },
      error: (e: HttpErrorResponse) => {
        this.error.set(extractError(e, 'Could not load the endpoints of this project.'));
        this.loading.set(false);
      },
    });
  }

  openModal(): void {
    this.form.reset({ httpMethod: 'GET', name: '', path: '', description: '' });
    this.serverErrors.set([]);
    this.modalOpen.set(true);
  }

  closeModal(): void {
    if (this.saving()) return;
    this.modalOpen.set(false);
  }

  submit(): void {
    this.saving.set(true);
    this.serverErrors.set([]);
    this.service.initializeEndpoint({ projectId: this.projectId, ...this.form.getRawValue() }).subscribe({
      next: (created) => {
        this.saving.set(false);
        this.modalOpen.set(false);
        this.endpoints.update((l) => [created, ...l]);
      },
      error: (e: HttpErrorResponse) => {
        this.saving.set(false);
        this.serverErrors.set(extractErrors(e, 'Could not create the endpoint.'));
      },
    });
  }

  open(e: EndPointCard): void {
    this.router.navigate(['/projects', this.projectId, 'endpoints', e.id]);
  }

  methodClass(m: string | null | undefined): string {
    return 'm-' + (m ?? '').toLowerCase();
  }
}