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

// ---------------------------------------------------------------------------
// Endpoint structure (same shape the seller saves: ioSchema + the two examples)
// ---------------------------------------------------------------------------

export type JsonValue =
  | string
  | number
  | boolean
  | null
  | JsonValue[]
  | { [key: string]: JsonValue };

/** Values a parameter can take (ParamSpec.type is string, integer, number or boolean). */
export type ParamScalar = string | number | boolean;

/** The only keywords the backend allows inside a body schema. */
export interface JsonSchema {
  type: string; // object, array, string, integer, number, boolean
  properties?: Record<string, JsonSchema>;
  required?: string[];
  items?: JsonSchema;
  enum?: JsonValue[];
  description?: string;
  format?: string; // date-time, date, email, uuid
}

/** ParamSpec: path and query parameters. Path params never have required/defaultValue. */
export interface EndpointParameter {
  name: string;
  type: string; // lower case: string, integer, number, boolean
  required?: boolean | null;
  description?: string | null;
  enumValue?: ParamScalar[] | null;
  defaultValue?: ParamScalar | null;
}

/** HeaderSpec: request headers have `required`; response headers do not. */
export interface EndpointHeader {
  name: string;
  description?: string | null;
  required?: boolean | null;
}

export type BodyType = 'NONE' | 'TEXT' | 'JSON';

/** BodySpec: used for the request body and for every response body. */
export interface EndpointBody {
  type: BodyType;
  contentType?: string | null;
  required?: boolean | null; // request body only
  description?: string | null;
  schema?: JsonSchema | null; // JSON only
}

/** ResponseSpec */
export interface EndpointResponse {
  status: number;
  description: string;
  headers?: EndpointHeader[] | null;
  body?: EndpointBody | null;
}

/** IoSchema */
export interface EndpointIoSchema {
  pathParams?: EndpointParameter[] | null;
  queryParams?: EndpointParameter[] | null;
  headers?: EndpointHeader[] | null;
  body?: EndpointBody | null;
  responses?: EndpointResponse[] | null;
}

/** dummyInputData: the example request. */
export interface EndpointInputExample {
  pathParams?: Record<string, JsonValue> | null;
  queryParams?: Record<string, JsonValue> | null;
  headers?: Record<string, string> | null;
  body?: JsonValue;
}

/** One entry of dummyOutputData: the example of one response. */
export interface EndpointOutputExample {
  headers?: Record<string, string> | null;
  body?: JsonValue;
}

/** dummyOutputData: examples keyed by status code, as text ("200", "404"). */
export type EndpointOutputExamples = Record<string, EndpointOutputExample>;

export interface ApiEndpointDto {
  id: number;
  name: string | null;
  description: string | null;
  httpMethod: string;
  path: string;
  normalizedPath?: string | null;
  ioSchema: EndpointIoSchema | null;
  dummyInputData: EndpointInputExample | null;
  dummyOutputData: EndpointOutputExamples | null;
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