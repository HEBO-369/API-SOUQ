const DATE_TIME = /^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}(:\d{2}(\.\d+)?)?(Z|[+-]\d{2}:\d{2})?$/;
const DATE = /^\d{4}-\d{2}-\d{2}$/;
const EMAIL = /^[^@\s]+@[^@\s]+\.[^@\s]+$/;
const UUID = /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i;

/**
 * Builds a schema from an example value, using only the keywords the backend allows:
 * type, properties, required, items, format.
 */
// eslint-disable-next-line @typescript-eslint/no-explicit-any
export function schemaFromExample(value: unknown): any {
  console.log(value);
  if (Array.isArray(value)) {
    return { type: 'array', items: value.length ? schemaFromExample(value[0]) : { type: 'string' } };
  }
  if (value !== null && typeof value === 'object') {
    const obj = value as Record<string, unknown>;
    const keys = Object.keys(obj);
    // eslint-disable-next-line @typescript-eslint/no-explicit-any
    const properties: Record<string, any> = {};
    for (const k of keys) properties[k] = schemaFromExample(obj[k]);
    return keys.length ? { type: 'object', properties, required: keys } : { type: 'object', properties };
  }
  if (typeof value === 'boolean') return { type: 'boolean' };
  if (typeof value === 'number') return { type: Number.isInteger(value) ? 'integer' : 'number' };
  if (typeof value === 'string') {
    if (DATE_TIME.test(value)) return { type: 'string', format: 'date-time' };
    if (DATE.test(value)) return { type: 'string', format: 'date' };
    if (EMAIL.test(value)) return { type: 'string', format: 'email' };
    if (UUID.test(value)) return { type: 'string', format: 'uuid' };
  }
  return { type: 'string' };
}