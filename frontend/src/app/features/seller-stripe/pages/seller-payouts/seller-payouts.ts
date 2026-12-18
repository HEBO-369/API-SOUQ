import { Component, signal } from '@angular/core';
import { SellerStripeStatus } from '../../models/seller-stripe.models';

@Component({
  selector: 'app-seller-payouts',
  standalone: true,
  templateUrl: './seller-payouts.html',
  styleUrl: './seller-payouts.css',
})
export class SellerPayoutsPage {
  readonly loading = signal(true);
  readonly status = signal<SellerStripeStatus | null>(null);
  readonly errorMessage = signal<string | null>(null);
  readonly busy = signal(false);

  reload(): void {}

  connect(): void {}

  openDashboard(): void {}
}
