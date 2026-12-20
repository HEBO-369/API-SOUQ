import { JsonPipe } from '@angular/common';
import {
  Component,
  computed,
  effect,
  input,
  signal,
} from '@angular/core';

import { FormsModule } from '@angular/forms';

import { environment } from '../../../../../../../enviroments/enviroment';

import {
  ApiEndpointDto,
  EndpointParameter,
  JsonValue,
} from '../../../market-place/models/marketplace.models';
import { lookupIgnoreCase } from '../../../market-place/models/endpoint.schema.util';

const GATEWAY_BASE = `${environment.apiBaseUrl}/gateway`;

type RequestTab = 'auth' | 'headers' | 'params' | 'body';
type BottomTab = 'snippet' | 'request' | 'response';
type SnippetLang = 'curl' | 'js' | 'python';

type ParameterSection = 'path' | 'query';
// The gateway route SCRUM-180 / SCRUM-181 will serve: /api/gateway/{slug}/{path}.
// Until those branches land this component only prepares the request; it never sends it.
@Component({
  selector: 'app-endpoint-playground',
  standalone: true,
  imports: [FormsModule, JsonPipe],
  template: `
    @if (endpoint(); as ep) {
      <section class="request" aria-label="Request editor">
        <header class="ep-intro">
          @if (ep.name) { <h2>{{ ep.name }}</h2> }
          <div class="ep-header">
            <span class="method" [attr.data-method]="method()">{{ method() }}</span>
            <code>{{ resolvedPath() }}</code>
          </div>
          @if (ep.description) { <p>{{ ep.description }}</p> }
        </header>

        <nav class="request-tabs" aria-label="Request settings">
          <button type="button" [attr.aria-pressed]="activeTab() === 'params'" (click)="activeTab.set('params')">
            Params <span>{{ pathParams().length + queryParams().length }}</span>
          </button>
          <button type="button" [attr.aria-pressed]="activeTab() === 'headers'" (click)="activeTab.set('headers')">
            Headers
          </button>
          <button type="button" [attr.aria-pressed]="activeTab() === 'body'" (click)="activeTab.set('body')">
            Body
          </button>
          <button type="button" [attr.aria-pressed]="activeTab() === 'auth'" (click)="activeTab.set('auth')">
            Authorization
          </button>
        </nav>
        <div class="tab-body">
          <!-- Authorization -->
          @if (activeTab() === 'auth') {
            <div class="info-box">
              <strong>API Key Authentication</strong>
              <p>
                Pass your subscription key in the
                <code>X-API-Key</code> request header.
              </p>
              <input
                type="text"
                class="field-input"
                aria-label="X-API-Key" value="YOUR_API_SOUQ_KEY"
                readonly
              />
            </div>
          <!-- Headers -->
          } @else if (activeTab() === 'headers') {
            <h5 class="section-title">Platform Headers</h5>
            <div class="kv-row">
              <span class="kv-key">X-API-Key</span>
              <input
                type="text"
                class="field-input"
                aria-label="X-API-Key" value="YOUR_API_SOUQ_KEY"
                readonly
              />
            </div>
            @if (requestHeaders()['Content-Type']; as contentType) {
              <div class="kv-row">
                <span class="kv-key">Content-Type</span>
                <input
                  class="field-input"
                  aria-label="Content-Type" [value]="contentType"
                  readonly
                />
              </div>
            }
            <h5 class="section-title">Custom Headers</h5>
            @for (header of headers(); track header.name) {
              <div class="param-group">
                <label [for]="'header-' + header.name">
                  {{ header.name }}
                  @if (header.required) {
                    <span class="req">Required</span>
                  } @else {
                    <span class="type-hint">Optional</span>
                  }
                </label>
                <input
                  [id]="'header-' + header.name"
                  class="field-input"
                  type="text"
                  [ngModel]="headerValues()[header.name]"
                  (ngModelChange)="updateHeader(header.name, $event)"
                />
                @if (header.description) {
                  <small class="type-hint">
                    {{ header.description }}
                  </small>
                }
              </div>
            } @empty {
              <p class="muted">No custom headers.</p>
            }
          <!-- Parameters -->
          } @else if (activeTab() === 'params') {
            <h5 class="section-title">Path Parameters</h5>
            @for (param of pathParams(); track param.name) {
              <div class="param-group">
                <label [for]="'path-' + param.name">
                  {{ param.name }}
                  <span class="req">Required</span>
                </label>
                @if (param.enumValue?.length) {
                  <select
                    [id]="'path-' + param.name"
                    class="field-input"
                    [ngModel]="pathValues()[param.name]"
                    (ngModelChange)="updateParam('path', param.name, $event)"
                  >
                    <option value="">Select value</option>
                    @for (value of param.enumValue ?? []; track $index) {
                      <option [value]="text(value)">
                        {{ value }}
                      </option>
                    }
                  </select>
                } @else if (param.type.toLowerCase() === 'boolean') {
                  <select
                    [id]="'path-' + param.name"
                    class="field-input"
                    [ngModel]="pathValues()[param.name]"
                    (ngModelChange)="updateParam('path', param.name, $event)"
                  >
                    <option value="">Select value</option>
                    <option value="true">true</option>
                    <option value="false">false</option>
                  </select>
                } @else {
                  <input
                    [id]="'path-' + param.name"
                    class="field-input"
                    type="text"
                    [ngModel]="pathValues()[param.name]"
                    (ngModelChange)="updateParam('path', param.name, $event)"
                  />
                }
                <small class="type-hint">{{ hint(param) }}</small>
              </div>
            } @empty {
              <p class="muted">No path parameters.</p>
            }
            <h5 class="section-title">Query Parameters</h5>
            @for (param of queryParams(); track param.name) {
              <div class="param-group">
                <label [for]="'query-' + param.name">
                  {{ param.name }}
                  @if (param.required) {
                    <span class="req">Required</span>
                  } @else {
                    <span class="type-hint">Optional</span>
                  }
                </label>
                @if (param.enumValue?.length) {
                  <select
                    [id]="'query-' + param.name"
                    class="field-input"
                    [ngModel]="queryValues()[param.name]"
                    (ngModelChange)="updateParam('query', param.name, $event)"
                  >
                    <option value="">Select value</option>
                    @for (value of param.enumValue ?? []; track $index) {
                      <option [value]="text(value)">
                        {{ value }}
                      </option>
                    }
                  </select>
                } @else if (param.type.toLowerCase() === 'boolean') {
                  <select
                    [id]="'query-' + param.name"
                    class="field-input"
                    [ngModel]="queryValues()[param.name]"
                    (ngModelChange)="updateParam('query', param.name, $event)"
                  >
                    <option value="">Select value</option>
                    <option value="true">true</option>
                    <option value="false">false</option>
                  </select>
                } @else {
                  <input
                    [id]="'query-' + param.name"
                    class="field-input"
                    type="text"
                    [ngModel]="queryValues()[param.name]"
                    (ngModelChange)="updateParam('query', param.name, $event)"
                  />
                }
                <small class="type-hint">{{ hint(param) }}</small>
              </div>
            } @empty {
              <p class="muted">No query parameters.</p>
            }
          <!-- Request Body -->
          } @else if (activeTab() === 'body') {
            @if (bodyType() === 'NONE') {
              <p class="muted">
                This endpoint does not accept a request body.
              </p>
            } @else {
              <h5 class="section-title">
                {{ bodyType() }} Request Body
                @if (requestBody()?.required) {
                  <span class="req">Required</span>
                }
              </h5>
              @if (requestBody()?.contentType) {
                <small class="type-hint">{{ requestBody()?.contentType }}</small>
              }
              @if (requestBody()?.description) {
                <p class="type-hint">
                  {{ requestBody()?.description }}
                </p>
              }
              <textarea
                class="body-editor field-input"
                aria-label="Request body"
                [ngModel]="bodyText()"
                (ngModelChange)="bodyText.set($event)"
                [placeholder]="bodyType() === 'JSON'
                  ? 'Enter JSON payload...'
                  : 'Enter text payload...'"
              ></textarea>
              @if (bodyError()) {
                <p class="validation-error">
                  {{ bodyError() }}
                </p>
              }
            }
          }
        </div>
      </section>

      <div class="reference">
        <section class="preview" [class.folded]="!bottomOpen()" aria-label="Request and response previews">
          <nav class="preview-tabs" aria-label="Preview">
            <button type="button" [attr.aria-pressed]="bottomTab() === 'snippet'"
                    (click)="bottomTab.set('snippet'); bottomOpen.set(true)">Code snippet</button>
            <button type="button" [attr.aria-pressed]="bottomTab() === 'request'"
                    (click)="bottomTab.set('request'); bottomOpen.set(true)">Request</button>
            <button type="button" [attr.aria-pressed]="bottomTab() === 'response'"
                    (click)="bottomTab.set('response'); bottomOpen.set(true)">Sample response</button>
            <button type="button" class="fold" [attr.aria-expanded]="bottomOpen()"
                    [attr.aria-label]="bottomOpen() ? 'Hide preview' : 'Show preview'"
                    (click)="bottomOpen.set(!bottomOpen())">{{ bottomOpen() ? '−' : '+' }}</button>
          </nav>
          @if (bottomOpen()) {
            <div class="preview-body">
              @if (bottomTab() !== 'response') {
                <div class="tools">
                  @if (bottomTab() === 'snippet') {
                    <select aria-label="Snippet language" [ngModel]="snippetLang()" (ngModelChange)="snippetLang.set($event)">
                      <option value="curl">cURL</option>
                      <option value="js">JavaScript</option>
                      <option value="python">Python</option>
                    </select>
                  } @else {
                    <span>HTTP request</span>
                  }
                  <button type="button" class="copy-btn" (click)="copyCurrent()" aria-live="polite">
                    <svg viewBox="0 0 24 24" aria-hidden="true">
                      <rect x="8" y="8" width="12" height="13" rx="1"/><path d="M15 5V3H3v13h2"/>
                    </svg>
                    {{ copied() ? 'Copied' : 'Copy' }}
                  </button>
                </div>
                <pre class="code-box" [class.invalid]="requestErrors().length">{{ bottomTab() === 'snippet' ? codeSnippet() : requestPreview() }}</pre>
              } @else {
                <div class="response-status-tabs">
                  @for (response of responses(); track response.status) {
                    <button
                      type="button"
                      class="response-status-button"
                      [attr.aria-pressed]="selectedStatus() === response.status"
                      (click)="selectedStatus.set(response.status)"
                    >
                      {{ response.status }}
                    </button>
                  }
                </div>
                @if (selectedResponse(); as response) {
                  <p class="response-description">
                    {{ response.description }}
                  </p>
                  @if (response.body?.contentType) {
                    <small class="sample-muted">{{ response.body?.contentType }}</small>
                  }
                  @if (sampleResponse(); as example) {
                    @if (example.headers) {
                      <h5 class="sample-title">Response Headers</h5>
                      <pre class="code-box">{{ example.headers | json }}</pre>
                    }
                    <h5 class="sample-title">Response Body</h5>
                    @if (!response.body || response.body.type === 'NONE') {
                      <p class="sample-muted">No response body.</p>
                    } @else if (example.body !== undefined) {
                      @if (response.body.type === 'TEXT') {
                        <pre class="code-box">{{ example.body }}</pre>
                      } @else {
                        <pre class="code-box">{{ example.body | json }}</pre>
                      }
                    } @else {
                      <p class="sample-muted">
                        No example body provided.
                      </p>
                    }
                  } @else {
                    <p class="sample-muted">
                      No example provided for status {{ response.status }}.
                    </p>
                  }
                } @else {
                  <p class="sample-muted">No responses documented.</p>
                }
              }
            </div>
          }
        </section>
        <ng-content />
      </div>
    } @else {
      <div class="empty-state">Select an endpoint to configure a request.</div>
    }
  `,
  styleUrls: ['../../method.css', './endpoint-playground.css'],
})
export class EndpointPlaygroundComponent {

