import { JsonPipe } from '@angular/common';
import { Component, computed, effect, input, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiEndpointDto } from '../../../market-place/models/marketplace.models';

type RequestTab = 'auth' | 'headers' | 'params' | 'body';
type BottomTab = 'snippet' | 'request' | 'response';
type SnippetLang = 'curl' | 'js' | 'python';

@Component({
  selector: 'app-endpoint-playground',
  standalone: true,
  imports: [FormsModule, JsonPipe],
  template: `
    <section class="playground">
      @if (endpoint(); as ep) {
        <div class="ep-header">
          <span class="method" [attr.data-method]="ep.httpMethod.toUpperCase()">
            {{ ep.httpMethod.toUpperCase() }}
          </span>
          <code class="ep-path">{{ ep.path }}</code>
        </div>

        <nav class="tabs">
          <button type="button" [class.active]="activeTab() === 'auth'" (click)="activeTab.set('auth')">Authorization</button>
          <button type="button" [class.active]="activeTab() === 'headers'" (click)="activeTab.set('headers')">Headers</button>
          <button type="button" [class.active]="activeTab() === 'params'" (click)="activeTab.set('params')">Params</button>
          <button type="button" [class.active]="activeTab() === 'body'" (click)="activeTab.set('body')">Body</button>
        </nav>

        <div class="tab-body">
          @if (activeTab() === 'auth') {
            <div class="info-box">
              <strong>API Key Authentication</strong>
              <p>Pass your subscription key in the <code>X-API-Key</code> request header after subscribing.</p>
              <input type="text" class="field-input" value="YOUR_API_SOUQ_KEY" readonly />
            </div>
          } @else if (activeTab() === 'headers') {
            <div class="kv-row">
              <span class="kv-key">Content-Type</span>
              <input type="text" class="field-input" value="application/json" readonly />
            </div>
            <div class="kv-row">
              <span class="kv-key">X-API-Key</span>
              <input type="text" class="field-input" value="YOUR_API_SOUQ_KEY" readonly />
            </div>
          } @else if (activeTab() === 'params') {
            <h5 class="section-title">Parameters</h5>
            @for (key of paramKeys(); track key) {
              <div class="param-group">
                <label [for]="'param-' + key">{{ key }} <span class="req">*</span></label>
                <input
                  [id]="'param-' + key"
                  type="text"
                  class="field-input"
                  [ngModel]="paramValues()[key]"
                  (ngModelChange)="updateParam(key, $event)"
                />
                <small class="type-hint">{{ inputTypes()[key] || 'string' }}</small>
              </div>
            } @empty {
              <p class="muted">No input parameters defined for this endpoint.</p>
            }
          } @else {
            <h5 class="section-title">JSON Payload Preview</h5>
            <pre class="code-box">{{ paramValues() | json }}</pre>
          }
        </div>

        <div class="bottom-panel">
          <div class="bottom-tabs">
            <button type="button" [class.active]="bottomTab() === 'snippet'" (click)="bottomTab.set('snippet')">Code snippet</button>
            <button type="button" [class.active]="bottomTab() === 'request'" (click)="bottomTab.set('request')">Request</button>
            <button type="button" [class.active]="bottomTab() === 'response'" (click)="bottomTab.set('response')">Sample Response</button>

            @if (bottomTab() === 'snippet') {
              <div class="lang-switch">
                <button type="button" [class.active]="snippetLang() === 'curl'" (click)="snippetLang.set('curl')">cURL</button>
                <button type="button" [class.active]="snippetLang() === 'js'" (click)="snippetLang.set('js')">JS</button>
                <button type="button" [class.active]="snippetLang() === 'python'" (click)="snippetLang.set('python')">Python</button>
              </div>
            }
          </div>

          <div class="bottom-content">
            @if (bottomTab() === 'snippet') {
              <pre class="code-box">{{ codeSnippet() }}</pre>
            } @else if (bottomTab() === 'request') {
              <pre class="code-box">{{ requestPreview() }}</pre>
            } @else {
              <pre class="code-box">{{ sampleResponse() | json }}</pre>
            }
          </div>
        </div>
      } @else {
        <div class="empty-state">Select an endpoint from the sidebar to inspect its parameters and code snippets.</div>
      }
    </section>
  `,
  styles: [`
    .playground { background: #fff; border: 1px solid #e2e8f0; border-radius: 10px; display: flex; flex-direction: column; overflow: hidden; }
    .ep-header { padding: 14px 16px; border-bottom: 1px solid #e2e8f0; display: flex; align-items: center; gap: 10px; background: #f8fafc; }
    .method { font-family: var(--mono); font-size: 0.75rem; font-weight: 700; padding: 3px 8px; border-radius: 4px; background: #dbeafe; color: #1d4ed8; }
    .method[data-method="POST"] { background: #dcfce7; color: #15803d; }
    .method[data-method="DELETE"] { background: #fee2e2; color: #b91c1c; }
    .ep-path { font-family: var(--mono); font-size: 0.9rem; color: #0f172a; font-weight: 600; }
    .tabs { display: flex; gap: 4px; padding: 0 16px; border-bottom: 1px solid #e2e8f0; }
    .tabs button { padding: 10px 12px; background: none; border: none; border-bottom: 2px solid transparent; cursor: pointer; font-size: 0.85rem; color: #475569; font-weight: 500; }
    .tabs button.active { color: #1d4ed8; border-bottom-color: #1d4ed8; font-weight: 600; }
    .tab-body { padding: 16px; min-height: 220px; }
    .section-title { margin: 0 0 12px; font-size: 0.95rem; font-weight: 700; font-family: var(--sans); color: #0f172a; }
    .param-group { margin-bottom: 14px; display: flex; flex-direction: column; gap: 4px; }
    .param-group label { font-size: 0.85rem; font-weight: 600; color: #1e293b; }
    .req { color: #dc2626; }
    .field-input { width: 100%; padding: 8px 10px; border: 1px solid #cbd5e1; border-radius: 6px; font-size: 0.88rem; font-family: var(--mono); }
    .type-hint { color: #64748b; font-size: 0.78rem; }
    .kv-row { display: grid; grid-template-columns: 140px 1fr; gap: 10px; align-items: center; margin-bottom: 10px; }
    .kv-key { font-family: var(--mono); font-size: 0.82rem; font-weight: 600; color: #334155; }
    .info-box { display: flex; flex-direction: column; gap: 8px; font-size: 0.88rem; color: #334155; }
    .bottom-panel { border-top: 1px solid #e2e8f0; background: #0f172a; color: #e2e8f0; }
    .bottom-tabs { display: flex; align-items: center; gap: 6px; padding: 8px 12px; border-bottom: 1px solid #1e293b; }
    .bottom-tabs button { background: none; border: none; color: #94a3b8; font-size: 0.8rem; padding: 4px 8px; border-radius: 4px; cursor: pointer; }
    .bottom-tabs button.active { background: #1e293b; color: #fff; font-weight: 600; }
    .lang-switch { margin-left: auto; display: flex; gap: 4px; }
    .bottom-content { padding: 12px 16px; }
    .code-box { margin: 0; font-family: var(--mono); font-size: 0.8rem; line-height: 1.5; white-space: pre-wrap; word-break: break-word; background: #0f172a; color: #e2e8f0; padding: 10px; border-radius: 6px; }
    .muted, .empty-state { color: #64748b; font-size: 0.9rem; padding: 20px; text-align: center; }
  `]
})
export class EndpointPlaygroundComponent {
  endpoint = input<ApiEndpointDto | null>(null);
  apiSlug = input<string | null>(null);

