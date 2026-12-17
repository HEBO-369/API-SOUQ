import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { ApiCard } from '../../../../../../shared/components/api-card/api-card';
import { ApiCardDto, ApiFilter, FilterOptions, PageResponse } from '../../models/marketplace.models';
import { MarketplaceApi } from '../../services/marketplace-api';

const PAGE_SIZE = 12;
const DEFAULT_SORT = 'createdAt,desc';

const emptyFilter = (): ApiFilter => ({
  hostingType: '',
  categoryIds: [],
  languageIds: [],
  frameworkIds: [],
});

@Component({
  selector: 'app-marketplace-list',
  standalone: true,
  imports: [FormsModule, ApiCard],
  templateUrl: './marketplace-list.html',
  styleUrl: './marketplace-list.css',
})
export class MarketplaceList implements OnInit {
  private readonly api = inject(MarketplaceApi);
  private readonly router = inject(Router);

  readonly pageSize = PAGE_SIZE;
  readonly skeletons = Array(PAGE_SIZE).fill(0);
readonly optionsError = signal(false);
readonly sortOptions = [
  { value: 'createdAt,desc',   label: 'Newest first' },
  { value: 'createdAt,asc',    label: 'Oldest first' },
  { value: 'popularity,desc',  label: 'Most popular (requests)' },
  { value: 'successRate,desc', label: 'Highest success rate' },
  { value: 'latency,asc',      label: 'Fastest (lowest latency)' },
  { value: 'updated,desc',     label: 'Recently updated' },
  { value: 'title,asc',        label: 'Title A to Z' },
  { value: 'title,desc',       label: 'Title Z to A' },
];
  readonly hostingOptions = [
    { value: '', label: 'All' },
    { value: 'HOSTED', label: 'Hosted' },
    { value: 'EXTERNAL', label: 'External' },
  ];

  filter = emptyFilter();
  sort = DEFAULT_SORT;
  page = 0;
  moreOpen = false;

  readonly loading = signal(true);
  readonly error = signal<string | null>(null);
  readonly result = signal<PageResponse<ApiCardDto> | null>(null);
  readonly options = signal<FilterOptions>({ categories: [], languages: [], frameworks: [] });

  get groups() {
    const o = this.options();
    return [
      { label: 'Categories', options: o.categories, selected: this.filter.categoryIds! },
      { label: 'Languages', options: o.languages, selected: this.filter.languageIds! },
      { label: 'Frameworks', options: o.frameworks, selected: this.filter.frameworkIds! },
    ].filter(g => g.options.length > 0);
  }

  get selectedCount() {
    return this.groups.reduce((sum, g) => sum + g.selected.length, 0);
  }

  get hasFilters() {
    return Object.values(this.filter).some(v => (Array.isArray(v) ? v.length > 0 : v != null && v !== ''));
  }

  get rangeError() {
    const f = this.filter;
    if (f.minPrice != null && f.maxPrice != null && f.minPrice > f.maxPrice) {
      return "Min price can't be higher than max price.";
    }
    if (f.createdFrom && f.createdTo && f.createdFrom > f.createdTo) {
      return 'The start date must be before the end date.';
    }
    return null;
  }

 ngOnInit(): void {
  this.loadOptions();
  this.load();
}
loadOptions(): void {
  this.optionsError.set(false);
  this.api.getFilterOptions().subscribe({
    next: o => this.options.set(o),
    error: () => this.optionsError.set(true),
  });
}

  load(): void {
    this.loading.set(true);
    this.error.set(null);

    const filter = { ...this.filter, q: this.filter.q?.trim() };
    this.api.search(filter, this.page, PAGE_SIZE, this.sort).subscribe({
      next: res => {
        this.result.set(res);
        this.loading.set(false);
        console.log('MarketplaceList loaded', res.content, 'APIs');
      },
      error: (err: HttpErrorResponse) => {
        this.result.set(null);
        this.error.set(
          err.status === 0
            ? 'Cannot reach the server. Check that the backend is running.'
            : (err.error?.message ?? 'Something went wrong while loading the APIs.'),
        );
        this.loading.set(false);
      },
    });
  }

  apply(): void {
    if (this.rangeError) return;
    this.page = 0;
    this.load();
  }

  toggle(ids: number[], id: number): void {
    const i = ids.indexOf(id);
    if (i === -1) ids.push(id);
    else ids.splice(i, 1);
    this.apply();
  }

  reset(): void {
    this.filter = emptyFilter();
    this.sort = DEFAULT_SORT;
    this.apply();
  }

  goToPage(page: number): void {
    this.page = page;
    this.load();
    window.scrollTo(0, 0);
  }

  onViewDetails(api: ApiCardDto): void {
    const target = api.slug || String(api.id);
    this.router.navigate(['/marketplace', target]);
  }
}