  endpoint = input<ApiEndpointDto | null>(null);
  apiSlug = input<string | null>(null);

  readonly activeTab = signal<RequestTab>('params');
  readonly bottomTab = signal<BottomTab>('snippet');
  readonly snippetLang = signal<SnippetLang>('curl');

  readonly pathValues = signal<Record<string, string>>({});
  readonly queryValues = signal<Record<string, string>>({});
  readonly headerValues = signal<Record<string, string>>({});

  readonly bodyText = signal('');
  readonly selectedStatus = signal<number | null>(null);

  /** Collapse the preview to give documentation more room. */
  readonly bottomOpen = signal(true);
  readonly copied = signal(false);

  // used by the template for the options of a dropdown
  readonly text = (value: unknown): string => String(value);

  // Schema sections

  readonly pathParams = computed(
    () => this.endpoint()?.ioSchema?.pathParams ?? [],
  );

  readonly queryParams = computed(
    () => this.endpoint()?.ioSchema?.queryParams ?? [],
  );

  readonly headers = computed(
    () => this.endpoint()?.ioSchema?.headers ?? [],
  );

  readonly requestBody = computed(
    () => this.endpoint()?.ioSchema?.body ?? null,
  );

  readonly responses = computed(
    () => this.endpoint()?.ioSchema?.responses ?? [],
  );

