import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, HostListener, OnInit, computed, inject, input, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Router } from '@angular/router';
import { EMPTY, Subject, catchError, debounceTime, distinctUntilChanged, switchMap } from 'rxjs';
import { ApiCard } from '../../../../shared/components/api-card/api-card';
import {
  ApiCardDto,
  ApiFilter,
  PageResponse,
} from '../../../marketplace/pages/market-place/models/marketplace.models';
import { SubscriptionStatusResponse } from '../../../checkout/models/checkout.models';
import { CheckoutService } from '../../../checkout/services/checkout.service';
import { ProfileService } from '../../service/ProfileService';

@Component({
  selector: 'app-user-projects-list',
  imports: [ApiCard],
  templateUrl: './user-projects-list.html',
  styleUrl: './user-projects-list.css',
})
export class UserProjectsList implements OnInit {
  private readonly profileService = inject(ProfileService);
  private readonly checkoutService = inject(CheckoutService);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);

  mode = input.required<'published' | 'subscribed'>();

  searchQuery = signal('');
  currentPage = signal(0);
  pageData = signal<PageResponse<ApiCardDto> | null>(null);
  loading = signal(false);
  error = signal<string | null>(null);

  activeSubscriptionsByApiId = signal<Record<number, SubscriptionStatusResponse>>({});

  confirmingSubscription = signal<SubscriptionStatusResponse | null>(null);
  retrievingKey = signal(false);
  retrieveError = signal<string | null>(null);

  revealedSubscription = signal<SubscriptionStatusResponse | null>(null);
  revealedApiKey = signal<string | null>(null);
  showApiKey = signal(false);
  copied = signal(false);

  apis = computed(() => this.pageData()?.content ?? []);

  private readonly search$ = new Subject<string>();
  private readonly loadTrigger$ = new Subject<void>();

  ngOnInit(): void {
    this.search$
      .pipe(
        debounceTime(300),
        distinctUntilChanged(),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe((query) => {
        this.searchQuery.set(query);
        this.currentPage.set(0);
        this.loadTrigger$.next();
      });

    this.loadTrigger$
      .pipe(
        switchMap(() => {
          this.loading.set(true);
          this.error.set(null);

          const trimmed = this.searchQuery().trim();
          const filter: ApiFilter = trimmed ? { q: trimmed } : {};

          const request$ =
            this.mode() === 'published'
              ? this.profileService.getMyProjects(filter, this.currentPage())
              : this.profileService.getSubscribedProjects(filter, this.currentPage());

          return request$.pipe(
            catchError(() => {
              this.error.set('Failed to load APIs. Please try again.');
              this.loading.set(false);
              return EMPTY;
            }),
          );
        }),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe((page) => {
        this.pageData.set(page);
        this.loading.set(false);
      });

    this.loadTrigger$.next();

    if (this.mode() === 'subscribed') {
      this.loadActiveSubscriptions();
    }
  }

  subscriptionFor(apiId: number): SubscriptionStatusResponse | null {
    return this.activeSubscriptionsByApiId()[apiId] ?? null;
  }

  openConfirmReveal(sub: SubscriptionStatusResponse): void {
    if (!sub.apiKeyAvailable) {
      return;
    }
    this.retrieveError.set(null);
    this.confirmingSubscription.set(sub);
  }

  closeConfirmModal(): void {
    if (this.retrievingKey()) {
      return;
    }
    this.confirmingSubscription.set(null);
    this.retrieveError.set(null);
  }

  confirmReveal(): void {
    const sub = this.confirmingSubscription();
    if (!sub || this.retrievingKey()) {
      return;
    }

    this.retrievingKey.set(true);
    this.retrieveError.set(null);

    this.checkoutService
      .retrieveApiKey(sub.id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (res) => {
          this.retrievingKey.set(false);
          this.confirmingSubscription.set(null);
          this.markSubscriptionKeyUnavailable(sub.apiId);
          this.revealedSubscription.set(sub);
          this.revealedApiKey.set(res.apiKey);
          this.showApiKey.set(false);
          this.copied.set(false);
        },
        error: (err: unknown) => {
          this.retrievingKey.set(false);
          if (err instanceof HttpErrorResponse && err.status === 409) {
            this.markSubscriptionKeyUnavailable(sub.apiId);
          }
          this.retrieveError.set(this.extractRetrieveError(err));
        },
      });
  }

  toggleShowApiKey(): void {
    this.showApiKey.update((visible) => !visible);
  }

  copyApiKey(): void {
    const key = this.revealedApiKey();
    if (!key) {
      return;
    }
    navigator.clipboard?.writeText(key).then(() => {
      this.copied.set(true);
    });
  }

  @HostListener('document:keydown.escape')
  handleEscape(): void {
    if (this.revealedApiKey()) {
      this.closeRevealModal();
    } else if (this.confirmingSubscription()) {
      this.closeConfirmModal();
    }
  }

  closeRevealModal(): void {
    this.revealedApiKey.set(null);
    this.revealedSubscription.set(null);
    this.showApiKey.set(false);
    this.copied.set(false);
  }

  onSearchInput(event: Event): void {
    const value = (event.target as HTMLInputElement).value;
    this.search$.next(value);
  }

  goToPage(page: number): void {
    const totalPages = this.pageData()?.totalPages ?? 0;
    if (page < 0 || page >= totalPages) {
      return;
    }
    this.currentPage.set(page);
    this.loadTrigger$.next();
  }

  retry(): void {
    this.loadTrigger$.next();
    if (this.mode() === 'subscribed') {
      this.loadActiveSubscriptions();
    }
  }

  onViewDetails(api: ApiCardDto): void {
    if (this.mode() === 'published') {
      this.router.navigate(['/profile/projects', api.id]);
    } else {
      this.router.navigate(['/marketplace', api.id]);
    }
  }

  private loadActiveSubscriptions(): void {
    this.checkoutService
      .getMySubscriptions()
      .pipe(
        catchError(() => EMPTY),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe((subs) => {
        const map: Record<number, SubscriptionStatusResponse> = {};
        for (const sub of subs) {
          if (sub.status === 'ACTIVE' && !map[sub.apiId]) {
            map[sub.apiId] = sub;
          }
        }
        this.activeSubscriptionsByApiId.set(map);
      });
  }

  private markSubscriptionKeyUnavailable(apiId: number): void {
    this.activeSubscriptionsByApiId.update((current) => {
      const existing = current[apiId];
      if (!existing) {
        return current;
      }
      return {
        ...current,
        [apiId]: { ...existing, apiKeyAvailable: false },
      };
    });
  }

  private extractRetrieveError(err: unknown): string {
    if (err instanceof HttpErrorResponse) {
      const msg = (err.error as { message?: string } | null)?.message;
      if (msg) {
        return msg;
      }
      if (err.status === 409) {
        return 'This API key has already been retrieved or has expired.';
      }
      if (err.status === 403) {
        return 'You are not authorized to retrieve this API key.';
      }
      if (err.status === 404) {
        return 'Subscription or active API key was not found.';
      }
    }
    return 'Unable to retrieve the API key right now. Please try again.';
  }
}
