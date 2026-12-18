import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { getErrorMessage } from '../../../../core/utils/http-error';
import { SellerStripeService } from '../../services/seller-stripe.service';

@Component({
  selector: 'app-seller-stripe-refresh',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './seller-stripe-refresh.html',
  styleUrl: './seller-stripe-refresh.css',
})
export class SellerStripeRefreshPage {
  private readonly stripeService = inject(SellerStripeService);
  private readonly destroyRef = inject(DestroyRef);

  readonly busy = signal(false);
  readonly errorMessage = signal<string | null>(null);

  constructor() {
    this.request();
  }

  retry(): void {
    this.request();
  }

  private request(): void {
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
            err instanceof HttpErrorResponse
              ? getErrorMessage(err, 'Could not restart Stripe onboarding. Please try again.')
              : 'Could not restart Stripe onboarding. Please try again.',
          );
        },
      });
  }
}
