/**
 * The editor works on a "draft": plain strings and booleans that are easy to bind to inputs.
 * toDraft()  : backend endpoint  -> draft   (when the page loads)
 * toPayload(): draft -> backend endpoint    (when the user presses Save)
 *
 * All the JSON field names live in this one file and match the backend classes exactly
 * (IoSchema, ParamSpec, HeaderSpec, BodySpec, ResponseSpec), because the backend converts
 * ioSchema with an ObjectMapper and any unknown property would be an error.
 * No validation happens here: we only convert text into the right JSON types
 * (for example "5" -> 5 for an INTEGER) and leave every rule to the backend.
 */
// import { EndpointDto } from './endpoint.model';

import { EndpointDto } from "./EndpointModel";

// ParamSpec.type is validated against lower-case names (EndPointValidationConstants.ALLOWED_TYPES)
export const PARAM_TYPES = ['string', 'integer', 'number', 'boolean'];
export const BODY_TYPES = ['NONE', 'TEXT', 'JSON'];
export const TEXT_CONTENT_TYPES = ['text/plain', 'text/html', 'text/csv', 'application/xml', 'text/xml'];

/** Thrown when a JSON text area can't be parsed, so we can tell the user which one. */
export class DraftJsonError extends Error {}

// ---------------------------------------------------------------- draft types
export interface ParamDraft {
  name: string;
  type: string;
  required: boolean;
  description: string;
  enumText: string; // comma separated
  defaultText: string;
  example: string;
}
export interface HeaderDraft {
  name: string;
  required: boolean;
  description: string;
  example: string;
}
export interface ResponseHeaderDraft {
  name: string;
  description: string;
  example: string;
}
export interface BodyDraft {
  type: string;
  contentType: string;
  required: boolean;
  description: string;
  schemaText: string;
  exampleText: string;
  schemaMsg: string; // UI only, never sent
}
export interface ResponseDraft {
  status: string;
  description: string;
  headers: ResponseHeaderDraft[];
  body: BodyDraft;
}
export interface EndpointDraft {
  name: string;
  description: string;
  httpMethod: string;
  path: string;
  pathParams: ParamDraft[];
  queryParams: ParamDraft[];
  headers: HeaderDraft[];
  requestBody: BodyDraft;
  responses: ResponseDraft[];
}

// ---------------------------------------------------------------- factories
export const defaultContentType = (type: string): string =>
  type === 'JSON' ? 'application/json' : type === 'TEXT' ? 'text/plain' : '';

export const emptyParam = (): ParamDraft => ({
  name: '', type: 'string', required: false, description: '', enumText: '', defaultText: '', example: '',
});
export const emptyHeader = (): HeaderDraft => ({ name: '', required: false, description: '', example: '' });
export const emptyResponseHeader = (): ResponseHeaderDraft => ({ name: '', description: '', example: '' });
export const emptyBody = (): BodyDraft => ({
  type: 'NONE', contentType: '', required: false, description: '', schemaText: '', exampleText: '', schemaMsg: '',
});
export const emptyResponse = (): ResponseDraft => ({
  status: '200', description: '', headers: [], body: emptyBody(),
});

// ---------------------------------------------------------------- helpers
/** Text typed by the user -> the JSON type the backend expects. Unparseable text is sent as-is. */
function coerce(type: string, text: string): unknown {
  const t = text.trim();
  switch ((type ?? '').toUpperCase()) {
    case 'INTEGER':
    case 'NUMBER':
      return t !== '' && !isNaN(Number(t)) ? Number(t) : text;
    case 'BOOLEAN':
      return t.toLowerCase() === 'true' ? true : t.toLowerCase() === 'false' ? false : text;
    default:
      return text;
  }
}

function parseList(type: string, text: string): unknown[] {
  return text.split(',').map((s) => s.trim()).filter((s) => s !== '').map((s) => coerce(type, s));
}

// eslint-disable-next-line @typescript-eslint/no-explicit-any
function parseJson(text: string, where: string): any {
  try {
    return JSON.parse(text);
  } catch {
    throw new DraftJsonError(`${where} is not valid JSON.`);
  }
}

