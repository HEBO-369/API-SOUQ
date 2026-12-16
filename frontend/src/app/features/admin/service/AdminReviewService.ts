import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { environment } from '../../../../enviroments/enviroment';
import { AdminProjectDetails } from '../model/AdminProjectDetails';
import { AdminProjectSummary } from '../model/AdminProjectSummary';
import { PageResponse } from '../../marketplace/pages/market-place/models/marketplace.models';

interface SpringPageResponse<T> {
  content: T[];
  page: {
    size: number;
    number: number;
    totalElements: number;
    totalPages: number;
  };
}

@Injectable({ providedIn: 'root' })
export class AdminReviewService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiBaseUrl}/v1/admin/projects`;

  getProjects(status: string, page: number, size: number): Observable<PageResponse<AdminProjectSummary>> {
    const params = new HttpParams()
      .set('status', status)
      .set('page', page)
      .set('size', size)
      .set('sort', 'createdAt,asc');
    return this.http.get<SpringPageResponse<AdminProjectSummary>>(this.baseUrl, { params }).pipe(
      map(({ content, page: pagination }) => ({ content, ...pagination }))
    );
  }

  getProject(id: number): Observable<AdminProjectDetails> {
    return this.http.get<AdminProjectDetails>(`${this.baseUrl}/${id}`);
  }

  approve(id: number): Observable<AdminProjectDetails> {
    return this.http.post<AdminProjectDetails>(`${this.baseUrl}/${id}/approve`, null);
  }

  reject(id: number, reason: string): Observable<AdminProjectDetails> {
    return this.http.post<AdminProjectDetails>(`${this.baseUrl}/${id}/reject`, { reason });
  }
}
