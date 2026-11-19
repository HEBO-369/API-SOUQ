import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, of, throwError } from 'rxjs';
import { delay } from 'rxjs/operators';
import {
  Bounty,
  BountyStatus,
  BountyFormData,
  BountyApiError,
  BuyerBounty,
  BountySubmissionFormData,
  BountySubmissionResponse,
} from '../models/bounty.model';

// ENDPOINT: GET /api/bounties?status=<OPEN|IN_REVIEW|FULFILLED|CLOSED>  (status optional)
const ENDPOINT = '/api/bounties';

// MOCK-START: remove this block and replace the mock-switch calls with real HTTP calls
let mockBuyerBounties: BuyerBounty[] = [
  {
    id: 101,
    title: 'Arabic invoice OCR service',
    requirements:
      'Build an API that extracts line items, totals and tax from scanned Arabic invoices. Support PDF and image uploads.',
    rewardAmount: 3200,
    status: 'PENDING',
    createdAt: '2026-11-17T09:00:00Z',
    updatedAt: '2026-11-17T09:00:00Z',
    submissionsCount: 0,
    editable: true,
  },
  {
    id: 102,
    title: 'Franco-Arab message classifier',
    requirements:
      'Classify mixed Arabic and Latin-character chat messages and return a profanity severity score from 0 to 3.',
    rewardAmount: 2200,
    status: 'REJECTED',
    createdAt: '2026-11-12T09:00:00Z',
    updatedAt: '2026-11-13T09:00:00Z',
    submissionsCount: 0,
    editable: false,
  },
  {
    id: 103,
    title: 'Egyptian bank and market rates',
    requirements:
      'Provide a JSON feed comparing Egyptian bank and parallel-market exchange rates with timestamps and sources.',
    rewardAmount: 900,
    status: 'OPEN',
    createdAt: '2026-11-08T09:00:00Z',
    updatedAt: '2026-11-08T09:00:00Z',
    submissionsCount: 1,
    editable: false,
  },
  {
    id: 104,
    title: 'Product photo cleanup',
    requirements:
      'Remove backgrounds from product photography while preserving fine edges and transparent output formats.',
    rewardAmount: 1800,
    status: 'FULFILLED',
    createdAt: '2026-10-20T09:00:00Z',
    updatedAt: '2026-10-25T09:00:00Z',
    submissionsCount: 2,
    editable: false,
  },
];
// MOCK-END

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

  // ENDPOINT: POST /api/bounties
  createBounty(data: BountyFormData): Observable<BuyerBounty> {
    // MOCK-SWITCH: replace this block with this.http.post<BuyerBounty>(ENDPOINT, data)
    if (data.title.toLowerCase().includes('error')) {
      const error: BountyApiError = {
        status: 400,
        message: 'Please correct the highlighted field.',
        fieldErrors: { title: 'Title contains text reserved for validation testing.' },
      };
      return throwError(() => error).pipe(delay(400));
    }

    const now = new Date().toISOString();
    const created: BuyerBounty = {
      id: Math.max(...mockBuyerBounties.map((bounty) => bounty.id), 100) + 1,
      ...data,
      status: 'PENDING',
      createdAt: now,
      updatedAt: now,
      submissionsCount: 0,
      editable: true,
    };
    mockBuyerBounties = [created, ...mockBuyerBounties];
    return of(created).pipe(delay(400));
  }

  // ENDPOINT: GET /api/bounties/mine
  getMyBounties(): Observable<BuyerBounty[]> {
    // MOCK-SWITCH: replace this block with this.http.get<BuyerBounty[]>(`${ENDPOINT}/mine`)
    return of([...mockBuyerBounties]).pipe(delay(400));
  }

  // ENDPOINT: PUT /api/bounties/{id}
  updateBounty(id: number, data: BountyFormData): Observable<BuyerBounty> {
    // MOCK-SWITCH: replace this block with this.http.put<BuyerBounty>(`${ENDPOINT}/${id}`, data)
    if (id === 102) {
      const error: BountyApiError = {
        status: 409,
        message: 'This bounty has already been reviewed and can no longer be edited.',
      };
      return throwError(() => error).pipe(delay(400));
    }

    const existing = mockBuyerBounties.find((bounty) => bounty.id === id);
    if (!existing || !existing.editable || existing.status !== 'PENDING') {
      const error: BountyApiError = {
        status: 409,
        message: 'This bounty has already been reviewed and can no longer be edited.',
      };
      return throwError(() => error).pipe(delay(400));
    }

    const updated: BuyerBounty = {
      ...existing,
      ...data,
      updatedAt: new Date().toISOString(),
    };
    mockBuyerBounties = mockBuyerBounties.map((bounty) =>
      bounty.id === id ? updated : bounty,
    );
    return of(updated).pipe(delay(400));
  }

  // ENDPOINT: DELETE /api/bounties/{id} or close endpoint decided by backend
  deleteBounty(id: number): Observable<void> {
    // MOCK-SWITCH: replace this block with the real delete/close HTTP call
    const existing = mockBuyerBounties.find((bounty) => bounty.id === id);
    if (!existing || existing.status !== 'PENDING') {
      return throwError(() => ({
        status: 409,
        message: 'Only pending bounties can be deleted.',
      })).pipe(delay(400));
    }
    mockBuyerBounties = mockBuyerBounties.filter((bounty) => bounty.id !== id);
    return of(undefined).pipe(delay(400));
  }

  // ENDPOINT: PUT /api/bounties/{id}/close or backend close endpoint
  closeBounty(id: number): Observable<BuyerBounty> {
    // MOCK-SWITCH: replace this block with the real close HTTP call
    const existing = mockBuyerBounties.find((bounty) => bounty.id === id);
    if (!existing || !['OPEN', 'IN_REVIEW'].includes(existing.status)) {
      return throwError(() => ({
        status: 409,
        message: 'This bounty cannot be closed.',
      })).pipe(delay(400));
    }
    const updated: BuyerBounty = {
      ...existing,
      status: 'CLOSED',
      editable: false,
      updatedAt: new Date().toISOString(),
    };
    mockBuyerBounties = mockBuyerBounties.map((bounty) =>
      bounty.id === id ? updated : bounty,
    );
    return of(updated).pipe(delay(400));
  }

  // ENDPOINT: submit-solution endpoint not built yet
  submitBountySolution(
    bountyId: number,
    data: BountySubmissionFormData,
  ): Observable<BountySubmissionResponse> {
    // MOCK-SWITCH: replace this block with the real submit-solution HTTP call
    const now = new Date().toISOString();
    return of<BountySubmissionResponse>({
      id: bountyId * 100,
      bountyId,
      codePayload: data.codePayload,
      status: 'PENDING',
      submissionDate: now,
      updatedAt: now,
    }).pipe(delay(400));
  }
}
