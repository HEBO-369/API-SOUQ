import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ApiDetails } from '../model/api-details.model';

@Injectable({ providedIn: 'root' })
export class MarketplaceService {
  private readonly baseUrl = 'http://localhost:8080/api/marketplace/apis';

  constructor(private http: HttpClient) {}

  getApiDetailsById(id: number): Observable<ApiDetails> {
    return this.http.get<ApiDetails>(`${this.baseUrl}/${id}`);
  }

  getApiDetailsBySlug(slug: string): Observable<ApiDetails> {
    return this.http.get<ApiDetails>(`${this.baseUrl}/slug/${encodeURIComponent(slug)}`);
  }
}