import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, throwError } from 'rxjs';
import { catchError } from 'rxjs';
import {
  Bounty,
  BountyStatus,
  BountyFormData,
  BountyApiError,
  BuyerBounty,
  BountySubmissionFormData,
  BountySubmissionResponse,
} from '../models/bounty.model';
import { environment } from '../../../../enviroments/enviroment';

// ENDPOINT: GET /api/bounties?status=<OPEN|FULFILLED|CLOSED>  (status optional)
// const ENDPOINT = '/api/bounties';
const ENDPOINT = `${environment.apiBaseUrl}/bounties`;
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

  // ENDPOINT: GET /api/bounties/{id}
  getBountyById(id: number): Observable<Bounty> {
    return this.http.get<Bounty>(`${ENDPOINT}/${id}`).pipe(
      catchError((error) => throwError(() => this.toApiError(error))),
    );
  }

  // ENDPOINT: POST /api/bounties
  createBounty(data: BountyFormData): Observable<BuyerBounty> {
    return this.http.post<BuyerBounty>(ENDPOINT, data).pipe(
      catchError((error) => throwError(() => this.toApiError(error))),
    );
  }

  // ENDPOINT: GET /api/bounties/mine
  getMyBounties(): Observable<BuyerBounty[]> {
    return this.http.get<BuyerBounty[]>(`${ENDPOINT}/mine`).pipe(
      catchError((error) => throwError(() => this.toApiError(error))),
    );
  }

  // ENDPOINT: PUT /api/bounties/{id}
  updateBounty(id: number, data: BountyFormData): Observable<BuyerBounty> {
    return this.http.put<BuyerBounty>(`${ENDPOINT}/${id}`, data).pipe(
      catchError((error) => throwError(() => this.toApiError(error))),
    );
  }

  // ENDPOINT: DELETE /api/bounties/{id} or close endpoint decided by backend
  deleteBounty(id: number): Observable<void> {
    // TODO: replace with the backend delete endpoint once it is defined
    void id;
    return throwError(() => ({
      status: 501,
      message: 'Deleting bounties is not implemented by the backend yet.',
    }));
  }

  // ENDPOINT: PATCH /api/bounties/{id}/close
  closeBounty(id: number): Observable<BuyerBounty> {
    return this.http.patch<BuyerBounty>(`${ENDPOINT}/${id}/close`, {}).pipe(
      catchError((error) => throwError(() => this.toApiError(error))),
    );
  }

  // ENDPOINT: POST /api/bounties/{bountyId}/submissions/{submissionId}/accept
  acceptSubmission(
    bountyId: number,
    submissionId: number,
  ): Observable<BountySubmissionResponse> {
    return this.http
      .post<BountySubmissionResponse>(
        `${ENDPOINT}/${bountyId}/submissions/${submissionId}/accept`,
        {},
      )
      .pipe(catchError((error) => throwError(() => this.toApiError(error))));
  }

  // ENDPOINT: POST /api/bounties/{bountyId}/submissions/{submissionId}/reject
  rejectSubmission(
    bountyId: number,
    submissionId: number,
  ): Observable<BountySubmissionResponse> {
    return this.http
      .post<BountySubmissionResponse>(
        `${ENDPOINT}/${bountyId}/submissions/${submissionId}/reject`,
        {},
      )
      .pipe(catchError((error) => throwError(() => this.toApiError(error))));
  }

  // ENDPOINT: GET /api/bounties/{bountyId}/submissions
  getBountySubmissions(bountyId: number): Observable<BountySubmissionResponse[]> {
    return this.http.get<BountySubmissionResponse[]>(`${ENDPOINT}/${bountyId}/submissions`).pipe(
      catchError((error) => throwError(() => this.toApiError(error))),
    );
  }

  // ENDPOINT: POST /api/bounties/{bountyId}/submissions
  submitBountySolution(
    bountyId: number,
    data: BountySubmissionFormData,
  ): Observable<BountySubmissionResponse> {
    return this.http.post<BountySubmissionResponse>(`${ENDPOINT}/${bountyId}/submissions`, data).pipe(
      catchError((error) => throwError(() => this.toApiError(error))),
    );
  }

  private toApiError(error: unknown): BountyApiError {
    const httpError = error as {
      status?: number;
      error?: {
        message?: string;
        fieldErrors?: BountyApiError['fieldErrors'];
      };
    };
    return {
      status: httpError.status,
      message: httpError.error?.message || 'Could not complete the request.',
      fieldErrors: httpError.error?.fieldErrors,
    };
  }
}
