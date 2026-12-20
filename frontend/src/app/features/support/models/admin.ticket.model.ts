import { Ticket, TicketStatus } from './ticket.model';

export interface AdminTicket extends Ticket {
  userId: number;
  userEmail: string;
}

export interface TicketReplyRequest {
  adminResponse: string;
}

export interface UpdateTicketStatusRequest {
  status: TicketStatus;
}

export interface AdminTicketApiError {
  status?: number;
  message: string;
  fieldErrors?: Partial<
    Record<'adminResponse' | 'status', string>
  >;
}

export type TicketStatusFilter = 'ALL' | TicketStatus;

export const STATUS_LABELS: Record<TicketStatus, string> = {
  OPEN: 'Open',
  IN_PROGRESS: 'In progress',
  RESOLVED: 'Resolved',
};