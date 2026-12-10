import { Component, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';

@Component({
  selector: 'app-checkout-cancel',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './checkout-cancel.html',
  styleUrl: './checkout-cancel.css',
})
export class CheckoutCancelPage {
  private readonly route = inject(ActivatedRoute);
  readonly planId = signal<number | null>(null);

  constructor() {
    const raw = this.route.snapshot.queryParamMap.get('plan_id');
    const parsed = raw ? Number(raw) : NaN;
    if (Number.isInteger(parsed) && parsed > 0) {
      this.planId.set(parsed);
    }
  }
}