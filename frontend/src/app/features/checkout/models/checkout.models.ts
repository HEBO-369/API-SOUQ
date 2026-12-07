export interface CheckoutPlanSummary {
  planId: number;
  apiId: number;
  apiName: string;
  planName: string;
  price: number;
  durationDays: number;
  requestLimit: number | null;
  rateLimitPerMinute: number | null;
  active: boolean;
}

export interface CreateCheckoutSessionRequest {
  planId: number;
}

export interface CreateCheckoutSessionResponse {
  checkoutUrl: string;
}

export interface BackendErrorResponse {
  message?: string;
  fieldErrors?: Record<string, string> | null;
}