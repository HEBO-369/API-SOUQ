import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Bounty, BountyStatus } from '../models/bounty.model';

// ENDPOINT: GET /api/bounties?status=<OPEN|IN_REVIEW|FULFILLED|CLOSED>  (status optional)
const ENDPOINT = '/api/bounties';

@Injectable({
  providedIn: 'root',
})
export class BountyService {
  private readonly http = inject(HttpClient);

  getBounties(status?: BountyStatus): Observable<Bounty[]> {
    let params = new HttpParams();
    if (status) params = params.set('status', status);
    return this.http.get<Bounty[]>(ENDPOINT, { params });
  }
}