const str = (v: unknown): string =>
  v === null || v === undefined ? '' : typeof v === 'string' ? v : JSON.stringify(v);

const pretty = (v: unknown): string =>
  v === null || v === undefined ? '' : typeof v === 'string' ? v : JSON.stringify(v, null, 2);

/** Finds a key ignoring case (header names are compared in lower case). */
// eslint-disable-next-line @typescript-eslint/no-explicit-any
function ciGet(obj: any, key: string): unknown {
  if (!obj || typeof obj !== 'object') return undefined;
  const hit = Object.keys(obj).find((k) => k.toLowerCase() === (key ?? '').toLowerCase());
  return hit === undefined ? undefined : obj[hit];
}

// ---------------------------------------------------------------- backend -> draft
// eslint-disable-next-line @typescript-eslint/no-explicit-any
function paramToDraft(p: any, examples: any): ParamDraft {
  return {
    name: p?.name ?? '',
    type: (p?.type ?? 'string').toString().toLowerCase(),
    required: !!p?.required,
    description: p?.description ?? '',
    enumText: (p?.enumValue ?? []).map(str).join(', '),
    defaultText: str(p?.defaultValue),
    example: str(examples?.[p?.name]),
  };
}

// eslint-disable-next-line @typescript-eslint/no-explicit-any
function bodyToDraft(b: any, example: any): BodyDraft {
  const type = (b?.type ?? 'NONE').toString().toUpperCase();
  return {
    type,
    contentType: b?.contentType ?? defaultContentType(type),
    required: !!b?.required,
    description: b?.description ?? '',
    schemaText: b?.schema ? JSON.stringify(b.schema, null, 2) : '',
    exampleText: pretty(example),
    schemaMsg: '',
  };
}

export function toDraft(e: EndpointDto): EndpointDraft {
  const io = e.ioSchema ?? {};
  const input = e.dummyInputData ?? {};
  const output = e.dummyOutputData ?? {};
  return {
    name: e.name ?? '',
    description: e.description ?? '',
    httpMethod: e.httpMethod ?? 'GET',
    path: e.path ?? '',
    // eslint-disable-next-line @typescript-eslint/no-explicit-any
    pathParams: (io.pathParams ?? []).map((p: any) => paramToDraft(p, input.pathParams)),
    // eslint-disable-next-line @typescript-eslint/no-explicit-any
    queryParams: (io.queryParams ?? []).map((p: any) => paramToDraft(p, input.queryParams)),
    // eslint-disable-next-line @typescript-eslint/no-explicit-any
    headers: (io.headers ?? []).map((h: any) => ({
      name: h?.name ?? '',
      required: !!h?.required,
      description: h?.description ?? '',
      example: str(ciGet(input.headers, h?.name)),
    })),
    requestBody: bodyToDraft(io.body, input.body),
    // eslint-disable-next-line @typescript-eslint/no-explicit-any
    responses: (io.responses ?? []).map((r: any) => {
      const ex = output[String(r?.status)] ?? {};
      return {
        status: str(r?.status),
        description: r?.description ?? '',
        // eslint-disable-next-line @typescript-eslint/no-explicit-any
        headers: (r?.headers ?? []).map((h: any) => ({
          name: h?.name ?? '',
          description: h?.description ?? '',
          example: str(ciGet(ex.headers, h?.name)),
        })),
        body: bodyToDraft(r?.body, ex.body),
      };
    }),
  };
}

// ---------------------------------------------------------------- draft -> backend
// eslint-disable-next-line @typescript-eslint/no-explicit-any
function paramSpec(p: ParamDraft, isPath: boolean): any {
  // eslint-disable-next-line @typescript-eslint/no-explicit-any
  const spec: any = { name: p.name, type: p.type };
  // path params never send "required" (rule P6); query params always do
  if (!isPath) spec.required = p.required;
  if (p.description.trim()) spec.description = p.description;
  const values = parseList(p.type, p.enumText);
  if (values.length) spec.enumValue = values; // the backend field is ParamSpec.enumValue (singular)
  if (!isPath && p.defaultText.trim() !== '') spec.defaultValue = coerce(p.type, p.defaultText);
  return spec;
}

