import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, catchError, throwError } from 'rxjs';
import { CreateTicketRequest, Ticket, TicketApiError } from '../models/ticket.model';

const ENDPOINT = '/api/tickets';

@Injectable({
  providedIn: 'root',
})
export class TicketService {
  private readonly http = inject(HttpClient);

  createTicket(data: CreateTicketRequest): Observable<Ticket> {
    return this.http.post<Ticket>(ENDPOINT, data).pipe(
      catchError((error) => throwError(() => this.toApiError(error))),
    );
  }

  getMyTickets(): Observable<Ticket[]> {
    return this.http.get<Ticket[]>(`${ENDPOINT}/my`).pipe(
      catchError((error) => throwError(() => this.toApiError(error))),
    );
  }

  private toApiError(error: unknown): TicketApiError {
    const httpError = error as {
      status?: number;
      error?: {
        message?: string;
        fieldErrors?: TicketApiError['fieldErrors'];
      };
    };
    return {
      status: httpError.status,
      message: httpError.error?.message || 'Could not complete the request.',
      fieldErrors: httpError.error?.fieldErrors,
    };
  }
}
