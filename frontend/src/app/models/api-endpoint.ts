export type HttpMethod = 'GET' | 'POST' | 'PUT' | 'PATCH' | 'DELETE';

export interface ApiEndpoint {
  id: number;
  apiId: number;
  httpMethod: HttpMethod;
  path: string;                                   
  ioSchema: Record<string, unknown> | null;       
  dummyInputData: Record<string, unknown> | null;  
}
