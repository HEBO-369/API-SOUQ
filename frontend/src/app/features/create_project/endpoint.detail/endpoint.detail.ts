import { Component, inject, signal } from '@angular/core';
import { NgTemplateOutlet } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { PARAM_TYPES, BODY_TYPES, TEXT_CONTENT_TYPES, emptyParam, emptyHeader, emptyResponseHeader, emptyResponse, EndpointDraft, toDraft, toPayload, DraftJsonError, BodyDraft, defaultContentType } from '../DraftJsonError';
import { HTTP_METHODS, EndpointDto } from '../EndpointModel';
import { EndpointService } from '../EndpointService ';
import { extractError, extractErrors } from '../ErrorUtil';
import { schemaFromExample } from '../SchemaUtil';


@Component({
  selector: 'app-endpoint-detail',
  standalone: true,
  imports: [FormsModule, RouterLink, NgTemplateOutlet],
  templateUrl: './endpoint.detail.html',
  styleUrl: './endpoint.detail.css',
})
export class EndpointDetail {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly service = inject(EndpointService);

  /** /projects/:id/endpoints/:endpointId */
  readonly projectId = Number(this.route.parent?.snapshot.paramMap.get('id'));
  readonly endpointId = Number(this.route.snapshot.paramMap.get('endpointId'));

  // lists used by the dropdowns
  readonly methods = HTTP_METHODS;
  readonly paramTypes = PARAM_TYPES;
  readonly bodyTypes = BODY_TYPES;
  readonly textContentTypes = TEXT_CONTENT_TYPES;
  readonly pathPlaceholder = '/cities/{cityId}/weather';

  // factories used by the "Add ..." buttons in the template
  readonly newParam = emptyParam;
  readonly newHeader = emptyHeader;
  readonly newResponseHeader = emptyResponseHeader;
  readonly newResponse = emptyResponse;

  readonly loading = signal(true);
  readonly loadError = signal<string | null>(null);
  /** The endpoint as the server has it. */
  readonly dto = signal<EndpointDto | null>(null);
  /** What the user is editing. The inputs change this object directly. */
  readonly draft = signal<EndpointDraft | null>(null);

  readonly saving = signal(false);
  readonly saved = signal(false);
  readonly saveErrors = signal<string[]>([]);

  readonly deleteAsked = signal(false);
  readonly deleting = signal(false);

  constructor() {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.loadError.set(null);
    this.service.getCertainEndpoint(this.projectId, this.endpointId).subscribe({
      next: (dto) => {
        this.dto.set(dto);
        this.draft.set(toDraft(dto));
        this.loading.set(false);
      },
      error: (e: HttpErrorResponse) => {
        this.loadError.set(extractError(e, 'Could not load this endpoint.'));
        this.loading.set(false);
      },
    });
  }

  // ---------- save / discard ----------
  save(): void {
    const base = this.dto();
    const d = this.draft();
    if (!base || !d) return;

    let payload: EndpointDto;
    try {
      payload = toPayload(base, d);
    } catch (e) {
      if (e instanceof DraftJsonError) {
        this.saveErrors.set([e.message]);
        return;
      }
      throw e;
    }

    this.saving.set(true);
    this.saved.set(false);
    this.saveErrors.set([]);
    this.service.updateEndpoint(payload).subscribe({
      next: (updated) => {
        // keep what we sent, and take over every non-empty field the server returns
        const merged: EndpointDto = { ...payload };
        for (const [k, v] of Object.entries(updated ?? {})) {
          if (v !== null && v !== undefined) (merged as unknown as Record<string, unknown>)[k] = v;
        }
        this.dto.set(merged);
        this.draft.set(toDraft(merged));
        this.saving.set(false);
        this.saved.set(true);
      },
      error: (e: HttpErrorResponse) => {
        this.saving.set(false);
        this.saveErrors.set(extractErrors(e, 'Could not save your changes.'));
      },
    });
  }

  discard(): void {
    const base = this.dto();
    if (!base) return;
    this.draft.set(toDraft(base));
    this.saveErrors.set([]);
    this.saved.set(false);
  }

  // ---------- delete (two steps) ----------
  askDelete(): void {
    this.deleteAsked.set(true);
  }
  cancelDelete(): void {
    this.deleteAsked.set(false);
  }
  confirmDelete(): void {
    this.deleting.set(true);
    this.service.deleteEndpoint(this.endpointId).subscribe({
      next: () => this.router.navigate(['/projects', this.projectId, 'endpoints']),
      error: (e: HttpErrorResponse) => {
        this.deleting.set(false);
        this.deleteAsked.set(false);
        this.saveErrors.set(extractErrors(e, 'Could not delete this endpoint.'));
      },
    });
  }

  // ---------- editor helpers ----------
  removeAt(list: unknown[], index: number): void {
    list.splice(index, 1);
    this.saved.set(false);
  }

  /** Adds a path parameter for every {name} in the path that does not have one yet. */
  addPathParamsFromPath(d: EndpointDraft): void {
    const names = [...d.path.matchAll(/\{([^}/]+)\}/g)].map((m) => m[1]);
    for (const name of names) {
      if (!d.pathParams.some((p) => p.name === name)) d.pathParams.push({ ...emptyParam(), name });
    }
  }

  setBodyType(b: BodyDraft, type: string): void {
    b.type = type;
    b.contentType = defaultContentType(type);
    b.schemaMsg = '';
  }

  /** Reads the example JSON and fills the schema box from it. */
  buildSchema(b: BodyDraft): void {
    try {
      b.schemaText = JSON.stringify(schemaFromExample(JSON.parse(b.exampleText)), null, 2);
      b.schemaMsg = '';
    } catch {
      b.schemaMsg = 'Write a valid JSON example first.';
    }
  }

  methodClass(m: string | null | undefined): string {
    return 'm-' + (m ?? '').toLowerCase();
  }
}