// eslint-disable-next-line @typescript-eslint/no-explicit-any
function bodySpec(b: BodyDraft, isRequest: boolean, where: string): any {
  if (b.type === 'NONE') return { type: 'NONE' };
  // eslint-disable-next-line @typescript-eslint/no-explicit-any
  const spec: any = { type: b.type, contentType: b.contentType || undefined };
  if (isRequest) spec.required = b.required;
  if (b.description.trim()) spec.description = b.description;
  if (b.type === 'JSON' && b.schemaText.trim()) spec.schema = parseJson(b.schemaText, `${where} schema`);
  return spec;
}

function bodyExample(b: BodyDraft, where: string): unknown {
  return b.type === 'JSON' ? parseJson(b.exampleText, `${where} example`) : b.exampleText;
}

const hasKeys = (o: object): boolean => Object.keys(o).length > 0;

export function toPayload(base: EndpointDto, d: EndpointDraft): EndpointDto {
  const ioSchema = {
    pathParams: d.pathParams.map((p) => paramSpec(p, true)),
    queryParams: d.queryParams.map((p) => paramSpec(p, false)),
    headers: d.headers.map((h) => ({
      name: h.name,
      required: h.required,
      ...(h.description.trim() ? { description: h.description } : {}),
    })),
    body: bodySpec(d.requestBody, true, 'The request body'),
    responses: d.responses.map((r, i) => ({
      status: coerce('INTEGER', r.status),
      description: r.description,
      headers: r.headers.map((h) => ({
        name: h.name,
        ...(h.description.trim() ? { description: h.description } : {}),
      })),
      body: bodySpec(r.body, false, `The body of response ${r.status || i + 1}`),
    })),
  };

  // ---- example request
  // eslint-disable-next-line @typescript-eslint/no-explicit-any
  const dummyInputData: any = {};
  // eslint-disable-next-line @typescript-eslint/no-explicit-any
  const pathExamples: any = {};
  d.pathParams.forEach((p) => { if (p.example.trim() !== '') pathExamples[p.name] = coerce(p.type, p.example); });
  if (hasKeys(pathExamples)) dummyInputData.pathParams = pathExamples;

  // eslint-disable-next-line @typescript-eslint/no-explicit-any
  const queryExamples: any = {};
  d.queryParams.forEach((p) => { if (p.example.trim() !== '') queryExamples[p.name] = coerce(p.type, p.example); });
  if (hasKeys(queryExamples)) dummyInputData.queryParams = queryExamples;

  // eslint-disable-next-line @typescript-eslint/no-explicit-any
  const headerExamples: any = {};
  d.headers.forEach((h) => { if (h.example !== '') headerExamples[h.name] = h.example; });
  if (hasKeys(headerExamples)) dummyInputData.headers = headerExamples;

  if (d.requestBody.type !== 'NONE' && d.requestBody.exampleText.trim() !== '') {
    dummyInputData.body = bodyExample(d.requestBody, 'The request body');
  }

  // ---- example responses, keyed by status
  // eslint-disable-next-line @typescript-eslint/no-explicit-any
  const dummyOutputData: any = {};
  d.responses.forEach((r, i) => {
    const key = r.status.trim();
    if (key === '') return;
    // eslint-disable-next-line @typescript-eslint/no-explicit-any
    const entry: any = {};
    // eslint-disable-next-line @typescript-eslint/no-explicit-any
    const headers: any = {};
    r.headers.forEach((h) => { if (h.name !== '' && h.example !== '') headers[h.name] = h.example; });
    if (hasKeys(headers)) entry.headers = headers;
    if (r.body.type !== 'NONE' && r.body.exampleText.trim() !== '') {
      entry.body = bodyExample(r.body, `The body of response ${key || i + 1}`);
    }
    // a response without body (204, 304...) still gets an empty example
    if (hasKeys(entry) || r.body.type === 'NONE') dummyOutputData[key] = entry;
  });

  return {
    ...base,
    name: d.name,
    description: d.description,
    httpMethod: d.httpMethod,
    path: d.path,
    ioSchema,
    dummyInputData,
    dummyOutputData,
  };
}