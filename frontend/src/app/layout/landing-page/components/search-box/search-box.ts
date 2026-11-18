import { Component, ElementRef, HostListener, inject } from '@angular/core';
import { MOCK_API_SUMMARIES, MOCK_CATEGORIES } from '../../../../mocks/mock-data';

interface Option {
  kind: 'api' | 'category' | 'all';
  group: string;
  label: string;
  hint?: string;
  slug?: string;      
  categoryId?: number;
}

@Component({
  selector: 'app-search-box',
  standalone: true,
  templateUrl: './search-box.html',
  styleUrl: './search-box.css',
})
export class SearchBoxComponent {
  private host = inject<ElementRef<HTMLElement>>(ElementRef);

  query = '';
  isOpen = false;
  activeIndex = -1;
  options: Option[] = [];

  onInput(value: string) {
    this.query = value;
    if (!value.trim()) {
      this.close();
      return;
    }
    // TODO: fetch the search results from the backend (APIs and categories) based on the query
    this.options = this.buildOptions();
    this.activeIndex = -1;
    this.isOpen = true;
  }

  onFocus() {
    if (this.query.trim()) {
      this.options = this.buildOptions();
      this.isOpen = true;
    }
  }

  onKeydown(e: KeyboardEvent) {
    if (!this.isOpen) return;
    const n = this.options.length;
    switch (e.key) {
      case 'ArrowDown':
        e.preventDefault();
        this.activeIndex = (this.activeIndex + 1) % n;
        break;
      case 'ArrowUp':
        e.preventDefault();
        this.activeIndex = (this.activeIndex - 1 + n) % n;
        break;
      case 'Escape':
        this.close();
        break;
    }
  }

  onSubmit(e: Event) {
    e.preventDefault();
    if (this.isOpen && this.activeIndex >= 0) {
      this.select(this.options[this.activeIndex]);
    } else {
      this.searchAll();
    }
  }

  select(o: Option) {
    this.close();
    switch (o.kind) {
      case 'api':
        this.openApi(o.slug!);
        break;
      case 'category':
        this.openCategory(o.categoryId!);
        break;
      case 'all':
        this.searchAll();
        break;
    }
  }

  private openApi(slug: string) {
    // TODO: navigate to the API detail page using the router
    console.log('navigate → /apis/' + slug);
  }

  private openCategory(categoryId: number) {
    // TODO: navigate to the marketplace listing page with the category filter using the router
    console.log('navigate → /marketplace?category=' + categoryId);
  }

  private searchAll() {
    const q = this.query.trim();
    // TODO: navigate to the marketplace listing page with the search query using the router
    console.log('navigate → /marketplace' + (q ? '?q=' + q : ''));
    this.close();
  }

  private buildOptions(): Option[] {
    return [
      ...MOCK_API_SUMMARIES.slice(0, 4).map<Option>(a => ({
        kind: 'api', group: 'APIs', label: a.title, hint: 'from $' + a.startingPrice, slug: a.slug,
      })),
      ...MOCK_CATEGORIES.slice(0, 3).map<Option>(c => ({
        kind: 'category', group: 'Categories', label: c.name, categoryId: c.id,
      })),
      { kind: 'all', group: '', label: `See all results for “${this.query.trim()}”` },
    ];
  }

  close() {
    this.isOpen = false;
    this.activeIndex = -1;
  }

  @HostListener('document:click', ['$event'])
  onDocumentClick(e: MouseEvent) {
    if (!this.host.nativeElement.contains(e.target as Node)) this.close();
  }
}