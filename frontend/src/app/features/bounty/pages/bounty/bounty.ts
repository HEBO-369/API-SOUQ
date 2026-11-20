import { DecimalPipe } from '@angular/common';
import {
  ChangeDetectionStrategy,
  Component,
  DestroyRef,
  HostListener,
  ElementRef,
  computed,
  inject,
  signal,
  viewChild,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Auth } from '../../../../core/services/auth';
import {
  Bounty as BountyListing,
  BountyStatus,
  BuyerBounty,
} from '../../models/bounty.model';
import { BountyService } from '../../services/bounty.service';
import { ModalShell } from '../../components/modal-shell/modal-shell';
import { PostBountyForm } from '../../components/post-bounty-form/post-bounty-form';
import { MyBounties } from '../../components/my-bounties/my-bounties';
import { ApplyBounty } from '../../components/apply-bounty/apply-bounty';

type BountyFilter = 'ALL' | 'OPEN' | 'IN_REVIEW' | 'FULFILLED';
type BountySort = 'NEWEST' | 'REWARD';

@Component({
  selector: 'app-bounty',
  standalone: true,
  imports: [DecimalPipe, ModalShell, PostBountyForm, MyBounties, ApplyBounty],
  templateUrl: './bounty.html',
  styleUrl: './bounty.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Bounty {
  private readonly service = inject(BountyService);
  private readonly destroyRef = inject(DestroyRef);
  readonly auth = inject(Auth);
  private cardToRestore: HTMLElement | null = null;
  private previousBodyOverflow = '';

  readonly buyerModal = signal<'none' | 'form' | 'mine' | 'apply'>('none');
  readonly formMode = signal<'create' | 'edit'>('create');
  readonly editingBounty = signal<BuyerBounty | null>(null);
  readonly applyingBounty = signal<BountyListing | null>(null);

  readonly dialog = viewChild<ElementRef<HTMLElement>>('dialog');
  readonly closeButton = viewChild<ElementRef<HTMLButtonElement>>('closeButton');
  readonly activeFilter = signal<BountyFilter>('ALL');
  readonly activeSort = signal<BountySort>('NEWEST');
  readonly isLoading = signal(true);
  readonly errorMessage = signal('');
  readonly bounties = signal<BountyListing[]>([]);
  readonly selectedBounty = signal<BountyListing | null>(null);

  readonly filters: { value: BountyFilter; label: string }[] = [
    { value: 'ALL', label: 'All' },
    { value: 'OPEN', label: 'Open' },
    { value: 'IN_REVIEW', label: 'In review' },
    { value: 'FULFILLED', label: 'Fulfilled' },
  ];

  readonly statusLabels: Record<BountyStatus, string> = {
    OPEN: 'Open',
    IN_REVIEW: 'In review',
    FULFILLED: 'Fulfilled',
    CLOSED: 'Closed',
  };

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
    if (this.selectedBounty()) {
      this.selectedBounty.set(null);
      document.body.style.overflow = this.previousBodyOverflow;
    }
    this.applyingBounty.set(bounty);
    this.buyerModal.set('apply');
  }

  openDetails(bounty: BountyListing, event: Event): void {
    this.cardToRestore = event.currentTarget as HTMLElement;
    this.selectedBounty.set(bounty);
    this.previousBodyOverflow = document.body.style.overflow;
    document.body.style.overflow = 'hidden';
    queueMicrotask(() => this.closeButton()?.nativeElement.focus());
  }

  closeDetails(): void {
    if (!this.selectedBounty()) return;
    this.selectedBounty.set(null);
    document.body.style.overflow = this.previousBodyOverflow;
    queueMicrotask(() => this.cardToRestore?.focus());
  }

  closeOnBackdrop(event: MouseEvent): void {
    if (event.target === event.currentTarget) this.closeDetails();
  }

  @HostListener('document:keydown', ['$event'])
  handleKeydown(event: KeyboardEvent): void {
    if (!this.selectedBounty()) return;
    if (event.key === 'Escape') {
      event.preventDefault();
      this.closeDetails();
      return;
    }
    if (event.key === 'Tab') this.trapFocus(event);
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

  fullPostedDate(createdAt: string): string {
    return new Intl.DateTimeFormat(undefined, {
      dateStyle: 'medium',
      timeStyle: 'short',
    }).format(new Date(createdAt));
  }

  requirementSections(requirements: string): { title: string; text: string }[] {
    const inputIndex = requirements.search(/\bInput:\s*/);
    const outputIndex = requirements.search(/\bOutput:\s*/);

    if (inputIndex < 0 && outputIndex < 0) {
      return [{ title: '', text: requirements }];
    }

    const sections: { title: string; text: string }[] = [];
    const firstIndex = inputIndex >= 0 ? inputIndex : outputIndex;
    const intro = requirements.slice(0, firstIndex).trim();
    if (intro) sections.push({ title: '', text: intro });

    if (inputIndex >= 0) {
      const end = outputIndex > inputIndex ? outputIndex : requirements.length;
      sections.push({
        title: 'Input',
        text: requirements.slice(inputIndex + 'Input:'.length, end).trim(),
      });
    }

    if (outputIndex >= 0) {
      sections.push({
        title: 'Output',
        text: requirements.slice(outputIndex + 'Output:'.length).trim(),
      });
    }

    return sections;
  }

  emptyMessage(): string {
    if (this.activeFilter() === 'OPEN') return 'No open bounties here yet';
    if (this.activeFilter() === 'IN_REVIEW') return 'No bounties in review here yet';
    if (this.activeFilter() === 'FULFILLED') return 'No fulfilled bounties here yet';
    return 'No bounties here yet';
  }

  private trapFocus(event: KeyboardEvent): void {
    const dialog = this.dialog()?.nativeElement;
    if (!dialog) return;
    const focusable = Array.from(
      dialog.querySelectorAll<HTMLElement>(
        'button:not([disabled]), [href], [tabindex]:not([tabindex="-1"])',
      ),
    );
    if (!focusable.length) return;
    const first = focusable[0];
    const last = focusable[focusable.length - 1];
    if (event.shiftKey && document.activeElement === first) {
      event.preventDefault();
      last.focus();
    } else if (!event.shiftKey && document.activeElement === last) {
      event.preventDefault();
      first.focus();
    }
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
