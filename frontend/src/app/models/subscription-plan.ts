export interface SubscriptionPlan {
  id: number;
  apiId: number;
  name: string;                       
  price: number;
  requestLimit: number | null;      
  rateLimitPerMinute: number | null;
  durationDays: number;
  isActive: boolean;
}
