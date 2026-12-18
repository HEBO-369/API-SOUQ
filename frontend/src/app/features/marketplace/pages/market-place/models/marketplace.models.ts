export interface ApiCardDto {
  id: number;
  title: string;
  description: string | null;
  slug: string | null;
  hostingType: string | null; 
  thumbnailUrl: string | null;
  startingPrice: number | null;
  categories: string[] | null;
  languages: string[] | null;
}

export interface ApiFilter {
  q?: string;
  categoryIds?: number[];
  languageIds?: number[];
  frameworkIds?: number[];
  hostingType?: string;
  minPrice?: number;
  maxPrice?: number;
  createdFrom?: string;
  createdTo?: string;
}

export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

export interface FilterOption {
  id: number;
  name: string;
}

export interface FilterOptions {
  categories: FilterOption[];
  languages: FilterOption[];
  frameworks: FilterOption[];
}


export interface SellerSummaryDto {
  id: number;
  firstName: string | null;
  lastName: string | null;
}

export interface ApiAnalyticsDto {
  totalRequests: number | null;
  successRate: number | null;
  averageLatencyMs: number | null;
  lastUpdatedAt: string | null;
}

export interface ApiEndpointDto {
  id: number;
  name: string | null;
  description: string | null;
  httpMethod: string;
  path: string;
  ioSchema: Record<string, unknown> | null;
  dummyInputData: Record<string, unknown> | null;
  dummyOutputData: Record<string, unknown> | null;
}

export interface ApiMediaDto {
  id: number;
  mediaUrl: string;
  mediaType: string | null;
}

export interface SubscriptionPlanDto {
  id: number;
  name: string;
  price: number;
  requestLimit: number | null;
  rateLimitPerMinute: number | null;
  durationDays: number | null;
}

export interface ApiDetailsDto {
  id: number;
  title: string;
  slug: string | null;
  description: string | null;
  hostingType: string | null;
  status: string | null;
  thumbnailUrl: string | null;
  startingPrice: number | null;
  createdAt: string | null;
  updatedAt: string | null;
  seller: SellerSummaryDto | null;
  categories: string[];
  languages: string[];
  frameworks: string[];
  analytics: ApiAnalyticsDto | null;
  endpoints: ApiEndpointDto[];
  media: ApiMediaDto[];
  plans: SubscriptionPlanDto[];
}
