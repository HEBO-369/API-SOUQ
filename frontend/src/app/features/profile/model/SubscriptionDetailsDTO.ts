export interface SubscriptionDetailsDTO {
  subscriptionId: number;

  apiProjectId: number;
  apiProjectName: string;

  planId: number;
  planName: string;

  status: 'ACTIVE' | 'EXPIRED' | 'CANCELLED' | 'PENDING';

  purchasedPrice: number | null;

  durationDays: number | null;
  startDate: string | null;
  endDate: string | null;
  remainingDays: number | null;

  requestLimit: number | null;
  requestsUsed: number;
  remainingRequests: number | null;

  rateLimitPerMinute: number | null;
  usagePercentage: number | null;
}