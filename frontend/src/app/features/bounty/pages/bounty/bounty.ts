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
import { Router } from '@angular/router';
import { Auth } from '../../../../core/services/auth';
import {
  BOUNTY_STATUS_LABELS,
  Bounty as BountyListing,
  BountyStatus,
  BuyerBounty,
} from '../../models/bounty.model';
import { BountyService } from '../../services/bounty.service';
import { ModalShell } from '../../components/modal-shell/modal-shell';
import { PostBountyForm } from '../../components/post-bounty-form/post-bounty-form';
import { MyBounties } from '../../components/my-bounties/my-bounties';

type BountyFilter = 'ALL' | 'OPEN' | 'IN_REVIEW' | 'FULFILLED';
type BountySort = 'NEWEST' | 'REWARD';

@Component({
  selector: 'app-bounty',
  standalone: true,
  imports: [DecimalPipe, ModalShell, PostBountyForm, MyBounties],
  templateUrl: './bounty.html',
  styleUrl: './bounty.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Bounty {
  private readonly service = inject(BountyService);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);
  readonly auth = inject(Auth);

  readonly buyerModal = signal<'none' | 'form' | 'mine'>('none');
  readonly formMode = signal<'create' | 'edit'>('create');
  readonly editingBounty = signal<BuyerBounty | null>(null);

  readonly activeFilter = signal<BountyFilter>('ALL');
  readonly activeSort = signal<BountySort>('NEWEST');
  readonly isLoading = signal(true);
  readonly errorMessage = signal('');
  readonly bounties = signal<BountyListing[]>([]);

  readonly filters: { value: BountyFilter; label: string }[] = [
    { value: 'ALL', label: 'All' },
    { value: 'OPEN', label: 'Open' },
    { value: 'IN_REVIEW', label: 'In review' },
    { value: 'FULFILLED', label: 'Fulfilled' },
  ];

  readonly statusLabels = BOUNTY_STATUS_LABELS;

  readonly sortedBounties = computed(() => {
    const copy = [...this.bounties()];
    if (this.activeSort() === 'REWARD') {
      return copy.sort((a, b) => b.rewardAmount - a.rewardAmount);
    }
    return copy.sort(
      (a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime(),
    );
  });

  readonly resultCount = computed(() => this.sortedBounties().length);

  constructor() {
    this.loadBounties();
  }

  setFilter(filter: BountyFilter): void {
    if (this.activeFilter() !== filter) {
      this.activeFilter.set(filter);
      this.loadBounties();
    }
  }

  setSort(event: Event): void {
    this.activeSort.set(
      (event.target as HTMLSelectElement).value === 'REWARD' ? 'REWARD' : 'NEWEST',
    );
  }

  reload(): void {
    this.loadBounties();
  }

  openCreateForm(): void {
    this.editingBounty.set(null);
    this.formMode.set('create');
    this.buyerModal.set('form');
  }

  openMyBounties(): void {
    this.buyerModal.set('mine');
  }

  openEditForm(bounty: BuyerBounty): void {
    this.editingBounty.set(bounty);
    this.formMode.set('edit');
    this.buyerModal.set('form');
  }

  closeBuyerModal(): void {
    this.buyerModal.set('none');
  }

  onBountySaved(): void {
    this.buyerModal.set('mine');
  }

  onBountyConflict(): void {
    this.buyerModal.set('mine');
  }

  openApplyForm(bounty: BountyListing, event?: Event): void {
    event?.stopPropagation();
    this.router.navigate(['/bounties', bounty.id], {
      state: { bounty },
      fragment: 'submit-solution',
    });
  }

  openDetails(bounty: BountyListing, _event?: Event): void {
    this.router.navigate(['/bounties', bounty.id], {
      state: { bounty },
    });
  }

  postedDate(createdAt: string): string {
    const elapsed = Math.max(
      0,
      Math.floor((Date.now() - new Date(createdAt).getTime()) / 86400000),
    );
    if (elapsed === 0) return 'posted today';
    if (elapsed === 1) return 'posted 1 day ago';
    return `posted ${elapsed} days ago`;
  }

  emptyMessage(): string {
    if (this.activeFilter() === 'OPEN') return 'No open bounties here yet';
    if (this.activeFilter() === 'IN_REVIEW') return 'No bounties in review here yet';
    if (this.activeFilter() === 'FULFILLED') return 'No fulfilled bounties here yet';
    return 'No bounties here yet';
  }

  private loadBounties(): void {
    this.isLoading.set(true);
    this.errorMessage.set('');
    const filter = this.activeFilter();
    const status: BountyStatus | undefined =
      filter === 'ALL' ? undefined : filter;

    this.service
      .getBounties(status)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (bounties) => {
          this.bounties.set(bounties);
          this.isLoading.set(false);
        },
        error: () => {
          this.bounties.set([]);
          this.isLoading.set(false);
          this.errorMessage.set('Could not load bounties. Please try again.');
        },
      });
  }
}
