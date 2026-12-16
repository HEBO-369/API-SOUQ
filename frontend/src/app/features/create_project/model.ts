/** A category / framework / language attached to a project (same shape as the 3 backend DTOs). */
export interface ProjectTag {
  projectId?: number | null;
  id?: number | null;
  name: string;
  type?: string | null;
}

export interface Project {
  id: number;
  title: string;
  description?: string | null;
  shortDescription?: string | null;
  hostingType?: string | null;
  externalBaseUrl?: string | null;
  slug: string;
  gatewaySecret?: string | null;
  totalRevenue?: number | null;
  state?: string | null;   // ApiProjectStatus enum
  status?: string | null;  // legacy String field
  rejectionReason?: string | null;
  reviewedAt?: string | null;
  thumbnailUrl?: string | null;
  createdAt?: string | null;
  updatedAt?: string | null;
  publishedAT?: string | null; // spelled like the backend field
  categories?: ProjectTag[];
  languages?: ProjectTag[];
  frameworks?: ProjectTag[];
}

export type TagKind = 'categories' | 'frameworks' | 'languages';

// Matches InitialProjectRequest on the backend
export interface InitialProjectRequest {
  title: string;
  shortDescription: string;
  externalBaseUrl: string;
  slug: string;
}