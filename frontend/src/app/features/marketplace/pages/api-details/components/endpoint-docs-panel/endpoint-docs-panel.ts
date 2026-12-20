import { JsonPipe, NgTemplateOutlet } from '@angular/common';
import { Component, computed, input, output } from '@angular/core';
import { ApiEndpointDto } from '../../../market-place/models/marketplace.models';
import {
  hasValue,
  lookupIgnoreCase,
  schemaRows,
  showValue,
} from '../../../market-place/models/endpoint.schema.util';

@Component({
  selector: 'app-endpoint-docs-panel',
  standalone: true,
  imports: [JsonPipe, NgTemplateOutlet],
  template: `
    <aside class="docs-panel">
      <button type="button" class="panel-head" [attr.aria-expanded]="!collapsed()"
              [attr.aria-label]="collapsed() ? 'Show endpoint documentation' : 'Hide endpoint documentation'"
              (click)="toggle.emit()">
        Endpoint documentation
        <span aria-hidden="true">{{ collapsed() ? '+' : '−' }}</span>
      </button>
      @if (!collapsed()) {
        <div class="docs-body">
          @if (endpoint(); as ep) {

            <div class="ep-top">
              <div class="ep-title">
                <span class="method" [attr.data-method]="ep.httpMethod.toUpperCase()">
                  {{ ep.httpMethod.toUpperCase() }}
                </span>
                <span class="ep-path">{{ ep.path }}</span>
              </div>
            </div>

            <!-- ============ Path parameters ============ -->
            <details class="doc-section" [open]="pathParams().length > 0">
              <summary>Path parameters <span class="n">{{ pathParams().length }}</span></summary>

              @for (item of pathParams(); track item.param.name) {
                <div class="field-row">
                  <div class="field-info">
                    <div>
                      <span class="field-name">{{ item.param.name }}</span>
                      <span class="field-type">{{ item.param.type }}</span>
                    </div>

                    @if (item.param.description) {
                      <p class="field-desc">{{ item.param.description }}</p>
                    }

                    @if (item.param.enumValue?.length) {
                      <div class="enum-values">
                        <span class="field-desc">Allowed:</span>
                        @for (value of item.param.enumValue ?? []; track $index) {
                          <span class="chip">{{ value | json }}</span>
                        }
                      </div>
                    }

                    @if (has(item.example)) {
                      <p class="field-desc">Example <code>{{ show(item.example) }}</code></p>
                    }
                  </div>

                  <span class="badge req">Required</span>
                </div>
              } @empty {
                <p class="muted">No path parameters.</p>
              }
            </details>

            <!-- ============ Query parameters ============ -->
            <details class="doc-section" [open]="queryParams().length > 0">
              <summary>Query parameters <span class="n">{{ queryParams().length }}</span></summary>

              @for (item of queryParams(); track item.param.name) {
                <div class="field-row">
                  <div class="field-info">
                    <div>
                      <span class="field-name">{{ item.param.name }}</span>
                      <span class="field-type">{{ item.param.type }}</span>
                    </div>

                    @if (item.param.description) {
                      <p class="field-desc">{{ item.param.description }}</p>
                    }

                    @if (item.param.enumValue?.length) {
                      <div class="enum-values">
                        <span class="field-desc">Allowed:</span>
                        @for (value of item.param.enumValue ?? []; track $index) {
                          <span class="chip">{{ value | json }}</span>
                        }
                      </div>
                    }

                    @if (has(item.param.defaultValue)) {
                      <p class="field-desc">Default <code>{{ show(item.param.defaultValue) }}</code></p>
                    }

                    @if (has(item.example)) {
                      <p class="field-desc">Example <code>{{ show(item.example) }}</code></p>
                    }
                  </div>

                  @if (item.param.required) {
                    <span class="badge req">Required</span>
                  } @else {
                    <span class="badge opt">Optional</span>
                  }
                </div>
              } @empty {
                <p class="muted">No query parameters.</p>
              }
            </details>

            <!-- ============ Request headers ============ -->
            <details class="doc-section" [open]="headers().length > 0">
              <summary>Request headers <span class="n">{{ headers().length }}</span></summary>

              @for (item of headers(); track item.header.name) {
                <div class="field-row">
                  <div class="field-info">
                    <span class="field-name">{{ item.header.name }}</span>

                    @if (item.header.description) {
                      <p class="field-desc">{{ item.header.description }}</p>
                    }

                    @if (has(item.example)) {
                      <p class="field-desc">Example <code>{{ show(item.example) }}</code></p>
                    }
                  </div>

                  @if (item.header.required) {
                    <span class="badge req">Required</span>
                  } @else {
                    <span class="badge opt">Optional</span>
                  }
                </div>
              } @empty {
                <p class="muted">No custom request headers.</p>
              }
            </details>

            <!-- ============ Request body ============ -->
            <details class="doc-section" [open]="!!requestBody() && requestBody()?.type !== 'NONE'">
              <summary>Request body</summary>

              @if (requestBody(); as body) {
                @if (body.type === 'NONE') {
                  <p class="muted">This endpoint has no request body.</p>
                } @else {
                  <div class="field-row">
                    <div class="field-info">
                      <span class="body-type">{{ body.type }}</span>

                      @if (body.contentType) {
                        <p class="content-type">{{ body.contentType }}</p>
                      }
                      @if (body.description) {
                        <p class="field-desc">{{ body.description }}</p>
                      }
                    </div>

                    @if (body.required) {
                      <span class="badge req">Required</span>
                    } @else {
                      <span class="badge opt">Optional</span>
                    }
                  </div>

                  @if (body.type === 'JSON') {
                    <h6>Schema</h6>
                    <ng-container [ngTemplateOutlet]="schemaTable" [ngTemplateOutletContext]="{ rows: requestRows() }" />
                  }

                  @if (has(requestExample())) {
                    <h6>Example</h6>
                    @if (body.type === 'TEXT') {
                      <pre class="example">{{ show(requestExample()) }}</pre>
                    } @else {
                      <pre class="example">{{ requestExample() | json }}</pre>
                    }
                  }
                }
              } @else {
                <p class="muted">No request body documented.</p>
              }
            </details>

            <!-- ============ Responses ============ -->
            <div class="responses-title">Responses <span class="n">{{ responses().length }}</span></div>

            @for (item of responses(); track item.response.status) {
              <details class="response-card" [open]="$first">

                <summary>
                  <span
                    class="status-code"
                    [class.informational]="item.response.status >= 100 && item.response.status < 200"
                    [class.success]="item.response.status >= 200 && item.response.status < 300"
                    [class.redirect]="item.response.status >= 300 && item.response.status < 400"
                    [class.error]="item.response.status >= 400"
                  >
                    {{ item.response.status }}
                  </span>
                  <span class="response-description">{{ item.response.description }}</span>
                </summary>

                <div class="response-inner">

                  <h6>Headers</h6>
                  @for (h of item.headers; track h.header.name) {
                    <div class="field-row">
                      <div class="field-info">
                        <span class="field-name">{{ h.header.name }}</span>
                        @if (h.header.description) {
                          <p class="field-desc">{{ h.header.description }}</p>
                        }
                        @if (has(h.example)) {
                          <p class="field-desc">Example <code>{{ show(h.example) }}</code></p>
                        }
                      </div>
                    </div>
                  } @empty {
                    <p class="muted">No response headers documented.</p>
                  }

                  <h6>Body</h6>
                  @if (item.response.body; as body) {
                    @if (body.type === 'NONE') {
                      <p class="muted">No response body.</p>
                    } @else {
                      <span class="body-type">{{ body.type }}</span>

                      @if (body.contentType) {
                        <p class="content-type">{{ body.contentType }}</p>
                      }
                      @if (body.description) {
                        <p class="field-desc">{{ body.description }}</p>
                      }

                      @if (body.type === 'JSON') {
                        <h6>Schema</h6>
                        <ng-container [ngTemplateOutlet]="schemaTable" [ngTemplateOutletContext]="{ rows: item.rows }" />
                      }

                      @if (has(item.example)) {
                        <h6>Example</h6>
                        @if (body.type === 'TEXT') {
                          <pre class="example">{{ show(item.example) }}</pre>
                        } @else {
                          <pre class="example">{{ item.example | json }}</pre>
                        }
                      }
                    }
                  } @else {
                    <p class="muted">No response body documented.</p>
                  }

                </div>
              </details>
            } @empty {
              <p class="muted">No responses documented.</p>
            }

          } @else {
            <p class="muted pad">Select an endpoint to view its documentation.</p>
          }

        </div>
      }
    </aside>

    <!-- Readable table for a body schema -->
    <ng-template #schemaTable let-rows="rows">
      @for (row of rows; track $index) {
        <div class="schema-row" [style.padding-left.px]="row.depth * 14">
          <div class="field-info">
            <div>
              <span class="field-name">{{ row.name }}</span>
              <span class="field-type">{{ row.type }}</span>
              @if (row.format) {
                <span class="field-type">({{ row.format }})</span>
              }
            </div>

            @if (row.description) {
              <p class="field-desc">{{ row.description }}</p>
            }

            @if (row.allowed) {
              <div class="enum-values">
                @for (value of row.allowed; track $index) {
                  <span class="chip">{{ value | json }}</span>
                }
              </div>
            }
          </div>

          @if (!row.isRoot) {
            @if (row.required) {
              <span class="badge req">Required</span>
            } @else {
              <span class="badge opt">Optional</span>
            }
          }
        </div>
      } @empty {
        <p class="muted">No schema provided.</p>
      }
    </ng-template>
  `,
  host: { '[class.folded]': 'collapsed()' },
  styleUrls: ['../../method.css', './endpoint-docs-panel.css'],
})
export class EndpointDocsPanelComponent {

