import { Component, signal } from '@angular/core';

@Component({
  selector: 'app-seller-stripe-refresh',
  standalone: true,
  templateUrl: './seller-stripe-refresh.html',
  styleUrl: './seller-stripe-refresh.css',
})
export class SellerStripeRefreshPage {
  readonly busy = signal(false);
  readonly errorMessage = signal<string | null>(null);

  retry(): void {}
}
