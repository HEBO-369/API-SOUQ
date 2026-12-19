import { Component, computed, input, output, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiEndpointDto } from '../../../market-place/models/marketplace.models';

@Component({
  selector: 'app-endpoints-sidebar',
  standalone: true,
  imports: [FormsModule],
  template: `
    <aside class="sidebar">
      <div class="sidebar-head">
        <h4>Endpoints ({{ endpoints().length }})</h4>
        <input
          type="search"
          class="search-input"
          placeholder="Search endpoints..."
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
              (click)="selectEndpoint.emit(ep)"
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
    </aside>
  `,
  styles: [`
    .sidebar { background: #fff; border: 1px solid #e2e8f0; border-radius: 10px; display: flex; flex-direction: column; height: 100%; overflow: hidden; }
    .sidebar-head { padding: 14px; border-bottom: 1px solid #e2e8f0; }
    .sidebar-head h4 { margin: 0 0 10px; font-size: 0.9rem; font-weight: 700; color: #0f172a; font-family: var(--sans); }
    .search-input { width: 100%; padding: 8px 10px; border: 1px solid #cbd5e1; border-radius: 6px; font-size: 0.85rem; }
    .ep-list { list-style: none; padding: 8px; margin: 0; overflow-y: auto; flex: 1; display: flex; flex-direction: column; gap: 4px; }
    .ep-item { width: 100%; display: flex; align-items: flex-start; gap: 8px; padding: 9px 10px; border: 1px solid transparent; border-radius: 6px; background: transparent; cursor: pointer; text-align: left; font-size: 0.85rem; }
    .ep-item:hover { background: #f8fafc; }
    .ep-item.active { background: #eff6ff; border-color: #bfdbfe; color: #1d4ed8; font-weight: 600; }
    .method { font-family: var(--mono); font-size: 0.7rem; font-weight: 700; padding: 2px 6px; border-radius: 4px; flex-shrink: 0; background: #e2e8f0; color: #334155; }
    .method[data-method="GET"] { background: #dbeafe; color: #1d4ed8; }
    .method[data-method="POST"] { background: #dcfce7; color: #15803d; }
    .method[data-method="PUT"], .method[data-method="PATCH"] { background: #fef3c7; color: #b45309; }
    .method[data-method="DELETE"] { background: #fee2e2; color: #b91c1c; }
    .ep-text { display: flex; flex-direction: column; gap: 2px; min-width: 0; }
    .ep-name { font-size: 0.82rem; font-weight: 600; color: #0f172a; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
    .path { overflow: hidden; text-overflow: ellipsis; white-space: nowrap; font-family: var(--mono); font-size: 0.76rem; color: #475569; }
    .empty { padding: 16px; text-align: center; color: #64748b; font-size: 0.85rem; }
  `]
})
export class EndpointsSidebarComponent {
  endpoints = input.required<ApiEndpointDto[]>();
  selectedId = input<number | null>(null);
  selectEndpoint = output<ApiEndpointDto>();

  readonly query = signal('');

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