  readonly bodyType = computed(
    () => this.requestBody()?.type ?? 'NONE',
  );

  readonly method = computed(
    () => (this.endpoint()?.httpMethod ?? 'GET').toUpperCase(),
  );

  constructor() {
    effect(() => {
      const ep = this.endpoint();

      const schema = ep?.ioSchema;
      const examples = ep?.dummyInputData;

      this.pathValues.set(
        this.initializeParams(
          schema?.pathParams ?? [],
          examples?.pathParams,
        ),
      );

      this.queryValues.set(
        this.initializeParams(
          schema?.queryParams ?? [],
          examples?.queryParams,
        ),
      );

      const headers: Record<string, string> = {};

      for (const header of schema?.headers ?? []) {
        // header names are compared ignoring upper/lower case
        headers[header.name] =
          lookupIgnoreCase(examples?.headers, header.name) ?? '';
      }

      this.headerValues.set(headers);

      const body = examples?.body;

      if (
        schema?.body?.type === 'NONE' ||
        !schema?.body ||
        body === undefined ||
        body === null
      ) {
        this.bodyText.set('');
      } else if (schema.body.type === 'TEXT') {
        this.bodyText.set(String(body));
      } else {
        this.bodyText.set(JSON.stringify(body, null, 2));
      }

      const responses = schema?.responses ?? [];

      const preferredResponse =
        responses.find(
          response => response.status === 200,
        ) ??
        responses.find(
          response =>
            response.status >= 200 &&
            response.status < 300,
        ) ??
        responses[0];

      this.selectedStatus.set(
        preferredResponse?.status ?? null,
      );
    });
  }

