import { Component, signal } from '@angular/core';

type ReturnUiState = 'confirming' | 'active' | 'pending' | 'error';

@Component({
  selector: 'app-seller-stripe-return',
  standalone: true,
  templateUrl: './seller-stripe-return.html',
  styleUrl: './seller-stripe-return.css',
})
export class SellerStripeReturnPage {
  readonly state = signal<ReturnUiState>('confirming');
  readonly errorMessage = signal<string | null>(null);
  readonly busy = signal(false);

  completeSetup(): void {}
}
