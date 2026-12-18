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
import {
  BOUNTY_STATUS_LABELS,
  Bounty,
  BountySubmissionResponse,
  BountySubmissionStatus,
  parseRequirementSections,
} from '../../models/bounty.model';
import { BountyService } from '../../services/bounty.service';

@Component({
  selector: 'app-bounty-details',
  standalone: true,
  imports: [DecimalPipe, RouterLink, ApplyBounty],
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
  readonly submissionStatusLabels: Record<BountySubmissionStatus, string> = {
    PENDING: 'Pending',
    ACCEPTED: 'Accepted',
    REJECTED: 'Rejected',
  };

  readonly bounty = signal<Bounty | null>(null);
  readonly loading = signal(true);
  readonly errorMessage = signal('');

  readonly submissions = signal<BountySubmissionResponse[]>([]);
  readonly submissionsLoading = signal(false);
  readonly submissionsError = signal('');

  readonly isOwner = computed(() => {
    const b = this.bounty();
    const user = this.auth.currentUser();
    return !!b && !!user && b.buyerId != null && user.id === b.buyerId;
  });

  readonly isOpenForSubmission = computed(() => {
    const status = this.bounty()?.status;
    return status === 'OPEN' || status === 'IN_REVIEW';
  });

  readonly canSubmit = computed(() => {
    const user = this.auth.currentUser();
    return this.isOpenForSubmission() && !!user && user.hasSellerProfile && !this.isOwner();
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