  private initializeParams(
    parameters: EndpointParameter[],
    examples?: Record<string, JsonValue> | null,
  ): Record<string, string> {

    const result: Record<string, string> = {};

    for (const param of parameters) {

      const value =
        examples?.[param.name] ?? param.defaultValue;

      result[param.name] =
        value === undefined || value === null
          ? ''
          : typeof value === 'object'
            ? JSON.stringify(value)
            : String(value);
    }

    return result;
  }

  /** "integer - description" under a parameter input */
  hint(param: EndpointParameter): string {
    return param.description
      ? `${param.type} - ${param.description}`
      : param.type;
  }

  updateParam(
    section: ParameterSection,
    name: string,
    value: string,
  ): void {

    const state =
      section === 'path'
        ? this.pathValues
        : this.queryValues;

    state.update(previous => ({
      ...previous,
      [name]: value,
    }));
  }

  updateHeader(name: string, value: string): void {
    this.headerValues.update(previous => ({
      ...previous,
      [name]: value,
    }));
  }

  /** Copies the code snippet or the request preview, whichever tab is open. */
  copyCurrent(): void {
    if (!navigator.clipboard) return;

    const text =
      this.bottomTab() === 'request'
        ? this.requestPreview()
        : this.codeSnippet();

    navigator.clipboard.writeText(text).then(
      () => {
        this.copied.set(true);
        setTimeout(() => this.copied.set(false), 1500);
      },
      () => undefined,
    );
  }

  // Build the path using path parameters only.

