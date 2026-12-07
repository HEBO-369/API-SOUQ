import { CurrencyPipe, DecimalPipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { BackendErrorResponse, CheckoutPlanSummary } from '../../models/checkout.models';
import { CheckoutService } from '../../services/checkout.service';

@Component({
  selector: 'app-checkout-page',
  standalone: true,
  imports: [CurrencyPipe, DecimalPipe, RouterLink],
  templateUrl: './checkout-page.html',
  styleUrl: './checkout-page.css',
})
export class CheckoutPage {
  private readonly route = inject(ActivatedRoute);
  private readonly checkoutService = inject(CheckoutService);
  private readonly destroyRef = inject(DestroyRef);

  readonly plan = signal<CheckoutPlanSummary | null>(null);
  readonly loadingPlan = signal(true);
  readonly loadError = signal<string | null>(null);
  readonly canRetryLoad = signal(false);

  readonly submitting = signal(false);
  readonly checkoutError = signal<string | null>(null);
  readonly wasCanceled = signal(false);

  readonly canPay = computed(() => {
    const current = this.plan();
    return current !== null && current.active && !this.loadingPlan() && !this.submitting();
  });

  constructor() {
    this.route.queryParamMap
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((params) => {
        this.wasCanceled.set(params.get('canceled') === 'true');
      });

    this.route.paramMap
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((params) => {
        const rawId = params.get('planId');
        const planId = rawId ? Number(rawId) : NaN;

        if (!Number.isInteger(planId) || planId <= 0) {
          this.plan.set(null);
          this.loadingPlan.set(false);
          this.canRetryLoad.set(false);
          this.loadError.set('Invalid subscription plan ID.');
          return;
        }

        this.fetchPlan(planId);
      });
  }

  pay(): void {
    const current = this.plan();
    if (!current || !current.active || this.submitting()) {
      return;
    }

    this.submitting.set(true);
    this.checkoutError.set(null);

    this.checkoutService
      .startCheckout(current.planId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        // On success, the browser navigates to Stripe and keeps the button disabled during redirect
        error: (err: unknown) => {
          this.submitting.set(false);
          this.checkoutError.set(this.extractErrorMessage(err));
        },
      });
  }

  retryLoad(): void {
    const rawId = this.route.snapshot.paramMap.get('planId');
    const planId = rawId ? Number(rawId) : NaN;
    if (Number.isInteger(planId) && planId > 0) {
      this.fetchPlan(planId);
    }
  }

  private fetchPlan(planId: number): void {
    this.loadingPlan.set(true);
    this.loadError.set(null);
    this.canRetryLoad.set(false);
    this.checkoutError.set(null);

    this.checkoutService
      .getPlanSummary(planId) // if the plan is inactive and belongs to an active API , show a message and hide the pay button. 
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (summary) => {
          this.plan.set(summary);
          this.loadingPlan.set(false);
        },
        error: (err: unknown) => {
          this.plan.set(null);
          this.loadingPlan.set(false);
          this.canRetryLoad.set(!(err instanceof HttpErrorResponse && err.status === 404));
          this.loadError.set(this.extractErrorMessage(err));
        },
      });
  }

  private extractErrorMessage(err: unknown): string {
    if (err instanceof HttpErrorResponse) {
      if (err.status === 0) {
        return 'Cannot reach the server. Please check your connection and try again.';
      }
      const body = err.error as BackendErrorResponse | string | null;
      if (typeof body === 'string' && body.trim()) {
        return body;
      }
      if (body && typeof body === 'object' && body.message) {
        return body.message;
      }
      if (err.status === 404) {
        return 'Subscription plan not found.';
      }
      if (err.status === 409) {
        return 'You already have an active subscription for this API.';
      }
    }

    if (err instanceof Error && err.message) {
      return err.message;
    }

    return 'Something went wrong while starting checkout. Please try again.';
  }
}