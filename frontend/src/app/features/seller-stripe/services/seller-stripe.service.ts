import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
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
    throw new Error('Not implemented');
  }

  startOnboarding(): Observable<StripeOnboardingResponse> {
    throw new Error('Not implemented');
  }

  openDashboard(): Observable<StripeDashboardLinkResponse> {
    throw new Error('Not implemented');
  }

  protected redirectTo(url: string): void {
    window.location.href = url;
  }
}
