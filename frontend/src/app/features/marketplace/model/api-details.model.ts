export interface SellerSummary {
  id: number;
  name: string;
}

export interface EndpointItem {
  id: number;
  httpMethod: string;
  path: string;
  ioSchema: Record<string, unknown> | null;
  dummyInputData: Record<string, unknown> | null;
}

export interface PlanItem {
  id: number;
  name: string;
  price: number;
  requestLimit: number | null;
  rateLimitPerMinute: number | null;
  durationDays: number | null;
}

export interface MediaItem {
  id: number;
  mediaUrl: string;
  mediaType: string | null;
}

export interface ApiDetails {
  id: number;
  title: string;
  description: string | null;
  hostingType: string | null;
  slug: string | null;
  status: string | null;
  thumbnailUrl: string | null;
  createdAt: string;
  updatedAt: string;
  seller: SellerSummary;
  categories: string[];
  languages: string[];
  frameworks: string[];
  endpoints: EndpointItem[];
  plans: PlanItem[];
  media: MediaItem[];
}