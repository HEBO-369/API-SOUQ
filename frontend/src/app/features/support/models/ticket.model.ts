export type TicketCategory = 'BUG' | 'BILLING' | 'QUESTION' | 'FEATURE_REQUEST';

export type TicketStatus = 'OPEN' | 'IN_PROGRESS' | 'RESOLVED';

export interface Ticket {
  id: number;
  apiId: number;
  apiTitle: string;
  category: TicketCategory;
  subject: string;
  message: string;
  status: TicketStatus;
  adminResponse: string | null;
  createdAt: string;
  resolvedAt: string | null;
}

export interface CreateTicketRequest {
  apiId: number;
  category: TicketCategory;
  subject: string;
  message: string;
}

export interface TicketApiError {
  message: string;
  fieldErrors?: Partial<Record<'apiId' | 'category' | 'subject' | 'message', string>>;
  status?: number;
}

export const TICKET_VALIDATION = {
  subjectMax: 255,
} as const;

export const CATEGORY_LABELS: Record<TicketCategory, string> = {
  BUG: 'Bug',
  BILLING: 'Billing',
  QUESTION: 'Question',
  FEATURE_REQUEST: 'Feature request',
};
