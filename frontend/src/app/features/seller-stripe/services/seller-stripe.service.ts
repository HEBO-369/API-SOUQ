import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { environment } from '../../../../enviroments/enviroment';
import {
  SellerStripeStatus,
  StripeDashboardLinkResponse,
  StripeOnboardingResponse,
} from '../models/seller-stripe.models';

@Injectable({ providedIn: 'root' })
export class SellerStripeService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiBaseUrl}/v1/seller/stripe`;

  getStatus(): Observable<SellerStripeStatus> {
    return this.http.get<SellerStripeStatus>(`${this.baseUrl}/status`);
  }

  startOnboarding(): Observable<StripeOnboardingResponse> {
    return this.http.post<StripeOnboardingResponse>(`${this.baseUrl}/onboard`, {}).pipe(
      tap(({ onboardingUrl }) => {
        if (!onboardingUrl) {
          throw new Error('Stripe onboarding URL was not returned by the server.');
        }
        this.redirectTo(onboardingUrl);
      }),
    );
  }

  openDashboard(): Observable<StripeDashboardLinkResponse> {
    return this.http.post<StripeDashboardLinkResponse>(`${this.baseUrl}/dashboard-link`, {}).pipe(
      tap(({ url }) => {
        if (!url) {
          throw new Error('Stripe dashboard URL was not returned by the server.');
        }
        this.redirectTo(url);
      }),
    );
  }

  protected redirectTo(url: string): void {
    window.location.href = url;
  }
}
