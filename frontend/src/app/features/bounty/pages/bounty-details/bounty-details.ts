import { DecimalPipe } from '@angular/common';
import {
  ChangeDetectionStrategy,
  Component,
  DestroyRef,
  computed,
  inject,
  signal,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { Auth } from '../../../../core/services/auth';
import { ApplyBounty } from '../../components/apply-bounty/apply-bounty';
import { ModalShell } from '../../components/modal-shell/modal-shell';
import {
  BOUNTY_STATUS_LABELS,
  BOUNTY_SUBMISSION_STATUS_LABELS,
  Bounty,
  BountyApiError,
  BountySubmissionResponse,
  parseRequirementSections,
} from '../../models/bounty.model';
import { BountyService } from '../../services/bounty.service';

@Component({
  selector: 'app-bounty-details',
  standalone: true,
  imports: [DecimalPipe, RouterLink, ApplyBounty, ModalShell],
  templateUrl: './bounty-details.html',
  styleUrl: './bounty-details.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class BountyDetails {
  private readonly route = inject(ActivatedRoute);
  private readonly service = inject(BountyService);
  private readonly destroyRef = inject(DestroyRef);
  readonly auth = inject(Auth);

  readonly statusLabels = BOUNTY_STATUS_LABELS;
  readonly submissionStatusLabels = BOUNTY_SUBMISSION_STATUS_LABELS;

  readonly bounty = signal<Bounty | null>(null);
  readonly loading = signal(true);
  readonly errorMessage = signal('');

  readonly submissions = signal<BountySubmissionResponse[]>([]);
  readonly submissionsLoading = signal(false);
  readonly submissionsError = signal('');

  readonly actionBusy = signal(false);
  readonly actionError = signal('');
  readonly confirmingAccept = signal<BountySubmissionResponse | null>(null);
  readonly confirmingClose = signal(false);

  readonly isOwner = computed(() => {
    const b = this.bounty();
    const user = this.auth.currentUser();
    return !!b && !!user && b.buyerId != null && user.id === b.buyerId;
  });

  readonly isOpenForSubmission = computed(() => this.bounty()?.status === 'OPEN');

  readonly canSubmit = computed(() => {
    const user = this.auth.currentUser();
    return this.isOpenForSubmission() && !!user && user.hasSellerProfile && !this.isOwner();
  });

  readonly netSellerPayout = computed(() => {
    const reward = this.bounty()?.rewardAmount ?? 0;
    return Math.round(reward * 0.9 * 100) / 100;
  });

  readonly requirementSections = computed(() =>
    parseRequirementSections(this.bounty()?.requirements ?? ''),
  );

  constructor() {
    this.route.paramMap
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((params) => {
        const id = Number(params.get('id'));
        if (!Number.isInteger(id) || id <= 0) {
          this.loading.set(false);
          this.errorMessage.set('Invalid bounty ID.');
          return;
        }
        this.loadBounty(id);
      });
  }

  reload(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    if (Number.isInteger(id) && id > 0) {
      this.loadBounty(id);
    }
  }

  onSubmitted(created: BountySubmissionResponse): void {
    this.submissions.update((list) => [created, ...list]);
    this.bounty.update((b) =>
      b ? { ...b, submissionsCount: b.submissionsCount + 1 } : b,
    );
  }

  openAcceptModal(submission: BountySubmissionResponse): void {
    this.actionError.set('');
    this.confirmingAccept.set(submission);
  }

  closeAcceptModal(): void {
    if (this.actionBusy()) return;
    this.confirmingAccept.set(null);
  }

  confirmAccept(): void {
    const b = this.bounty();
    const target = this.confirmingAccept();
    if (!b || !target || this.actionBusy()) return;

    this.actionBusy.set(true);
    this.actionError.set('');
    this.service
      .acceptSubmission(b.id, target.id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (accepted) => {
          this.submissions.update((list) =>
            list.map((item) => {
              if (item.id === accepted.id) return accepted;
              if (item.status === 'PENDING') {
                return { ...item, status: 'CLOSED', updatedAt: accepted.updatedAt };
              }
              return item;
            }),
          );
          this.bounty.update((curr) => (curr ? { ...curr, status: 'FULFILLED' } : curr));
          this.actionBusy.set(false);
          this.confirmingAccept.set(null);
        },
        error: (err: BountyApiError) => {
          this.actionBusy.set(false);
          this.confirmingAccept.set(null);
          this.actionError.set(
            err?.message || 'Could not accept this submission. Please try again.',
          );
        },
      });
  }

  reject(submission: BountySubmissionResponse): void {
    const b = this.bounty();
    if (!b || this.actionBusy()) return;

    this.actionBusy.set(true);
    this.actionError.set('');
    this.service
      .rejectSubmission(b.id, submission.id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (rejected) => {
          this.submissions.update((list) =>
            list.map((item) => (item.id === rejected.id ? rejected : item)),
          );
          this.actionBusy.set(false);
        },
        error: (err: BountyApiError) => {
          this.actionBusy.set(false);
          this.actionError.set(
            err?.message || 'Could not reject this submission. Please try again.',
          );
        },
      });
  }

  openCloseModal(): void {
    this.actionError.set('');
    this.confirmingClose.set(true);
  }

  closeCloseModal(): void {
    if (this.actionBusy()) return;
    this.confirmingClose.set(false);
  }

  confirmClose(): void {
    const b = this.bounty();
    if (!b || this.actionBusy()) return;

    this.actionBusy.set(true);
    this.actionError.set('');
    this.service
      .closeBounty(b.id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: () => {
          const closedAt = new Date().toISOString();
          this.bounty.update((curr) => (curr ? { ...curr, status: 'CLOSED' } : curr));
          this.submissions.update((list) =>
            list.map((item) =>
              item.status === 'PENDING'
                ? { ...item, status: 'CLOSED', updatedAt: closedAt }
                : item,
            ),
          );
          this.actionBusy.set(false);
          this.confirmingClose.set(false);
        },
        error: (err: BountyApiError) => {
          this.actionBusy.set(false);
          this.confirmingClose.set(false);
          this.actionError.set(
            err?.message || 'Could not close this bounty. Please try again.',
          );
        },
      });
  }

  formatDate(value: string): string {
    return new Intl.DateTimeFormat(undefined, {
      dateStyle: 'medium',
      timeStyle: 'short',
    }).format(new Date(value));
  }

  private loadBounty(id: number): void {
    const stateBounty = history.state?.bounty as Bounty | undefined;
    if (stateBounty && stateBounty.id === id) {
      this.bounty.set(stateBounty);
      this.loading.set(false);
    } else {
      this.bounty.set(null);
      this.loading.set(true);
    }

    this.errorMessage.set('');
    this.actionError.set('');
    this.service
      .getBountyById(id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (data) => {
          this.bounty.set(data);
          this.loading.set(false);
        },
        error: (err) => {
          this.loading.set(false);
          if (!this.bounty()) {
            this.errorMessage.set(err?.message || 'Could not load bounty details.');
          }
        },
      });

    if (this.auth.isLoggedIn()) {
      this.loadSubmissions(id);
    } else {
      this.submissions.set([]);
    }
  }

  private loadSubmissions(bountyId: number): void {
    this.submissionsLoading.set(true);
    this.submissionsError.set('');
    this.service
      .getBountySubmissions(bountyId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (list) => {
          this.submissions.set(list ?? []);
          this.submissionsLoading.set(false);
        },
        error: (err) => {
          this.submissionsLoading.set(false);
          this.submissionsError.set(
            err?.message || 'Could not load submissions for this bounty.',
          );
        },
      });
  }
}
