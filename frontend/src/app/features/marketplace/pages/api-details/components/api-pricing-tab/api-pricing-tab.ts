import { CurrencyPipe, DecimalPipe } from '@angular/common';
import { Component, input, output } from '@angular/core';
import { SubscriptionPlanDto } from '../../../market-place/models/marketplace.models';

@Component({
  selector: 'app-api-pricing-tab',
  standalone: true,
  imports: [CurrencyPipe, DecimalPipe],
  template: `
    <div class="plans-grid">
      @for (plan of plans(); track plan.id) {
        <article class="plan-card">
          <h4>{{ plan.name }}</h4>
          <div class="price">
            @if (plan.price === 0) {
              <strong>Free</strong>
            } @else {
              <strong>{{ plan.price | currency: 'USD' : 'symbol' : '1.0-2' }}</strong>
              <span>/ {{ plan.durationDays || 30 }} days</span>
            }
          </div>

          <ul class="features">
            <li>Requests: <strong>{{ plan.requestLimit ? (plan.requestLimit | number) : 'Unlimited' }}</strong></li>
            <li>Rate limit: <strong>{{ plan.rateLimitPerMinute ? plan.rateLimitPerMinute + ' req/min' : 'Standard' }}</strong></li>
            <li>Duration: <strong>{{ plan.durationDays || 30 }} days</strong></li>
          </ul>

          <button type="button" class="sub-btn" (click)="subscribe.emit(plan)">Subscribe</button>
        </article>
      } @empty {
        <p class="empty">No active subscription plans are available for this API yet.</p>
      }
    </div>
  `,
  styles: [`
    .plans-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(240px, 1fr)); gap: 16px; }
    .plan-card { background: #fff; border: 1px solid #e2e8f0; border-radius: 10px; padding: 20px; display: flex; flex-direction: column; gap: 12px; }
    .plan-card h4 { margin: 0; font-size: 1.1rem; font-family: var(--sans); font-weight: 700; color: #0f172a; }
    .price strong { font-size: 1.6rem; color: #1d4ed8; }
    .price span { color: #64748b; font-size: 0.85rem; margin-left: 4px; }
    .features { list-style: none; padding: 0; margin: 0; display: flex; flex-direction: column; gap: 6px; font-size: 0.88rem; color: #334155; flex: 1; }
    .sub-btn { padding: 10px 14px; border: none; border-radius: 6px; background: #1d4ed8; color: #fff; font-weight: 600; cursor: pointer; }
    .sub-btn:hover { background: #1e40af; }
    .empty { color: #64748b; background: #fff; padding: 24px; border-radius: 10px; text-align: center; }
  `]
})
export class ApiPricingTabComponent {
  plans = input.required<SubscriptionPlanDto[]>();
  subscribe = output<SubscriptionPlanDto>();
}
