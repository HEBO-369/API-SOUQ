import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { environment } from '../../../../enviroments/enviroment';
import { PageResponse } from '../../marketplace/pages/market-place/models/marketplace.models';
import { AdminBounty } from '../model/AdminBounty';

interface SpringPageResponse<T> {
  content: T[];
  page?: {
    size: number;
    number: number;
    totalElements: number;
    totalPages: number;
  };
  size?: number;
  number?: number;
  totalElements?: number;
  totalPages?: number;
}

@Injectable({ providedIn: 'root' })
export class AdminBountyReviewService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiBaseUrl}/v1/admin/bounties`;

  getBounties(status = 'PENDING', page = 0, size = 20): Observable<PageResponse<AdminBounty>> {
    const params = new HttpParams()
      .set('status', status)
      .set('page', page)
      .set('size', size)
      .set('sort', 'createdAt,asc');

    return this.http.get<SpringPageResponse<AdminBounty>>(this.baseUrl, { params }).pipe(
      map((res) => ({
        content: res.content ?? [],
        size: res.page?.size ?? res.size ?? size,
        number: res.page?.number ?? res.number ?? page,
        totalElements: res.page?.totalElements ?? res.totalElements ?? 0,
        totalPages: res.page?.totalPages ?? res.totalPages ?? 0,
      })),
    );
  }

  getBounty(id: number): Observable<AdminBounty> {
    return this.http.get<AdminBounty>(`${this.baseUrl}/${id}`);
  }

  approve(id: number): Observable<AdminBounty> {
    return this.http.post<AdminBounty>(`${this.baseUrl}/${id}/approve`, null);
  }

  reject(id: number, reason: string): Observable<AdminBounty> {
    return this.http.post<AdminBounty>(`${this.baseUrl}/${id}/reject`, { reason });
  }
}
