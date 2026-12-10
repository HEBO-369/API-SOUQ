export interface AnalyticsFilterParams {
  range: string;
  timezone: string;
  endpointId?: number | null;
  buyerId?: number | null;
  method?: string | null;
  statusCode?: number | null;
  countryCode?: string | null;
}

export interface TrafficBucket {
  timestamp: string;
  apiCalls: number;
  errors: number;
  avgLatencyMs: number;
}

export interface TrafficOverview {
  totalCalls: number;
  errorRatePct: number;
  avgLatencyMs: number;
  granularity: 'minute' | 'hour' | 'day';
  series: TrafficBucket[];
  uniqueEndpoints: number;
  uniqueConsumers: number;
  uniqueVersions: number;
  uniqueMethods: number;
  uniqueResponses: number;
  uniqueLocations: number;
}

export interface RequestLogRow {
  id: number;
  createdAt: string;
  consumerUsername: string;
  endpointPath: string;
  apiVersion: string;
  httpMethod: string;
  statusCode: number;
  countryCode: string | null;
  latencyMs: number;
  errorType: string | null;
}

export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

export interface FilterOptions {
  endpoints: { id: number; method: string; path: string }[];
  consumers: { id: number; username: string }[];
  methods: string[];
  statusCodes: number[];
  countryCodes: string[];
  currentVersion: string;
}

export interface UserAnalytics {
  activeSubscriptions: number;
  expiredSubscriptions: number;
  planBreakdown: {
    planId: number;
    planName: string;
    price: number;
    subscriberCount: number;
  }[];
  topConsumers: {
    buyerId: number;
    username: string;
    planName: string;
    requestsUsed: number;
    requestLimit: number | null;
  }[];
}

export interface RevenueAnalytics {
  grossRevenue: number;
  platformFees: number;
  netSellerRevenue: number;
  revenueSeries: {
    date: string;
    netAmount: number;
    transactionCount: number;
  }[];
  revenueByPlan: {
    planName: string;
    totalNetRevenue: number;
    transactions: number;
  }[];
}