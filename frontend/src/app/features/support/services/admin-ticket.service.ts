import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, catchError, throwError } from 'rxjs';
import { AdminTicket, AdminTicketApiError, TicketReplyRequest, UpdateTicketStatusRequest } from '../models/admin.ticket.model';
import { TicketStatus } from '../models/ticket.model';


const ENDPOINT = '/api/admin/tickets';

@Injectable({
  providedIn: 'root',
})
export class AdminTicketService {
  private readonly http = inject(HttpClient);

  getAllTickets(status?: TicketStatus): Observable<AdminTicket[]> {
    let params = new HttpParams();

    if (status) {
      params = params.set('status', status);
    }

    return this.http.get<AdminTicket[]>(ENDPOINT, { params }).pipe(
      catchError((error) => throwError(() => this.toApiError(error))),
    );
  }

  getTicket(ticketId: number): Observable<AdminTicket> {
    return this.http.get<AdminTicket>(
      `${ENDPOINT}/${ticketId}`,
    ).pipe(
      catchError((error) => throwError(() => this.toApiError(error))),
    );
  }

  replyToTicket(
    ticketId: number,
    data: TicketReplyRequest,
  ): Observable<AdminTicket> {
    return this.http.patch<AdminTicket>(
      `${ENDPOINT}/${ticketId}/reply`,
      data,
    ).pipe(
      catchError((error) => throwError(() => this.toApiError(error))),
    );
  }

  updateTicketStatus(
    ticketId: number,
    data: UpdateTicketStatusRequest,
  ): Observable<AdminTicket> {
    return this.http.patch<AdminTicket>(
      `${ENDPOINT}/${ticketId}/status`,
      data,
    ).pipe(
      catchError((error) => throwError(() => this.toApiError(error))),
    );
  }

  private toApiError(error: unknown): AdminTicketApiError {
    const httpError = error as {
      status?: number;
      error?: {
        message?: string;
        fieldErrors?: AdminTicketApiError['fieldErrors'];
      };
    };

    return {
      status: httpError.status,
      message:
        httpError.error?.message ||
        'Could not complete the request.',
      fieldErrors: httpError.error?.fieldErrors,
    };
  }
}