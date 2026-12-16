export const HTTP_METHODS = ['GET', 'POST', 'PUT', 'PATCH', 'DELETE'] as const;

/** Matches EndPointCard on the backend (the short version used in lists and for creating). */
export interface EndPointCard {
  id: number;
  projectId: number;
  httpMethod: string;
  name: string;
  description?: string | null;
  path: string;
  createdAt?: string | null;
  updatedAt?: string | null;
}

/** What the create pop-up sends to POST /api/endpoints/initialize */
export type NewEndPoint = Omit<EndPointCard, 'id' | 'createdAt' | 'updatedAt'>;

/**
 * Matches ApiEndPointDTO (the full endpoint).
 * ioSchema / dummyInputData / dummyOutputData are free JSON on the backend (JsonNode),
 * so they are typed as `any` here.
 */
export interface EndpointDto {
  id: number;
  apiProjectID: number;
  name: string;
  description?: string | null;
  httpMethod: string;
  path: string;
  normalizedPath?: string | null;
  // eslint-disable-next-line @typescript-eslint/no-explicit-any
  ioSchema?: any;
  // eslint-disable-next-line @typescript-eslint/no-explicit-any
  dummyInputData?: any;
  // eslint-disable-next-line @typescript-eslint/no-explicit-any
  dummyOutputData?: any;
  createdAt?: string | null;
  updatedAt?: string | null;
}