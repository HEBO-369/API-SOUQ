import { DatePipe } from '@angular/common';
import { Component, DestroyRef, OnInit, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import {
  AbstractControl,
  FormBuilder,
  ReactiveFormsModule,
  ValidationErrors,
  Validators,
} from '@angular/forms';
import { MarketplaceApi } from '../../../marketplace/pages/market-place/services/marketplace-api';
import {
  CATEGORY_LABELS,
  CreateTicketRequest,
  TICKET_VALIDATION,
  Ticket,
  TicketApiError,
  TicketCategory,
  TicketStatus,
} from '../../models/ticket.model';
import { TicketService } from '../../services/ticket.service';

type TicketField = 'apiId' | 'category' | 'subject' | 'message';

interface ApiOption {
  id: number;
  title: string;
}

const API_PAGE_SIZE = 100;
const API_SORT = 'createdAt,desc';

const REQUIRED_MESSAGES: Record<TicketField, string> = {
  apiId: 'API is required',
  category: 'Category is required',
  subject: 'Subject is required',
  message: 'Message is required',
};

const notBlank = (control: AbstractControl): ValidationErrors | null =>
  String(control.value ?? '').trim() ? null : { required: true };

const subjectNotTooLong = (control: AbstractControl): ValidationErrors | null =>
  String(control.value ?? '').trim().length > TICKET_VALIDATION.subjectMax
    ? { maxlength: true }
    : null;

@Component({
  selector: 'app-support',
  standalone: true,
  imports: [ReactiveFormsModule, DatePipe],
  templateUrl: './support.html',
  styleUrl: './support.css',
})
export class Support implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly ticketService = inject(TicketService);
  private readonly marketplaceApi = inject(MarketplaceApi);
  private readonly destroyRef = inject(DestroyRef);

  readonly subjectMax = TICKET_VALIDATION.subjectMax;
  readonly categories = Object.keys(CATEGORY_LABELS) as TicketCategory[];
  readonly categoryLabels = CATEGORY_LABELS;
  readonly statusLabels: Record<TicketStatus, string> = {
    OPEN: 'Open',
    IN_PROGRESS: 'In progress',
    RESOLVED: 'Resolved',
  };

  readonly apis = signal<ApiOption[]>([]);
  readonly apisLoading = signal(true);
  readonly apisError = signal(false);

  readonly tickets = signal<Ticket[]>([]);
  readonly isLoading = signal(true);
  readonly loadError = signal('');

  readonly isSubmitting = signal(false);
  readonly formError = signal('');
  readonly successMessage = signal('');
  readonly serverErrors = signal<NonNullable<TicketApiError['fieldErrors']>>({});

  readonly form = this.fb.nonNullable.group({
    apiId: ['', Validators.required],
    category: ['', Validators.required],
    subject: ['', [notBlank, subjectNotTooLong]],
    message: ['', notBlank],
  });

  ngOnInit(): void {
    this.loadApis();
    this.loadTickets();
  }

  loadTickets(): void {
    this.isLoading.set(true);
    this.loadError.set('');
    this.ticketService
      .getMyTickets()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (tickets) => {
          this.tickets.set(tickets);
          this.isLoading.set(false);
        },
        error: () => {
          this.loadError.set('Could not load your tickets. Please try again.');
          this.isLoading.set(false);
        },
      });
  }

  errorFor(field: TicketField): string {
    const serverError = this.serverErrors()[field];
    if (serverError) return serverError;

    const control = this.form.controls[field];
    if (!control.touched || control.valid) return '';
    if (control.hasError('maxlength')) {
      return `Subject must not exceed ${TICKET_VALIDATION.subjectMax} characters`;
    }
    return REQUIRED_MESSAGES[field];
  }

  submit(): void {
    this.form.markAllAsTouched();
    this.formError.set('');
    this.successMessage.set('');
    this.serverErrors.set({});
    if (this.form.invalid || this.isSubmitting()) return;

    const raw = this.form.getRawValue();
    const data: CreateTicketRequest = {
      apiId: Number(raw.apiId),
      category: raw.category as TicketCategory,
      subject: raw.subject.trim(),
      message: raw.message.trim(),
    };

    this.isSubmitting.set(true);
    this.ticketService
      .createTicket(data)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (ticket) => {
          this.isSubmitting.set(false);
          this.tickets.update((tickets) => [ticket, ...tickets]);
          this.form.reset();
          this.successMessage.set('Your ticket was submitted.');
        },
        error: (error: TicketApiError) => {
          this.isSubmitting.set(false);
          if (error.status === 400 && error.fieldErrors) {
            this.serverErrors.set(error.fieldErrors);
            this.formError.set('Please correct the highlighted fields.');
          } else if (error.status === 401) {
            this.formError.set('You need to be logged in to submit a ticket.');
          } else {
            this.formError.set(error.message || 'Could not submit your ticket. Please try again.');
          }
        },
      });
  }

  private loadApis(): void {
    this.marketplaceApi
      .search({}, 0, API_PAGE_SIZE, API_SORT)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (page) => {
          this.apis.set(page.content.map((api) => ({ id: api.id, title: api.title })));
          this.apisLoading.set(false);
        },
        error: () => {
          this.apisError.set(true);
          this.apisLoading.set(false);
        },
      });
  }
}