  readonly activeTab = signal<RequestTab>('params');
  readonly bottomTab = signal<BottomTab>('snippet');
  readonly snippetLang = signal<SnippetLang>('curl');
  readonly paramValues = signal<Record<string, string>>({});

  constructor() {
    effect(() => {
      const ep = this.endpoint();
      const next: Record<string, string> = {};
      if (ep?.dummyInputData) {
        for (const [k, v] of Object.entries(ep.dummyInputData)) {
          next[k] = typeof v === 'string' ? v : JSON.stringify(v);
        }
      }
      const schemaInput = this.extractSchemaSection(ep?.ioSchema, 'input');
      for (const k of Object.keys(schemaInput)) {
        if (!(k in next)) next[k] = '';
      }
      this.paramValues.set(next);
    });
  }

  readonly inputTypes = computed<Record<string, string>>(() => {
    const raw = this.extractSchemaSection(this.endpoint()?.ioSchema, 'input');
    const result: Record<string, string> = {};
    for (const [k, v] of Object.entries(raw)) {
      result[k] = String(v);
    }
    return result;
  });

  readonly paramKeys = computed(() => Object.keys(this.paramValues()));

  readonly sampleResponse = computed(() => {
    return this.extractSchemaSection(this.endpoint()?.ioSchema, 'output');
  });

