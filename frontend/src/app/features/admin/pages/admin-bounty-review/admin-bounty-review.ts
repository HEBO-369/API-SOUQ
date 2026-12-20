import { DatePipe, DecimalPipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { getErrorMessage } from '../../../../core/utils/http-error';
import { ModalShell } from '../../../bounty/components/modal-shell/modal-shell';
import { BountyStatus } from '../../../bounty/models/bounty.model';
import { AdminBounty } from '../../model/AdminBounty';
import { AdminBountyReviewService } from '../../service/AdminBountyReviewService';

const MAX_REASON_LENGTH = 1000;

@Component({
  selector: 'app-admin-bounty-review',
  standalone: true,
  imports: [DatePipe, DecimalPipe, ModalShell],
  templateUrl: './admin-bounty-review.html',
  styleUrl: './admin-bounty-review.css',
})
export class AdminBountyReview implements OnInit {
  private readonly adminBountyReviewService = inject(AdminBountyReviewService);

  readonly statuses: BountyStatus[] = ['PENDING', 'OPEN', 'REJECTED', 'CLOSED', 'FULFILLED'];
  readonly maxReasonLength = MAX_REASON_LENGTH;

  bounties = signal<AdminBounty[]>([]);
  totalElements = signal(0);
  page = signal(0);
  size = signal(20);
  status = signal<BountyStatus>('PENDING');
  loading = signal(false);
  actionBusyId = signal<number | null>(null);
  error = signal('');
  successMessage = signal('');

  rejectingBounty = signal<AdminBounty | null>(null);
  rejectReason = signal('');
  rejectValidationError = signal('');

  ngOnInit(): void {
    this.loadBounties();
  }

  loadBounties(pageToLoad = this.page()): void {
    this.loading.set(true);
    this.error.set('');

    this.adminBountyReviewService.getBounties(this.status(), pageToLoad, this.size()).subscribe({
      next: (result) => {
        this.bounties.set(result.content);
        this.totalElements.set(result.totalElements);
        this.page.set(result.number);
        this.loading.set(false);
      },
      error: (err: HttpErrorResponse) => {
        this.error.set(getErrorMessage(err, 'Could not load bounties for review.'));
        this.loading.set(false);
      },
    });
  }

  onStatusChange(event: Event): void {
    const select = event.target as HTMLSelectElement;
    this.status.set(select.value as BountyStatus);
    this.page.set(0);
    this.successMessage.set('');
    this.loadBounties(0);
  }

  approve(bounty: AdminBounty): void {
    if (this.actionBusyId() !== null) return;

    this.actionBusyId.set(bounty.id);
    this.error.set('');
    this.successMessage.set('');

    this.adminBountyReviewService.approve(bounty.id).subscribe({
      next: () => {
        this.actionBusyId.set(null);
        this.successMessage.set(`Approved "${bounty.title}".`);
        this.loadBounties(this.page());
      },
      error: (err: HttpErrorResponse) => {
        this.actionBusyId.set(null);
        this.error.set(getErrorMessage(err, 'Could not approve this bounty.'));
      },
    });
  }

  openRejectDialog(bounty: AdminBounty): void {
    this.rejectingBounty.set(bounty);
    this.rejectReason.set('');
    this.rejectValidationError.set('');
    this.error.set('');
  }

  closeRejectDialog(): void {
    if (this.actionBusyId() !== null) return;
    this.rejectingBounty.set(null);
    this.rejectReason.set('');
    this.rejectValidationError.set('');
  }

  onRejectReasonInput(event: Event): void {
    const value = (event.target as HTMLTextAreaElement).value;
    this.rejectReason.set(value);
    if (this.rejectValidationError()) {
      this.rejectValidationError.set('');
    }
  }

  confirmReject(): void {
    const target = this.rejectingBounty();
    if (!target || this.actionBusyId() !== null) return;

    const trimmed = this.rejectReason().trim();
    if (!trimmed) {
      this.rejectValidationError.set('A rejection reason is required.');
      return;
    }
    if (trimmed.length > this.maxReasonLength) {
      this.rejectValidationError.set(
        `The rejection reason must be ${this.maxReasonLength} characters or fewer.`,
      );
      return;
    }

    this.actionBusyId.set(target.id);
    this.error.set('');
    this.successMessage.set('');

    this.adminBountyReviewService.reject(target.id, trimmed).subscribe({
      next: () => {
        this.actionBusyId.set(null);
        this.rejectingBounty.set(null);
        this.rejectReason.set('');
        this.successMessage.set(`Rejected "${target.title}".`);
        this.loadBounties(this.page());
      },
      error: (err: HttpErrorResponse) => {
        this.actionBusyId.set(null);
        this.rejectValidationError.set(
          getErrorMessage(err, 'Could not reject this bounty. Please try again.'),
        );
      },
    });
  }

  previousPage(): void {
    if (this.page() > 0) {
      this.loadBounties(this.page() - 1);
    }
  }

  nextPage(): void {
    if ((this.page() + 1) * this.size() < this.totalElements()) {
      this.loadBounties(this.page() + 1);
    }
  }
}
