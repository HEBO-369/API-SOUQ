import { CurrencyPipe, DecimalPipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { extractError, extractErrors } from '../ErrorUtil';
import { ProjectStore } from '../ProjectStore';
import { SubscriptionPlanDto, UpsertPlanRequest } from '../plan.model';
import { Plan } from '../plan';

@Component({
  selector: 'app-plans-management',
  standalone: true,
  imports: [CurrencyPipe, DecimalPipe, ReactiveFormsModule],
  templateUrl: './plans-management.html',
  styleUrl: './plans-management.css',
})
export class PlansManagement {
  private readonly route = inject(ActivatedRoute);
  private readonly fb = inject(FormBuilder);
  private readonly planService = inject(Plan);
  readonly store = inject(ProjectStore);

  /** Reads :id from parent route /projects/:id/plans */
  readonly projectId = Number(this.route.parent?.snapshot.paramMap.get('id'));

  readonly plans = signal<SubscriptionPlanDto[]>([]);
  readonly loading = signal(true);
  readonly error = signal<string | null>(null);
  readonly successMsg = signal<string | null>(null);

  readonly activeCount = computed(() => this.plans().filter((p) => p.isActive).length);

  readonly modalOpen = signal(false);
  readonly editingPlan = signal<SubscriptionPlanDto | null>(null);
  readonly saving = signal(false);
  readonly serverErrors = signal<string[]>([]);
  readonly busyPlanId = signal<number | null>(null);

  readonly form = this.fb.nonNullable.group({
    name: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(150)]],
    price: [0, [Validators.required, Validators.min(0)]],
    durationDays: [30, [Validators.required, Validators.min(1), Validators.max(3650)]],
    requestLimit: [null as number | null, [Validators.min(1)]],
    rateLimitPerMinute: [null as number | null, [Validators.min(1)]],
    isActive: [true],
  });

  constructor() {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.error.set(null);
    this.planService.getPlansByProject(this.projectId).subscribe({
      next: (list) => {
        this.plans.set(list ?? []);
        this.loading.set(false);
      },
      error: (e: HttpErrorResponse) => {
        this.error.set(extractError(e, 'Could not load subscription plans.'));
        this.loading.set(false);
      },
    });
  }

  openCreateModal(): void {
    this.editingPlan.set(null);
    this.form.reset({
      name: '',
      price: 0,
      durationDays: 30,
      requestLimit: null,
      rateLimitPerMinute: null,
      isActive: true,
    });
    this.serverErrors.set([]);
    this.modalOpen.set(true);
  }

  openEditModal(plan: SubscriptionPlanDto): void {
    this.editingPlan.set(plan);
    this.form.reset({
      name: plan.name,
      price: plan.price,
      durationDays: plan.durationDays,
      requestLimit: plan.requestLimit,
      rateLimitPerMinute: plan.rateLimitPerMinute,
      isActive: plan.isActive,
    });
    this.serverErrors.set([]);
    this.modalOpen.set(true);
  }

  closeModal(): void {
    if (this.saving()) return;
    this.modalOpen.set(false);
    this.editingPlan.set(null);
    this.serverErrors.set([]);
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const raw = this.form.getRawValue();
    const payload: UpsertPlanRequest = {
      name: raw.name.trim(),
      price: Number(raw.price),
      durationDays: Number(raw.durationDays),
      requestLimit:
        raw.requestLimit !== null && raw.requestLimit !== ('' as unknown)
          ? Number(raw.requestLimit)
          : null,
      rateLimitPerMinute:
        raw.rateLimitPerMinute !== null && raw.rateLimitPerMinute !== ('' as unknown)
          ? Number(raw.rateLimitPerMinute)
          : null,
      isActive: raw.isActive,
    };

    const editing = this.editingPlan();
    this.saving.set(true);
    this.serverErrors.set([]);

    const req$ = editing
      ? this.planService.updatePlan(this.projectId, editing.id, payload)
      : this.planService.createPlan(this.projectId, payload);

    req$.subscribe({
      next: (saved) => {
        this.saving.set(false);
        this.modalOpen.set(false);
        this.editingPlan.set(null);
        if (editing) {
          this.plans.update((list) => list.map((p) => (p.id === saved.id ? saved : p)));
          this.flashSuccess(`Updated plan "${saved.name}".`);
        } else {
          this.plans.update((list) => [saved, ...list]);
          this.flashSuccess(`Created plan "${saved.name}".`);
        }
      },
      error: (e: HttpErrorResponse) => {
        this.saving.set(false);
        this.serverErrors.set(extractErrors(e, 'Could not save the plan.'));
      },
    });
  }

  toggleStatus(plan: SubscriptionPlanDto): void {
    const nextActive = !plan.isActive;
    this.busyPlanId.set(plan.id);
    this.error.set(null);

    this.planService.togglePlanStatus(this.projectId, plan.id, nextActive).subscribe({
      next: (updated) => {
        this.busyPlanId.set(null);
        this.plans.update((list) => list.map((p) => (p.id === updated.id ? updated : p)));
        this.flashSuccess(
          `Plan "${updated.name}" is now ${updated.isActive ? 'active' : 'inactive'}.`,
        );
      },
      error: (e: HttpErrorResponse) => {
        this.busyPlanId.set(null);
        this.error.set(extractError(e, 'Could not update plan status.'));
      },
    });
  }

  private flashSuccess(message: string): void {
    this.successMsg.set(message);
    setTimeout(() => this.successMsg.set(null), 3000);
  }
}