  readonly requestPreview = computed(() => {
    const ep = this.endpoint();
    if (!ep) return '';
    const slug = this.apiSlug() || 'api';
    const method = ep.httpMethod.toUpperCase();
    const base = `https://gateway.apisouq.com/${slug}${ep.path}`;
    if (method === 'GET') {
      const qs = new URLSearchParams(this.paramValues()).toString();
      return `${method} ${qs ? `${base}?${qs}` : base}\nX-API-Key: YOUR_API_SOUQ_KEY`;
    }
    return `${method} ${base}\nContent-Type: application/json\nX-API-Key: YOUR_API_SOUQ_KEY\n\n${JSON.stringify(this.paramValues(), null, 2)}`;
  });

  readonly codeSnippet = computed(() => {
    const ep = this.endpoint();
    if (!ep) return '';
    const slug = this.apiSlug() || 'api';
    const method = ep.httpMethod.toUpperCase();
    const base = `https://gateway.apisouq.com/${slug}${ep.path}`;
    const vals = this.paramValues();
    const qs = new URLSearchParams(vals).toString();
    const fullUrl = method === 'GET' && qs ? `${base}?${qs}` : base;

    if (this.snippetLang() === 'curl') {
      const bodyPart = method === 'GET' ? '' : ` \\\n  -d '${JSON.stringify(vals)}'`;
      return `curl -X ${method} "${fullUrl}" \\\n  -H "X-API-Key: YOUR_API_SOUQ_KEY" \\\n  -H "Content-Type: application/json"${bodyPart}`;
    }
    if (this.snippetLang() === 'js') {
      const bodyPart = method === 'GET' ? '' : `,\n  body: JSON.stringify(${JSON.stringify(vals, null, 2)})`;
      return `const res = await fetch("${fullUrl}", {\n  method: "${method}",\n  headers: {\n    "X-API-Key": "YOUR_API_SOUQ_KEY",\n    "Content-Type": "application/json"\n  }${bodyPart}\n});\nconst data = await res.json();`;
    }
    const bodyPart = method === 'GET' ? '' : `, json=${JSON.stringify(vals)}`;
    return `import requests\n\nres = requests.request(\n    "${method}",\n    "${fullUrl}",\n    headers={"X-API-Key": "YOUR_API_SOUQ_KEY"}${bodyPart}\n)\nprint(res.json())`;
  });

  updateParam(key: string, value: string): void {
    this.paramValues.update(prev => ({ ...prev, [key]: value }));
  }

  private extractSchemaSection(
    schema: Record<string, unknown> | null | undefined,
    key: 'input' | 'output',
  ): Record<string, unknown> {
    if (!schema || typeof schema[key] !== 'object' || schema[key] === null) {
      return {};
    }
    return schema[key] as Record<string, unknown>;
  }
}