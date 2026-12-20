import { Component, DestroyRef, computed, effect, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { HttpErrorResponse } from '@angular/common/http';
import { RouterLink } from '@angular/router';
import { ProjectStore } from '../ProjectStore';
import { ProjectService } from '../ProjectService';
import { extractErrors } from '../ErrorUtil';

@Component({
  selector: 'app-project-settings',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './project.settings.html',
  styleUrls: ['../project-page.css', './project.settings.css'],
})
export class ProjectSettings {
  readonly store = inject(ProjectStore);
  private readonly service = inject(ProjectService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly id = computed(() => this.store.project()?.id);
  readonly state = computed(() => this.store.project()?.state ?? this.store.project()?.status);
  readonly confirming = signal(false);
  readonly submitting = signal(false);
  readonly submitted = signal(false);
  readonly errors = signal<string[]>([]);

  constructor() {
    effect(() => {
      this.id();
      this.errors.set([]);
      this.submitted.set(false);
      this.submitting.set(false);
      this.confirming.set(false);
    });
  }

  submit(): void {
    const id = this.id();
    if (!id || this.state() !== 'DRAFT' || !this.confirming() || this.submitting()) return;
    this.submitting.set(true);
    this.errors.set([]);
    this.service.publish(id).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: project => {
        if (id !== this.id()) return;
        this.store.patch({ state: project.state, status: project.status, updatedAt: project.updatedAt });
        this.confirming.set(false);
        this.submitting.set(false);
        this.submitted.set(true);
      },
      error: (err: HttpErrorResponse) => {
        if (id !== this.id()) return;
        this.submitting.set(false);
        this.confirming.set(false);
        this.errors.set(Array.isArray(err.error) && err.error.length
          ? err.error.map(item => item.message ?? String(item))
          : extractErrors(err, 'Could not submit this API. Please try again.'));
        if (err.status === 409) this.store.load(id);
      },
    });
  }
}
