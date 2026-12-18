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
    .overview-grid { display: flex; flex-direction: column; gap: 16px; }
    .card { background: #fff; border: 1px solid #e2e8f0; border-radius: 10px; padding: 20px; }
    .card h3, .card h4 { margin: 0 0 10px; font-family: var(--sans); font-weight: 700; color: #0f172a; }
    .desc { color: #334155; line-height: 1.6; margin-bottom: 14px; }
    .meta-row { display: flex; flex-wrap: wrap; gap: 18px; font-size: 0.88rem; color: #475569; margin-bottom: 14px; }
    .tags-wrap { display: flex; flex-wrap: wrap; gap: 8px; }
    .tag { font-size: 0.78rem; padding: 4px 10px; border-radius: 999px; font-weight: 600; }
    .tag.cat { background: #eff6ff; color: #1d4ed8; }
    .tag.lang { background: #ecfdf5; color: #047857; }
    .tag.fw { background: #fef3c7; color: #b45309; }
    .stats-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(180px, 1fr)); gap: 14px; }
    .stat-card { background: #fff; border: 1px solid #e2e8f0; border-radius: 10px; padding: 16px; display: flex; flex-direction: column; gap: 4px; }
    .stat-card .label { font-size: 0.8rem; color: #64748b; }
    .stat-card strong { font-size: 1.4rem; color: #0f172a; }
    .media-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(220px, 1fr)); gap: 10px; }
    .media-item { display: flex; flex-direction: column; gap: 4px; padding: 12px; border: 1px solid #e2e8f0; border-radius: 8px; text-decoration: none; color: #1d4ed8; font-size: 0.82rem; word-break: break-all; }
  `]
})
export class ApiOverviewTabComponent {
  api = input.required<ApiDetailsDto>();
}
