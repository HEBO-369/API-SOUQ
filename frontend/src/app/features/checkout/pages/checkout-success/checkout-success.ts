import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { Subject, exhaustMap, take, takeUntil, timer } from 'rxjs';
import { SubscriptionStatusResponse } from '../../models/checkout.models';
import { CheckoutService } from '../../services/checkout.service';

type SuccessUiState = 'confirming' | 'active' | 'failed' | 'timeout';

const POLL_INTERVAL_MS = 2000;
const MAX_POLL_ATTEMPTS = 15; // 30 seconds total

@Component({
  selector: 'app-checkout-success',
  standalone: true,
  imports: [DatePipe, RouterLink],
  templateUrl: './checkout-success.html',
  styleUrl: './checkout-success.css',
})
export class CheckoutSuccessPage {
  private readonly route = inject(ActivatedRoute);
  private readonly checkoutService = inject(CheckoutService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly stopPolling$ = new Subject<void>();

  readonly state = signal<SuccessUiState>('confirming');
  readonly subscription = signal<SubscriptionStatusResponse | null>(null);
  readonly errorMessage = signal<string | null>(null);

  constructor() {
    const rawId = this.route.snapshot.queryParamMap.get('subscription_id');
    const subscriptionId = rawId ? Number(rawId) : NaN;

    if (!Number.isInteger(subscriptionId) || subscriptionId <= 0) {
      this.state.set('failed');
      this.errorMessage.set('Missing or invalid subscription reference.');
      return;
    }

    this.startPolling(subscriptionId);
  }

  private startPolling(subscriptionId: number): void {
    timer(0, POLL_INTERVAL_MS)
      .pipe(
        take(MAX_POLL_ATTEMPTS),
        exhaustMap(() => this.checkoutService.getSubscriptionStatus(subscriptionId)),
        takeUntil(this.stopPolling$),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: (res) => {
          this.subscription.set(res);

          if (res.status === 'ACTIVE') {
            this.state.set('active');
            this.stopPolling();
          } else if (res.status === 'CANCELLED' || res.status === 'EXPIRED') {
            this.state.set('failed');
            this.errorMessage.set(
              'This checkout session was canceled or expired before payment was completed.',
            );
            this.stopPolling();
          }
        },
        error: (err: unknown) => {
          this.state.set('failed');
          this.errorMessage.set(this.extractErrorMessage(err));
          this.stopPolling();
        },
        complete: () => {
          if (this.state() === 'confirming') {
            this.state.set('timeout');
          }
        },
      });
  }

  private stopPolling(): void {
    this.stopPolling$.next();
    this.stopPolling$.complete();
  }

  private extractErrorMessage(err: unknown): string {
    if (err instanceof HttpErrorResponse) {
      if (err.status === 404 || err.status === 403) {
        return 'We could not find this subscription under your account.';
      }
      if (err.status === 0) {
        return 'Cannot reach the server. Please check your connection.';
      }
    }
    return 'Unable to verify your subscription status right now.';
  }
}