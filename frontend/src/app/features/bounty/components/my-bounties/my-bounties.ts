import { DecimalPipe } from '@angular/common';
import {
  Component,
  DestroyRef,
  EventEmitter,
  OnInit,
  Output,
  inject,
  signal,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { BuyerBounty, BuyerBountyStatus } from '../../models/bounty.model';
import { BountyService } from '../../services/bounty.service';

@Component({
  selector: 'app-my-bounties',
  standalone: true,
  imports: [DecimalPipe],
  templateUrl: './my-bounties.html',
  styleUrl: './my-bounties.css',
})
export class MyBounties implements OnInit {
  @Output() closed = new EventEmitter<void>();
  @Output() edit = new EventEmitter<BuyerBounty>();
  @Output() post = new EventEmitter<void>();
  @Output() changed = new EventEmitter<void>();

  private readonly service = inject(BountyService);
  private readonly destroyRef = inject(DestroyRef);

  readonly isLoading = signal(true);
  readonly errorMessage = signal('');
  readonly bounties = signal<BuyerBounty[]>([]);

  readonly statusLabels: Record<BuyerBountyStatus, string> = {
    OPEN: 'Open',
    IN_REVIEW: 'In review',
    FULFILLED: 'Fulfilled',
    CLOSED: 'Closed',
    PENDING: 'Pending approval',
    REJECTED: 'Rejected',
  };

  ngOnInit(): void {
    this.load();
  }

  reload(): void {
    this.load();
  }

  deleteOrClose(bounty: BuyerBounty): void {
    if (bounty.status === 'PENDING') {
      this.isLoading.set(true);
      this.errorMessage.set('');
      this.service.deleteBounty(bounty.id).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
        next: () => this.load(),
        error: () => {
          this.isLoading.set(false);
          this.errorMessage.set('Could not delete this bounty. Please try again.');
        },
      });
      return;
    }

    if (bounty.status === 'OPEN' || bounty.status === 'IN_REVIEW') {
      this.isLoading.set(true);
      this.errorMessage.set('');
      this.service.closeBounty(bounty.id).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
        next: () => {
          this.load();
          this.changed.emit();
        },
        error: () => {
          this.isLoading.set(false);
          this.errorMessage.set('Could not close this bounty. Please try again.');
        },
      });
    }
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

  updatedDate(createdAt: string, updatedAt: string): string {
    if (createdAt === updatedAt) return '';
    const elapsed = Math.max(
      0,
      Math.floor((Date.now() - new Date(updatedAt).getTime()) / 86400000),
    );
    if (elapsed === 0) return 'updated today';
    if (elapsed === 1) return 'updated 1 day ago';
    return `updated ${elapsed} days ago`;
  }

  statusMessage(status: BuyerBountyStatus): string {
    if (status === 'PENDING') return 'Waiting for admin review';
    if (status === 'REJECTED') return 'Rejected by admin';
    if (status === 'IN_REVIEW') return 'Submission under review';
    if (status === 'FULFILLED') return 'Bounty fulfilled';
    if (status === 'CLOSED') return 'Bounty closed';
    return '';
  }

  private load(): void {
    this.isLoading.set(true);
    this.errorMessage.set('');
    this.service
      .getMyBounties()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (bounties) => {
          this.bounties.set(
            [...bounties].sort(
              (a, b) =>
                new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime(),
            ),
          );
          this.isLoading.set(false);
        },
        error: () => {
          this.errorMessage.set('Could not load your bounties. Please try again.');
          this.isLoading.set(false);
        },
      });
  }
}
