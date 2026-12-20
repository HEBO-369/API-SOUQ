import { CurrencyPipe } from '@angular/common';
import { Component, computed, input, output, signal } from '@angular/core';
import { ApiCardDto } from '../../../features/marketplace/pages/market-place/models/marketplace.models';

interface Tag {
  label: string;
  kind: 'category' | 'lang';
}

@Component({
  selector: 'app-api-card',
  standalone: true,
  imports: [CurrencyPipe],
  templateUrl: './api-card.html',
  styleUrls: ['./api-card.css', './catalog-card.css'],
})
export class ApiCard {
  api = input.required<ApiCardDto>();
  viewDetails = output<ApiCardDto>();

  imageFailed = signal(false);

  allTags = computed<Tag[]>(() => {
    const cats = this.api().categories ?? [];
    const langs = this.api().languages ?? [];
    const tags: Tag[] = [];

    for (let i = 0; i < Math.max(cats.length, langs.length); i++) {
      if (cats[i]) tags.push({ label: cats[i], kind: 'category' });
      if (langs[i]) tags.push({ label: langs[i], kind: 'lang' });
    }
    return tags;
  });
}
