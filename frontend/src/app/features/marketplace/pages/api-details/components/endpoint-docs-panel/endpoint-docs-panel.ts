import { Component, computed, input } from '@angular/core';
import { ApiEndpointDto } from '../../../market-place/models/marketplace.models';

interface SchemaField {
  name: string;
  type: string;
}

@Component({
  selector: 'app-endpoint-docs-panel',
  standalone: true,
  template: `
    <aside class="docs-panel">
      <h4 class="panel-title">Endpoint documentation</h4>
      @if (endpoint(); as ep) {
        @if (ep.name) {
          <h3 class="ep-name">{{ ep.name }}</h3>
        }
        <div class="ep-title">
          <span class="method" [attr.data-method]="ep.httpMethod.toUpperCase()">
            {{ ep.httpMethod.toUpperCase() }}
          </span>
          <span>{{ ep.path }}</span>
        </div>

        @if (ep.description) {
          <p class="ep-desc">{{ ep.description }}</p>
        }

        <div class="doc-section">
          <h5>Input Parameters</h5>
          @for (field of inputFields(); track field.name) {
            <div class="field-row">
              <div>
                <span class="field-name">{{ field.name }}</span>
                <span class="field-type">{{ field.type }}</span>
              </div>
              <span class="req-badge">Required</span>
            </div>
          } @empty {
            <p class="muted">No input parameters documented.</p>
          }
        </div>

        <div class="doc-section">
          <h5>Response Schema</h5>
          @for (field of outputFields(); track field.name) {
            <div class="field-row">
              <span class="field-name">{{ field.name }}</span>
              <span class="field-type">{{ field.type }}</span>
            </div>
          } @empty {
            <p class="muted">No output schema documented.</p>
          }
        </div>
      } @else {
        <p class="muted">Select an endpoint to view its documentation.</p>
      }
    </aside>
  `,
  styles: [`
    .docs-panel { background: #fff; border: 1px solid #e2e8f0; border-radius: 10px; padding: 16px; }
    .panel-title { margin: 0 0 14px; font-size: 0.95rem; font-weight: 700; font-family: var(--sans); color: #0f172a; border-bottom: 1px solid #e2e8f0; padding-bottom: 10px; }
    .ep-name { margin: 0 0 8px; font-size: 1rem; font-weight: 700; font-family: var(--sans); color: #0f172a; }
    .ep-title { display: flex; align-items: center; gap: 8px; font-family: var(--mono); font-size: 0.85rem; font-weight: 600; margin-bottom: 12px; word-break: break-all; }
    .ep-desc { color: #475569; font-size: 0.85rem; line-height: 1.55; margin: 0 0 16px; }
    .method { font-size: 0.7rem; font-weight: 700; padding: 2px 6px; border-radius: 4px; background: #dbeafe; color: #1d4ed8; }
    .method[data-method="POST"] { background: #dcfce7; color: #15803d; }
    .doc-section { margin-bottom: 18px; }
    .doc-section h5 { margin: 0 0 10px; font-size: 0.82rem; text-transform: uppercase; letter-spacing: 0.04em; color: #64748b; font-family: var(--sans); }
    .field-row { display: flex; justify-content: space-between; align-items: center; padding: 8px 0; border-bottom: 1px solid #f1f5f9; font-size: 0.84rem; }
    .field-name { font-family: var(--mono); font-weight: 600; color: #0f172a; margin-right: 8px; }
    .field-type { font-family: var(--mono); color: #64748b; font-size: 0.78rem; }
    .req-badge { font-size: 0.72rem; font-weight: 600; color: #b91c1c; background: #fee2e2; padding: 2px 6px; border-radius: 4px; }
    .muted { color: #64748b; font-size: 0.85rem; }
  `]
})
export class EndpointDocsPanelComponent {
  endpoint = input<ApiEndpointDto | null>(null);

  readonly inputFields = computed(() => this.parseSection('input'));
  readonly outputFields = computed(() => this.parseSection('output'));

  private parseSection(key: 'input' | 'output'): SchemaField[] {
    const schema = this.endpoint()?.ioSchema;
    if (!schema || typeof schema[key] !== 'object' || schema[key] === null) return [];
    return Object.entries(schema[key] as Record<string, unknown>).map(([name, type]) => ({
      name,
      type: String(type),
    }));
  }
}