  readonly endpoint = input<ApiEndpointDto | null>(null);
  /** When true only the documentation header is shown. The page owns this value. */
  readonly collapsed = input(false);
  /** The user pressed the hide / show button. */
  readonly toggle = output<void>();

  // template helpers
  readonly has = hasValue;
  readonly show = showValue;

  private readonly schema = computed(() => this.endpoint()?.ioSchema ?? null);
  private readonly inputs = computed(() => this.endpoint()?.dummyInputData ?? null);

  /** Each path parameter together with its example from dummyInputData.pathParams */
  readonly pathParams = computed(() =>
    (this.schema()?.pathParams ?? []).map((param) => ({
      param,
      example: this.inputs()?.pathParams?.[param.name],
    })),
  );

  readonly queryParams = computed(() =>
    (this.schema()?.queryParams ?? []).map((param) => ({
      param,
      example: this.inputs()?.queryParams?.[param.name],
    })),
  );

  readonly headers = computed(() =>
    (this.schema()?.headers ?? []).map((header) => ({
      header,
      example: lookupIgnoreCase(this.inputs()?.headers, header.name),
    })),
  );

  readonly requestBody = computed(() => this.schema()?.body ?? null);
  readonly requestRows = computed(() => schemaRows(this.requestBody()?.schema));
  readonly requestExample = computed(() => this.inputs()?.body);

  /** Each response together with its examples from dummyOutputData[status] */
  readonly responses = computed(() =>
    (this.schema()?.responses ?? []).map((response) => {
      const example = this.endpoint()?.dummyOutputData?.[String(response.status)];
      return {
        response,
        rows: schemaRows(response.body?.schema),
        example: example?.body,
        headers: (response.headers ?? []).map((header) => ({
          header,
          example: lookupIgnoreCase(example?.headers, header.name),
        })),
      };
    }),
  );
}