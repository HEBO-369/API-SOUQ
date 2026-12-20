import { DatePipe } from '@angular/common';
import {
  Component,
  DestroyRef,
  OnInit,
  computed,
  inject,
  signal,
} from '@angular/core';

import {
  FormBuilder,
  ReactiveFormsModule,
  AbstractControl,
  ValidationErrors,
} from '@angular/forms';

import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { STATUS_LABELS, AdminTicket, TicketStatusFilter, AdminTicketApiError } from '../../models/admin.ticket.model';
import { CATEGORY_LABELS, TicketStatus } from '../../models/ticket.model';
import { AdminTicketService } from '../../services/admin-ticket.service';


const notBlank = (
  control: AbstractControl,
): ValidationErrors | null =>
  String(control.value ?? '').trim()
    ? null
    : { required: true };

@Component({
  selector: 'app-admin-support',
  standalone: true,
  imports: [ReactiveFormsModule, DatePipe],
  templateUrl: './admin-support.html',
  styleUrl: './admin-support.css',
})
export class AdminSupport implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly ticketService = inject(AdminTicketService);
  private readonly destroyRef = inject(DestroyRef);

  readonly categoryLabels = CATEGORY_LABELS;
  readonly statusLabels = STATUS_LABELS;

  readonly statuses: TicketStatus[] = [
    'OPEN',
    'IN_PROGRESS',
    'RESOLVED',
  ];

  readonly tickets = signal<AdminTicket[]>([]);
  readonly selectedTicketId = signal<number | null>(null);
  readonly statusFilter = signal<TicketStatusFilter>('ALL');

  readonly isLoading = signal(true);
  readonly isSubmitting = signal(false);
  readonly loadError = signal('');
  readonly formError = signal('');
  readonly successMessage = signal('');

  readonly selectedTicket = computed(() =>
    this.tickets().find(
      (ticket) => ticket.id === this.selectedTicketId(),
    ) ?? null,
  );

  readonly filteredTickets = computed(() => {
    const filter = this.statusFilter();

    if (filter === 'ALL') {
      return this.tickets();
    }

    return this.tickets().filter(
      (ticket) => ticket.status === filter,
    );
  });

  readonly ticketCounts = computed(() => {
    const tickets = this.tickets();

    return {
      total: tickets.length,
      open: tickets.filter(
        (ticket) => ticket.status === 'OPEN',
      ).length,
      inProgress: tickets.filter(
        (ticket) => ticket.status === 'IN_PROGRESS',
      ).length,
      resolved: tickets.filter(
        (ticket) => ticket.status === 'RESOLVED',
      ).length,
    };
  });

  readonly replyForm = this.fb.nonNullable.group({
    adminResponse: ['', notBlank],
  });

  readonly statusForm = this.fb.nonNullable.group({
    status: this.fb.nonNullable.control<TicketStatus>('OPEN'),
  });

  ngOnInit(): void {
    this.loadTickets();
  }

  loadTickets(): void {
    if (this.isSubmitting()) return;

    this.isLoading.set(true);
    this.loadError.set('');

    this.ticketService
      .getAllTickets()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (tickets) => {
          this.tickets.set(tickets);
          this.isLoading.set(false);

          const selected = this.selectedTicket();

          if (selected) {
            this.selectTicket(selected);
          } else {
            this.selectedTicketId.set(null);
          }
        },
        error: (error: AdminTicketApiError) => {
          this.loadError.set(
            error.message || 'Could not load support tickets.',
          );
          this.isLoading.set(false);
        },
      });
  }

  setFilter(filter: TicketStatusFilter): void {
    this.statusFilter.set(filter);
  }

  selectTicket(ticket: AdminTicket): void {
    if (this.isSubmitting()) return;

    this.selectedTicketId.set(ticket.id);

    this.replyForm.reset({
      adminResponse: ticket.adminResponse ?? '',
    });

    this.statusForm.reset({
      status: ticket.status,
    });

    this.clearMessages();
  }

  submitReply(): void {
    const ticket = this.selectedTicket();

    this.replyForm.markAllAsTouched();
    this.clearMessages();

    if (
      !ticket ||
      this.replyForm.invalid ||
      this.isSubmitting()
    ) {
      return;
    }

    const adminResponse =
      this.replyForm.getRawValue().adminResponse.trim();

    this.isSubmitting.set(true);

    this.ticketService
      .replyToTicket(ticket.id, { adminResponse })
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (updatedTicket) => {
          this.updateLocalTicket(updatedTicket);

          this.replyForm.reset({
            adminResponse: updatedTicket.adminResponse ?? '',
          });

          this.statusForm.reset({
            status: updatedTicket.status,
          });

          this.successMessage.set('Reply saved successfully.');
          this.isSubmitting.set(false);
        },
        error: (error: AdminTicketApiError) => {
          this.handleError(error);
        },
      });
  }

  updateStatus(): void {
    const status = this.statusForm.getRawValue().status;
    this.changeStatus(status);
  }

  resolveTicket(): void {
    this.changeStatus('RESOLVED');
  }

  reopenTicket(): void {
    this.changeStatus('OPEN');
  }

  private changeStatus(status: TicketStatus): void {
    const ticket = this.selectedTicket();

    if (
      !ticket ||
      this.isSubmitting() ||
      ticket.status === status
    ) {
      return;
    }

    this.clearMessages();
    this.isSubmitting.set(true);

    this.ticketService
      .updateTicketStatus(ticket.id, { status })
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (updatedTicket) => {
          this.updateLocalTicket(updatedTicket);

          this.statusForm.reset({
            status: updatedTicket.status,
          });

          this.successMessage.set(
            'Ticket status updated successfully.',
          );

          this.isSubmitting.set(false);
        },
        error: (error: AdminTicketApiError) => {
          this.handleError(error);
        },
      });
  }

  private updateLocalTicket(updatedTicket: AdminTicket): void {
    this.tickets.update((tickets) =>
      tickets.map((ticket) =>
        ticket.id === updatedTicket.id
          ? updatedTicket
          : ticket,
      ),
    );
  }

  private clearMessages(): void {
    this.formError.set('');
    this.successMessage.set('');
  }

  private handleError(error: AdminTicketApiError): void {
    this.isSubmitting.set(false);

    this.formError.set(
      error.fieldErrors?.adminResponse ||
      error.fieldErrors?.status ||
      error.message ||
      'Something went wrong. Please try again.',
    );
  }
}