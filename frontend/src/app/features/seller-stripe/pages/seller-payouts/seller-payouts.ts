import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { getErrorMessage } from '../../../../core/utils/http-error';
import { SellerStripeStatus } from '../../models/seller-stripe.models';
import { SellerStripeService } from '../../services/seller-stripe.service';

@Component({
  selector: 'app-seller-payouts',
  standalone: true,
  templateUrl: './seller-payouts.html',
  styleUrl: './seller-payouts.css',
})
export class SellerPayoutsPage {
  private readonly stripeService = inject(SellerStripeService);
  private readonly destroyRef = inject(DestroyRef);

  readonly loading = signal(true);
  readonly status = signal<SellerStripeStatus | null>(null);
  readonly errorMessage = signal<string | null>(null);
  readonly busy = signal(false);

  constructor() {
    this.reload();
  }

  reload(): void {
    this.loading.set(true);
    this.errorMessage.set(null);

    this.stripeService
      .getStatus()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (res) => {
          this.status.set(res);
          this.loading.set(false);
        },
        error: (err: unknown) => {
          this.errorMessage.set(this.toMessage(err, 'Unable to load your payout status.'));
          this.loading.set(false);
        },
      });
  }

  connect(): void {
    if (this.busy()) {
      return;
    }
    this.busy.set(true);
    this.errorMessage.set(null);

    this.stripeService
      .startOnboarding()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        error: (err: unknown) => {
          this.busy.set(false);
          this.errorMessage.set(
            this.toMessage(err, 'Could not start Stripe onboarding. Please try again.'),
          );
        },
      });
  }

  openDashboard(): void {
    if (this.busy()) {
      return;
    }
    this.busy.set(true);
    this.errorMessage.set(null);

    this.stripeService
      .openDashboard()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        error: (err: unknown) => {
          this.busy.set(false);
          this.errorMessage.set(
            this.toMessage(err, 'Could not open the Stripe dashboard. Please try again.'),
          );
        },
      });
  }

  private toMessage(err: unknown, fallback: string): string {
    return err instanceof HttpErrorResponse ? getErrorMessage(err, fallback) : fallback;
  }
}
