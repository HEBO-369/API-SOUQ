import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  AnalyticsFilterParams,
  FilterOptions,
  PageResponse,
  RequestLogRow,
  RevenueAnalytics,
  TrafficOverview,
  UserAnalytics,
} from '../models/analytics';

@Injectable({ providedIn: 'root' })
export class VendorAnalyticsService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = 'http://localhost:8080/api/v1/vendor/apis';

  getTrafficOverview(apiId: number, filters: AnalyticsFilterParams): Observable<TrafficOverview> {
    return this.http.get<TrafficOverview>(`${this.baseUrl}/${apiId}/analytics/traffic`, {
      params: this.buildFilterParams(filters),
    });
  }

  getRequestLogs(
    apiId: number,
    filters: AnalyticsFilterParams,
    page = 0,
    size = 10
  ): Observable<PageResponse<RequestLogRow>> {
    const params = this.buildFilterParams(filters)
      .set('page', page.toString())
      .set('size', size.toString());

    return this.http.get<PageResponse<RequestLogRow>>(`${this.baseUrl}/${apiId}/analytics/logs`, {
      params,
    });
  }

  getFilterOptions(apiId: number): Observable<FilterOptions> {
    return this.http.get<FilterOptions>(`${this.baseUrl}/${apiId}/analytics/filters`);
  }

  getUserAnalytics(apiId: number): Observable<UserAnalytics> {
    return this.http.get<UserAnalytics>(`${this.baseUrl}/${apiId}/analytics/users`);
  }

  getRevenueAnalytics(apiId: number, range = '30d'): Observable<RevenueAnalytics> {
    const params = new HttpParams().set('range', range);
    return this.http.get<RevenueAnalytics>(`${this.baseUrl}/${apiId}/analytics/revenue`, {
      params,
    });
  }

  private buildFilterParams(filters: AnalyticsFilterParams): HttpParams {
    let params = new HttpParams()
      .set('range', filters.range || '7d')
      .set('timezone', filters.timezone || 'UTC');

    if (filters.endpointId != null) params = params.set('endpointId', filters.endpointId);
    if (filters.buyerId != null) params = params.set('buyerId', filters.buyerId);
    if (filters.method) params = params.set('method', filters.method);
    if (filters.statusCode != null) params = params.set('statusCode', filters.statusCode);
    if (filters.countryCode) params = params.set('countryCode', filters.countryCode);

    return params;
  }
}