  readonly resolvedPath = computed(() => {

    const path = this.endpoint()?.path ?? '';
    const values = this.pathValues();

    return path.replace(
      /\{([^}]+)\}/g,
      (placeholder, name: string) => {

        const value = values[name];

        return value !== undefined && value !== ''
          ? encodeURIComponent(value)
          : placeholder;
      },
    );
  });

  // Build query parameters independently of the HTTP method.

  readonly queryString = computed(() => {

    const params = new URLSearchParams();
    const values = this.queryValues();

    for (const param of this.queryParams()) {

      const value = values[param.name];

      if (value !== undefined && value !== '') {
        params.append(param.name, value);
      }

    }

    return params.toString();
  });

  readonly gatewayUrl = computed(() => {

    const slug = this.apiSlug() || 'YOUR_API_SLUG';

    return (
      `${GATEWAY_BASE}/${encodeURIComponent(slug)}` +
      this.resolvedPath()
    );
  });

  readonly requestUrl = computed(() => {

    const query = this.queryString();

    return query
      ? `${this.gatewayUrl()}?${query}`
      : this.gatewayUrl();
  });

  // Body validation

  readonly bodyError = computed(() => {

    const type = this.bodyType();
    const text = this.bodyText();

    if (type === 'NONE') return '';

    if (text === '') {
      return this.requestBody()?.required
        ? 'Request body is required.'
        : '';
    }

    if (type === 'JSON') {

      try {
        const parsed: unknown = JSON.parse(text);

        if (
          parsed === null ||
          typeof parsed !== 'object'
        ) {
          return 'JSON body must be an object or array.';
        }

      } catch {
        return 'Invalid JSON body.';
      }

    }

    return '';
  });

  readonly bodyPayload = computed<JsonValue | undefined>(() => {

    if (this.bodyType() === 'NONE') {
      return undefined;
    }

    const text = this.bodyText();

    if (text === '' || this.bodyError()) {
      return undefined;
    }

    if (this.bodyType() === 'TEXT') {
      return text;
    }

    return JSON.parse(text) as JsonValue;
  });

  readonly serializedBody = computed<string | undefined>(() => {

    const payload = this.bodyPayload();

    if (payload === undefined) {
      return undefined;
    }

    return this.bodyType() === 'TEXT'
      ? String(payload)
      : JSON.stringify(payload);
  });

  // Build authentication, content type and custom headers.

  readonly requestHeaders = computed<Record<string, string>>(() => {

    const headers: Record<string, string> = {};

    for (const header of this.headers()) {

      const name = header.name;
      const lowerName = name.toLowerCase();

      // Prevent custom headers from overriding platform headers.

      if (
        lowerName === 'x-api-key' ||
        lowerName === 'content-type'
      ) {
        continue;
      }

      const value = this.headerValues()[name];

      if (value !== undefined && value !== '') {
        headers[name] = value;
      }
    }

    headers['X-API-Key'] = 'YOUR_API_SOUQ_KEY';

    const body = this.requestBody();

    if (body && body.type !== 'NONE') {

      const contentType =
        body.contentType ??
        (body.type === 'JSON'
          ? 'application/json'
          : 'text/plain');

      headers['Content-Type'] = contentType;
    }

    return headers;
  });

  /** Checks one typed value against the parameter's allowed values and type. */
  private checkValue(
    param: EndpointParameter,
    value: string,
    errors: string[],
  ): void {

    if (value === '') return;

    const type = param.type.toLowerCase();

    if (
      param.enumValue?.length &&
      !param.enumValue.some(allowed => String(allowed) === value)
    ) {
      errors.push(
        `${param.name} must be one of: ${param.enumValue.join(', ')}.`,
      );
    }

    if (type === 'integer' && !/^[+-]?\d+$/.test(value)) {
      errors.push(`${param.name} must be an integer.`);
    }

    if (
      type === 'number' &&
      (value.trim() === '' || !Number.isFinite(Number(value)))
    ) {
      errors.push(`${param.name} must be a number.`);
    }

    if (
      type === 'boolean' &&
      value !== 'true' &&
      value !== 'false'
    ) {
      errors.push(`${param.name} must be true or false.`);
    }
  }

  // Validate required request parameters.

  readonly requestErrors = computed(() => {

    const errors: string[] = [];

    if (!this.apiSlug()) {
      errors.push('API slug is missing.');
    }

    for (const param of this.pathParams()) {

      const value = this.pathValues()[param.name] ?? '';

      if (!value.trim()) {
        errors.push(`Path parameter ${param.name} is required.`);
      } else {
        this.checkValue(param, value, errors);
      }
    }

    if (/\{[^}]+\}/.test(this.resolvedPath())) {
      errors.push('Some path placeholders are unresolved.');
    }

    for (const param of this.queryParams()) {

      const value = this.queryValues()[param.name] ?? '';

      if (param.required && !value.trim()) {
        errors.push(`Query parameter ${param.name} is required.`);
      }

      this.checkValue(param, value, errors);
    }

    for (const header of this.headers()) {

      const value = this.headerValues()[header.name];

      if (header.required && !value?.trim()) {
        errors.push(`Header ${header.name} is required.`);
      }

      if (value && /[\r\n]/.test(value)) {
        errors.push(`Header ${header.name} contains invalid characters.`);
      }
    }

    if (this.bodyError()) {
      errors.push(this.bodyError());
    }

    return errors;
  });

  // Read response schemas and examples by HTTP status.

  readonly selectedResponse = computed(() => {

    const status = this.selectedStatus();

    return this.responses().find(
      response => response.status === status,
    ) ?? null;
  });

  readonly sampleResponse = computed(() => {

    const status = this.selectedStatus();

    if (status === null) return undefined;

    return this.endpoint()?.dummyOutputData?.[String(status)];
  });

  // Generate the complete HTTP request preview.

  readonly requestPreview = computed(() => {

    if (!this.endpoint()) return '';

    const errors = this.requestErrors();

    if (errors.length) {
      return errors.join('\n');
    }

    const lines = [
      `${this.method()} ${this.requestUrl()}`,
    ];

    for (const [name, value] of Object.entries(
      this.requestHeaders(),
    )) {
      lines.push(`${name}: ${value}`);
    }

    const body = this.serializedBody();

    if (body !== undefined) {
      lines.push('');

      lines.push(
        this.bodyType() === 'JSON'
          ? JSON.stringify(this.bodyPayload(), null, 2)
          : body,
      );
    }

    return lines.join('\n');
  });

  private shellQuote(value: string): string {
    return "'" + value.replace(/'/g, "'\"'\"'") + "'";
  }

  // Generate code snippets.

  readonly codeSnippet = computed(() => {

    if (!this.endpoint()) return '';

    const errors = this.requestErrors();

    if (errors.length) {
      return errors.join('\n');
    }

    const method = this.method();
    const url = this.requestUrl();
    const headers = this.requestHeaders();
    const body = this.serializedBody();

    if (this.snippetLang() === 'curl') {

      const lines = [
        `curl -X ${method} ${this.shellQuote(url)}`,
      ];

      for (const [name, value] of Object.entries(headers)) {
        lines.push(
          `  -H ${this.shellQuote(name + ': ' + value)}`,
        );
      }

      if (body !== undefined) {
        lines.push(`  -d ${this.shellQuote(body)}`);
      }

      return lines.join(' \\\n');
    }

    if (this.snippetLang() === 'js') {

      const options = {
        method,
        headers,
        ...(body !== undefined ? { body } : {}),
      };

      return [
        `const res = await fetch(`,
        `  ${JSON.stringify(url)},`,
        `  ${JSON.stringify(options, null, 2)}`,
        `);`,
        '',
        `console.log(res.status);`,
        `console.log(await res.text());`,
      ].join('\n');
    }

    const lines = [
      'import requests',
      '',
      'res = requests.request(',
      `    ${JSON.stringify(method)},`,
      `    ${JSON.stringify(url)},`,
      `    headers=${JSON.stringify(headers, null, 4)},`,
    ];

    if (body !== undefined) {
      lines.push(`    data=${JSON.stringify(body)},`);
    }

    lines.push(
      ')',
      '',
      'print(res.status_code)',
      'print(res.text)',
    );

    return lines.join('\n');
  });

}