export interface AdminProjectSummary {
  id: number;
  title: string;
  slug: string | null;
  sellerName: string | null;
  categories: string[] | null;
  hostingType: string | null;
  state: string | null;
  status: string | null;
  thumbnailUrl: string | null;
  submittedAt: string | null;
}
