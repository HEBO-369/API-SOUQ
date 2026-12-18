export type StripePayoutStatus = 'NOT_CONNECTED' | 'PENDING' | 'ACTIVE';

export interface SellerStripeStatus {
  status: StripePayoutStatus;
  connected: boolean;
  transfersEnabled: boolean;
}

export interface StripeOnboardingResponse {
  onboardingUrl: string;
}

export interface StripeDashboardLinkResponse {
  url: string;
}
