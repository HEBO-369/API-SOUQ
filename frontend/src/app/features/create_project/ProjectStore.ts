import { Injectable, inject, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { ProjectService } from './ProjectService';
import { Subscription } from 'rxjs';
import { Project } from './model';
import { extractError } from './ErrorUtil';

/**
 * Holds the project that is open in the project area.
 * ProjectLayout loads it once; every page inside (Hub Listing, Endpoints, Publish...) reads it.
 */
@Injectable({ providedIn: 'root' })
export class ProjectStore {
  private readonly service = inject(ProjectService);
  private request?: Subscription;
  private selectedId?: number;

  retry(): void {
    if (this.selectedId !== undefined) this.load(this.selectedId);
  }

  readonly project = signal<Project | null>(null);
  readonly loading = signal(false);
  readonly error = signal<string | null>(null);

  load(id: number): void {
    this.selectedId = id;
    this.request?.unsubscribe();
    if (this.project()?.id !== id) this.project.set(null);
    this.loading.set(true);
    this.error.set(null);
    // The backend has no "get project by id" yet, so we pick it from the provider's list.
    this.request = this.service.getMyProjects().subscribe({
      next: (list) => {
        const found = (list ?? []).find((p) => p.id === id) ?? null;
        this.project.set(found);
        this.error.set(found ? null : 'Project not found.');
        this.loading.set(false);
      },
      error: (e: HttpErrorResponse) => {
        this.error.set(extractError(e, 'Could not load this project.'));
        this.loading.set(false);
      },
    });
  }

  set(p: Project): void {
    this.project.set(p);
  }

  patch(partial: Partial<Project>): void {
    this.project.update((p) => (p ? { ...p, ...partial } : p));
  }
}