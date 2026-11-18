import { Category } from './category';
import { SubscriptionPlan } from './subscription-plan';
import { ApiEndpoint } from './api-endpoint';

export type HostingType = 'EXTERNAL' | 'HOSTED';
export type ApiStatus = 'pending_review' | 'approved' | 'rejected' | 'published';

export interface ApiMedia {
  id: number;
  mediaUrl: string;
  mediaType: 'photo' | 'video';
}


export interface ApiSummary {
  id: number;
  slug: string;
  title: string;
  description: string;
  hostingType: HostingType;
  thumbnailUrl: string | null;
  languages: string[];
  categories: Category[];
  startingPrice: number;
}

export interface ApiDetail extends ApiSummary {
  sellerId: number;
  status: ApiStatus;
  frameworks: string[];
  plans: SubscriptionPlan[];
  endpoints: ApiEndpoint[];
  media: ApiMedia[];
}

