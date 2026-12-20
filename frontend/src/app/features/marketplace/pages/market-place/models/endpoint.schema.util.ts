import { JsonSchema, JsonValue } from "./marketplace.models";

/** One line of the readable schema table. */
export interface SchemaRow {
  name: string;
  type: string; // "string", "integer", "array of object" ...
  required: boolean;
  format: string | null;
  allowed: JsonValue[] | null;
  description: string | null;
  depth: number; // 0 = top level, 1 = inside an object or array, ...
  isRoot: boolean; // the "[ ]" row of an array body
}

const MAX_DEPTH = 8; // the backend allows 6, this is only a safety stop

function typeLabel(node: JsonSchema): string {
  if (node.type === 'array') return `array of ${node.items?.type ?? 'unknown'}`;
  return node.type ?? 'unknown';
}

function pushNode(rows: SchemaRow[], node: JsonSchema, name: string, required: boolean, depth: number, isRoot = false): void {
  rows.push({
    name,
    type: typeLabel(node),
    required,
    format: node.format ?? null,
    allowed: node.enum?.length ? node.enum : null,
    description: node.description ?? null,
    depth,
    isRoot,
  });
  if (depth < MAX_DEPTH) pushChildren(rows, node, depth + 1);
}

function pushChildren(rows: SchemaRow[], node: JsonSchema, depth: number): void {
  if (node.type === 'object' && node.properties) {
    const required = new Set(node.required ?? []);
    for (const [key, child] of Object.entries(node.properties)) {
      pushNode(rows, child, key, required.has(key), depth);
    }
  } else if (node.type === 'array' && node.items) {
    // the items of an array are described one level deeper than the array itself
    if (node.items.type === 'object') pushChildren(rows, node.items, depth);
    else if (node.items.type === 'array') pushNode(rows, node.items, '[ ]', false, depth, true);
  }
}

/** Turns a body schema into a flat list of rows that is easy to show as a table. */
export function schemaRows(schema: JsonSchema | null | undefined): SchemaRow[] {
  if (!schema || typeof schema !== 'object') return [];
  const rows: SchemaRow[] = [];
  if (schema.type === 'object') pushChildren(rows, schema, 0);
  else pushNode(rows, schema, '[ ]', false, 0, true);
  return rows;
}

/** Finds a key ignoring upper/lower case (the backend compares header names in lower case). */
export function lookupIgnoreCase<T>(obj: Record<string, T> | null | undefined, key: string): T | undefined {
  if (!obj) return undefined;
  const hit = Object.keys(obj).find((k) => k.toLowerCase() === key.toLowerCase());
  return hit === undefined ? undefined : obj[hit];
}

/** Text for showing any example value: strings as they are, everything else as JSON. */
export function showValue(value: unknown): string {
  return typeof value === 'string' ? value : JSON.stringify(value);
}

export const hasValue = (v: unknown): boolean => v !== undefined && v !== null;