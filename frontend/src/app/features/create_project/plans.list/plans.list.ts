import { Component, DestroyRef, computed, effect, inject, signal, untracked } from '@angular/core';
import { CurrencyPipe, DecimalPipe } from '@angular/common';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { SubscriptionPlan } from '../../../models/subscription-plan';
import { ProjectStore } from '../ProjectStore';
import { PlanInput, SubscriptionPlanService } from '../SubscriptionPlanService';
import { extractError, extractErrors } from '../ErrorUtil';
import { PlanModal } from '../plan.modal/plan.modal';

@Component({
  selector: 'app-plans-list',
  standalone: true,
  imports: [PlanModal, CurrencyPipe, DecimalPipe],
  templateUrl: './plans.list.html',
  styleUrls: ['../project-page.css', './plans.list.css'],
})
export class PlansList {
  readonly store = inject(ProjectStore);
  private readonly service = inject(SubscriptionPlanService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly projectId = computed(() => this.store.project()?.id);
  readonly locked = computed(() => (this.store.project()?.state ?? this.store.project()?.status) === 'PENDING_REVIEW');
  readonly plans = signal<SubscriptionPlan[]>([]);
  readonly loading = signal(false);
  readonly error = signal('');
  readonly feedback = signal('');
  readonly actionError = signal('');
  readonly busyId = signal<number | null>(null);
  readonly editor = signal<{ plan: SubscriptionPlan | null } | null>(null);
  readonly saving = signal(false);
  readonly formErrors = signal<string[]>([]);
  private readonly refresh = signal(0);

  constructor() {
    effect(onCleanup => {
      const id = this.projectId();
      this.refresh();
      this.plans.set([]);
      this.error.set('');
      this.feedback.set('');
      this.actionError.set('');
      this.busyId.set(null);
      this.editor.set(null);
      this.saving.set(false);
      if (!id) return;
      this.loading.set(true);
      const request = untracked(() => this.service.list(id)).subscribe({
        next: plans => {
          this.plans.set(plans);
          this.loading.set(false);
        },
        error: err => {
          this.error.set(extractError(err, 'Could not load subscription plans.'));
          this.loading.set(false);
        },
      });
      onCleanup(() => request.unsubscribe());
    });
  }

  retry(): void {
    this.refresh.update(n => n + 1);
  }

  open(plan: SubscriptionPlan | null = null): void {
    if (this.locked() || this.busyId() !== null) return;
    this.formErrors.set([]);
    this.feedback.set('');
    this.actionError.set('');
    this.editor.set({ plan });
  }

  save(input: PlanInput): void {
    const editor = this.editor();
    const id = this.projectId();
    if (!id || !editor || this.saving() || this.locked()) return;
    this.saving.set(true);
    this.formErrors.set([]);
    const request = editor.plan ? this.service.update(id, editor.plan.id, input) : this.service.create(id, input);
    request.pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: plan => {
        if (this.editor() !== editor || this.projectId() !== id) return;
        this.plans.update(list => editor.plan ? list.map(p => p.id === plan.id ? plan : p) : [plan, ...list]);
        this.feedback.set(plan.name + (editor.plan ? ' updated.' : ' created.'));
        this.saving.set(false);
        this.editor.set(null);
      },
      error: err => {
        if (this.editor() !== editor) return;
        this.saving.set(false);
        this.formErrors.set(extractErrors(err, 'Could not save the plan.'));
      },
    });
  }

  toggle(plan: SubscriptionPlan): void {
    const id = this.projectId();
    if (!id || this.busyId() !== null || this.locked()) return;
    this.busyId.set(plan.id);
    this.feedback.set('');
    this.actionError.set('');
    this.service.setStatus(id, plan.id, !plan.isActive).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: updated => {
        if (this.projectId() !== id) return;
        this.plans.update(list => list.map(p => p.id === plan.id ? updated : p));
        this.feedback.set(updated.name + (updated.isActive ? ' activated.' : ' deactivated.'));
        this.busyId.set(null);
      },
      error: err => {
        if (this.projectId() !== id) return;
        this.actionError.set(extractError(err, 'Could not update the plan status.'));
        this.busyId.set(null);
      },
    });
  }
}
