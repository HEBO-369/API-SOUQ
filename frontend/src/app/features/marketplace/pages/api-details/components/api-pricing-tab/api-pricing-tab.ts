import { CurrencyPipe, DecimalPipe } from '@angular/common';
import { Component, input, output } from '@angular/core';
import { SubscriptionPlanDto } from '../../../market-place/models/marketplace.models';

@Component({
  selector: 'app-api-pricing-tab',
  standalone: true,
  imports: [CurrencyPipe, DecimalPipe],
  template: `
    <section class="plans" aria-label="Subscription plans">
      @for (plan of plans(); track plan.id) {
        <article class="plan-card">
          <div class="plan-title"><h2>{{ plan.name }}</h2></div>
          <div class="plan-price">
            <strong>{{ plan.price === 0 ? 'Free' : (plan.price | currency: 'USD' : 'symbol' : '1.0-2') }}</strong>
            <span>/ {{ plan.durationDays || 30 }} {{ plan.durationDays === 1 ? 'day' : 'days' }}</span>
          </div>
          <dl>
            <div><dt>Request limit</dt><dd>{{ plan.requestLimit ? (plan.requestLimit | number) : 'Unlimited' }}</dd></div>
            <div><dt>Rate limit</dt><dd>{{ plan.rateLimitPerMinute ? (plan.rateLimitPerMinute | number) + ' req/min' : 'Standard' }}</dd></div>
          </dl>
          <button type="button" class="btn" (click)="subscribe.emit(plan)"
            [attr.aria-label]="'Subscribe to ' + plan.name">Subscribe</button>
        </article>
      } @empty {
        <p class="empty">No active subscription plans are available for this API yet.</p>
      }
    </section>
  `,
  styleUrl: '../../../../../../shared/plan-cards.css',
  styles: [`
    :host { display: block; padding: 28px 0; }
    .empty { grid-column: 1 / -1; background: white; padding: 32px; text-align: center; }
  `]
})
export class ApiPricingTabComponent {
  plans = input.required<SubscriptionPlanDto[]>();
  subscribe = output<SubscriptionPlanDto>();
}
