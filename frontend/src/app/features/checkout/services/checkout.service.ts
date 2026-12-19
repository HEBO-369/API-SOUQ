import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, delay, of, tap } from 'rxjs';
import { environment } from '../../../../enviroments/enviroment';
import {
  ApiKeyRetrievalResponse,
  CheckoutPlanSummary,
  CreateCheckoutSessionRequest,
  CreateCheckoutSessionResponse,
  SubscriptionStatusResponse,
} from '../models/checkout.models';

@Injectable({ providedIn: 'root' })
export class CheckoutService {
  private readonly http = inject(HttpClient);
  private readonly subscriptionsUrl = `${environment.apiBaseUrl}/v1/subscriptions`;

  private readonly useMockCheckout = false; // true for mock checkout url

  getPlanSummary(planId: number): Observable<CheckoutPlanSummary> {
    return this.http.get<CheckoutPlanSummary>(
      `${this.subscriptionsUrl}/checkout/plans/${planId}`,
    );
  }

  startCheckout(planId: number): Observable<CreateCheckoutSessionResponse> {
    const request$: Observable<CreateCheckoutSessionResponse> = this.useMockCheckout
      ? of({ checkoutUrl: `https://checkout.stripe.com/pay/cs_test_mock_${planId}` }).pipe(
          delay(600),
        )
      : this.http.post<CreateCheckoutSessionResponse>(
          `${this.subscriptionsUrl}/checkout`,
          { planId } satisfies CreateCheckoutSessionRequest,
        );

    return request$.pipe(
      tap(({ checkoutUrl }) => {
        if (!checkoutUrl) {
          throw new Error('Checkout URL was not returned by the server.');
        }
        this.redirectTo(checkoutUrl);
      }),
    );
  }

  getSubscriptionStatus(subscriptionId: number): Observable<SubscriptionStatusResponse> {
    return this.http.get<SubscriptionStatusResponse>(
      `${this.subscriptionsUrl}/${subscriptionId}`,
    );
  }

  getMySubscriptions(): Observable<SubscriptionStatusResponse[]> {
    return this.http.get<SubscriptionStatusResponse[]>(this.subscriptionsUrl);
  }

  retrieveApiKey(subscriptionId: number): Observable<ApiKeyRetrievalResponse> {
    return this.http.post<ApiKeyRetrievalResponse>(
      `${this.subscriptionsUrl}/${subscriptionId}/api-key/retrieve`,
      {},
    );
  }

  protected redirectTo(url: string): void {
    window.location.href = url;
  }
}