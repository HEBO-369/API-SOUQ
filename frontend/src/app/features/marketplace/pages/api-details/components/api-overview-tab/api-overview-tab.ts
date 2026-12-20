import { DecimalPipe } from '@angular/common';
import { Component, input } from '@angular/core';
import { ApiDetailsDto } from '../../../market-place/models/marketplace.models';

@Component({
  selector: 'app-api-overview-tab',
  standalone: true,
  imports: [DecimalPipe],
  template: `
    <div class="overview-grid">
      <div class="card">
        <h3>About {{ api().title }}</h3>
        <p class="desc">{{ api().description || 'No description provided.' }}</p>

        <div class="meta-row">
          @if (api().seller; as seller) {
            <span><strong>Provider:</strong> {{ seller.firstName }} {{ seller.lastName }}</span>
          }
          <span><strong>Hosting:</strong> {{ api().hostingType || 'N/A' }}</span>
          <span><strong>Status:</strong> {{ api().status }}</span>
        </div>

        @if (api().categories.length || api().languages.length || api().frameworks.length) {
          <div class="tags-wrap">
            @for (c of api().categories; track c) { <span class="tag cat">{{ c }}</span> }
            @for (l of api().languages; track l) { <span class="tag lang">{{ l }}</span> }
            @for (f of api().frameworks; track f) { <span class="tag fw">{{ f }}</span> }
          </div>
        }
      </div>

      @if (api().analytics; as stats) {
        <div class="stats-grid">
          <div class="stat-card">
            <span class="label">Total Requests</span>
            <strong>{{ stats.totalRequests ?? 0 | number }}</strong>
          </div>
          <div class="stat-card">
            <span class="label">Success Rate</span>
            <strong>{{ ((stats.successRate ?? 0) * 100) | number: '1.0-1' }}%</strong>
          </div>
          <div class="stat-card">
            <span class="label">Avg Latency</span>
            <strong>{{ stats.averageLatencyMs ?? 0 | number: '1.0-0' }} ms</strong>
          </div>
        </div>
      }

      @if (api().media.length) {
        <div class="card">
          <h4>Media & Screenshots</h4>
          <div class="media-grid">
            @for (item of api().media; track item.id) {
              <a class="media-item" [href]="item.mediaUrl" target="_blank" rel="noopener">
                <span>{{ item.mediaType || 'MEDIA' }}</span>
                <small>{{ item.mediaUrl }}</small>
              </a>
            }
          </div>
        </div>
      }
    </div>
  `,
  styles: [`
    .overview-grid { display: grid; gap: 24px; padding: 26px 0; overflow-wrap: anywhere; }
    .card, .stats-grid { background: white; border: 2px solid var(--ink); padding: 24px; }
    h3, h4 { margin-bottom: 14px; font: 400 1.4rem var(--slab); }
    .desc { max-width: 80ch; white-space: pre-line; }
    .meta-row, .tags-wrap { display: flex; flex-wrap: wrap; gap: 10px 24px; margin-top: 16px; font-size: .9rem; }
    .tags-wrap { gap: 8px; }
    .tag { font: .84rem var(--mono); background: var(--paper); padding: 4px 9px; }
    .lang { background: #d7f4ee; }
    .fw { background: #ffedcd; }
    .stats-grid, .media-grid {
      display: grid; grid-template-columns: repeat(auto-fit, minmax(min(200px, 100%), 1fr)); gap: 18px;
    }
    .stats-grid { background: var(--lapis); color: white; }
    .stat-card, .media-item { display: grid; gap: 4px; font-size: .9rem; }
    @container api (min-width: 1001px) { .stats-grid { display: none; } }
    .stat-card strong { color: var(--sun); font: 500 1.45rem var(--mono); }
    .media-item { padding: 12px; border: 1px solid #a1a7b2; }
    .media-item:hover { background: var(--paper); }
  `]
})
export class ApiOverviewTabComponent {
  api = input.required<ApiDetailsDto>();
}
