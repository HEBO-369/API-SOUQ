export interface SubscriptionPlanDto {
  id: number;
  projectId: number;
  name: string;
  price: number;
  durationDays: number;
  requestLimit: number | null;
  rateLimitPerMinute: number | null;
  isActive: boolean;
  createdAt?: string | null;
}

export interface UpsertPlanRequest {
  name: string;
  price: number;
  durationDays: number;
  requestLimit: number | null;
  rateLimitPerMinute: number | null;
  isActive: boolean;
}