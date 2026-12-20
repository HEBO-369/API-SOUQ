export interface AdminProjectDetails {
  id: number;
  title: string;
  description: string | null;
  shortDescription: string | null;
  hostingType: string | null;
  externalBaseUrl: string | null;
  slug: string | null;
  thumbnailUrl: string | null;
  state: string | null;
  status: string | null;
  submittedAt: string | null;
  publishedAt: string | null;
  seller: AdminProjectSeller | null;
  categories: string[];
  plans: AdminProjectPlan[];
  endpoints: AdminProjectEndpoint[];
  media: AdminProjectMedia[];
  review: AdminProjectReview | null;
}

export interface AdminProjectSeller {
  id: number;
  name: string | null;
  email: string | null;
}

export interface AdminProjectPlan {
  id: number;
  name: string;
  price: number;
  requestLimit: number | null;
  rateLimitPerMinute: number | null;
  durationDays: number | null;
  isActive: boolean | null;
}

export interface AdminProjectEndpoint {
  id: number;
  name: string;
  httpMethod: string;
  path: string;
  description: string | null;
  isActive: boolean | null;
}

export interface AdminProjectMedia {
  id: number;
  url: string;
  type: string | null;
}

export interface AdminProjectReview {
  rejectionReason: string | null;
  reviewedBy: number | null;
  reviewedByName: string | null;
  reviewedAt: string | null;
}
