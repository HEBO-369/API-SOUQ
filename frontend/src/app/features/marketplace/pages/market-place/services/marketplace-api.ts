import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiCardDto, ApiFilter, FilterOptions, PageResponse } from '../models/marketplace.models';
import { environment } from '../../../../../../enviroments/enviroment';

@Injectable({ providedIn: 'root' })
export class MarketplaceApi {
  private readonly http = inject(HttpClient);

  private readonly baseUrl = `${environment.apiBaseUrl}/v1/projects`;

  getFilterOptions(): Observable<FilterOptions> {
    return this.http.get<FilterOptions>(`${this.baseUrl}/filters`);
  }

  search(
    filter: ApiFilter,
    page: number,
    size: number,
    sort: string,
  ): Observable<PageResponse<ApiCardDto>> {
    console.log('MarketplaceApi.search', { filter, page, size, sort });
    let params = new HttpParams().set('page', page).set('size', size).set('sort', sort);

    for (const [key, value] of Object.entries(filter)) {
      if (value === undefined || value === null || value === '') continue;
      if (Array.isArray(value)) {
        for (const item of value) params = params.append(key, item);
      } else {
        params = params.set(key, value);
      }
    }

    return this.http.get<PageResponse<ApiCardDto>>(this.baseUrl, { params });
  }
}