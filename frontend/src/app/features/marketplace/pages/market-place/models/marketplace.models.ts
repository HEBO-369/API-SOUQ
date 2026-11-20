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