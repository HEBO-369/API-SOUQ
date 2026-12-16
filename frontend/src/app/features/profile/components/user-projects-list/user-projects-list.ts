import { Component, DestroyRef, OnInit, computed, inject, input, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Router } from '@angular/router';
import { EMPTY, Subject, catchError, debounceTime, distinctUntilChanged, switchMap } from 'rxjs';
import { ApiCard } from '../../../../shared/components/api-card/api-card';
import {
  ApiCardDto,
  ApiFilter,
  PageResponse,
} from '../../../marketplace/pages/market-place/models/marketplace.models';
import { ProfileService } from "../../service/ProfileService";

@Component({
  selector: 'app-user-projects-list',
  imports: [ApiCard],
  templateUrl: './user-projects-list.html',
  styleUrl: './user-projects-list.css',
})
export class UserProjectsList implements OnInit {
  private readonly profileService = inject(ProfileService);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);

  mode = input.required<'published' | 'subscribed'>();

  searchQuery = signal('');
  currentPage = signal(0);
  pageData = signal<PageResponse<ApiCardDto> | null>(null);
  loading = signal(false);
  error = signal<string | null>(null);

  apis = computed(() => this.pageData()?.content ?? []);

  private readonly search$ = new Subject<string>();
  private readonly loadTrigger$ = new Subject<void>();

  ngOnInit(): void {
    this.search$
      .pipe(
        debounceTime(300),
        distinctUntilChanged(),
        takeUntilDestroyed(this.destroyRef)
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
            })
          );
        }),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe((page) => {
        this.pageData.set(page);
        this.loading.set(false);
      });

    this.loadTrigger$.next();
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
  }

  onViewDetails(api: ApiCardDto): void {
    if (this.mode() === 'published') {
      this.router.navigate(['/profile/projects', api.id]);
    } else {
      this.router.navigate(['/marketplace', api.id]);
    }
  }
}
