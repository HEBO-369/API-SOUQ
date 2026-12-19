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

export interface SubscriptionStatusResponse {
  id: number;
  apiId: number;
  planId: number;
  apiTitle: string;
  planName: string;
  status: 'PENDING' | 'ACTIVE' | 'CANCELLED' | 'EXPIRED' | string;
  startDate: string | null;
  endDate: string | null;
  requestsUsed?: number | null;
  requestLimit?: number | null;
  hasActiveApiKey?: boolean;
  apiKeyAvailable?: boolean;
}

export interface ApiKeyRetrievalResponse {
  subscriptionId: number;
  apiKey: string;
}