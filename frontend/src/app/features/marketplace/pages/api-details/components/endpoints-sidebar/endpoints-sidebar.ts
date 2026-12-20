import { Component, computed, input, output, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiEndpointDto } from '../../../market-place/models/marketplace.models';

@Component({
  selector: 'app-endpoints-sidebar',
  standalone: true,
  imports: [FormsModule],
  template: `
    <aside class="sidebar" [class.browsing]="browsing()">
      <button type="button" class="browse" aria-controls="endpoint-browser" [attr.aria-expanded]="browsing()"
              (click)="browsing.set(!browsing())">
        Browse endpoints ({{ endpoints().length }}) <span>{{ browsing() ? '−' : '+' }}</span>
      </button>
      <div id="endpoint-browser">
        <div class="sidebar-head">
          <h2>Endpoints</h2>
          <input
            type="search"
            class="search-input"
            placeholder="Search endpoints…"
            aria-label="Search endpoints"
            [ngModel]="query()"
            (ngModelChange)="query.set($event)"
          />
        </div>

        <ul class="ep-list">
          @for (ep of filtered(); track ep.id) {
            <li>
              <button
                type="button"
                class="ep-item"
                [class.active]="selectedId() === ep.id"
                [attr.aria-current]="selectedId() === ep.id ? 'true' : null"
                (click)="selectEndpoint.emit(ep); browsing.set(false)"
              >
                <span class="method" [attr.data-method]="ep.httpMethod.toUpperCase()">
                  {{ ep.httpMethod.toUpperCase() }}
                </span>
                <span class="ep-text">
                  @if (ep.name) {
                    <span class="ep-name" [title]="ep.name">{{ ep.name }}</span>
                  }
                  <span class="path" [title]="ep.path">{{ ep.path }}</span>
                </span>
              </button>
            </li>
          } @empty {
            <li class="empty">No matching endpoints.</li>
          }
        </ul>
      </div>
    </aside>
  `,
  styleUrls: ['../../method.css', './endpoints-sidebar.css'],
})
export class EndpointsSidebarComponent {
  endpoints = input.required<ApiEndpointDto[]>();
  selectedId = input<number | null>(null);
  selectEndpoint = output<ApiEndpointDto>();

  readonly query = signal('');
  readonly browsing = signal(false);

  readonly filtered = computed(() => {
    const q = this.query().trim().toLowerCase();
    const list = this.endpoints();
    if (!q) return list;
    return list.filter(ep =>
      ep.path.toLowerCase().includes(q) ||
      ep.httpMethod.toLowerCase().includes(q) ||
      (ep.name ?? '').toLowerCase().includes(q),
    );
  });
}