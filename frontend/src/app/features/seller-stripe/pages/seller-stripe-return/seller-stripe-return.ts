import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { Subject, switchMap, take, takeUntil, timer } from 'rxjs';
import { getErrorMessage } from '../../../../core/utils/http-error';
import { SellerStripeService } from '../../services/seller-stripe.service';

type ReturnUiState = 'confirming' | 'active' | 'pending' | 'error';

const POLL_INTERVAL_MS = 2000;
const MAX_POLL_ATTEMPTS = 15; 

@Component({
  selector: 'app-seller-stripe-return',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './seller-stripe-return.html',
  styleUrl: './seller-stripe-return.css',
})
export class SellerStripeReturnPage {
  private readonly stripeService = inject(SellerStripeService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly stopPolling$ = new Subject<void>();

  readonly state = signal<ReturnUiState>('confirming');
  readonly errorMessage = signal<string | null>(null);
  readonly busy = signal(false);

  constructor() {
    this.startPolling();
  }

  completeSetup(): void {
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
            this.toMessage(err, 'Could not restart Stripe onboarding. Please try again.'),
          );
        },
      });
  }

  private startPolling(): void {
    timer(0, POLL_INTERVAL_MS)
      .pipe(
        take(MAX_POLL_ATTEMPTS),
        switchMap(() => this.stripeService.getStatus()),
        takeUntil(this.stopPolling$),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: (res) => {
          if (res.status === 'ACTIVE') {
            this.state.set('active');
            this.stopPolling();
          }
        },
        error: (err: unknown) => {
          this.state.set('error');
          this.errorMessage.set(
            this.toMessage(err, 'Unable to verify your Stripe status right now.'),
          );
          this.stopPolling();
        },
        complete: () => {
          if (this.state() === 'confirming') {
            this.state.set('pending');
          }
        },
      });
  }

  private stopPolling(): void {
    this.stopPolling$.next();
    this.stopPolling$.complete();
  }

  private toMessage(err: unknown, fallback: string): string {
    return err instanceof HttpErrorResponse ? getErrorMessage(err, fallback) : fallback;
  }
}
