import { AbstractControl, ValidationErrors } from '@angular/forms';

const RESERVED_SLUGS = ['admin', 'api', 'login', 'register'];
const SLUG_REGEX = /^[a-z0-9]+(?:-[a-z0-9]+)*$/;

export function slugValidator(c: AbstractControl): ValidationErrors | null {
  const v = (c.value ?? '') as string;
  if (!v) return null; // "required" handles empty
  if (v.length < 3) return { slugMin: true };
  if (v.length > 40) return { slugMax: true };
  if (RESERVED_SLUGS.includes(v)) return { slugReserved: true };
  if (!SLUG_REGEX.test(v)) return { slugPattern: true };
  return null;
}

/** Syntax rules only (https, no query/userinfo/fragment). IP checks stay on the server. */
export function baseUrlValidator(c: AbstractControl): ValidationErrors | null {
  const v = ((c.value ?? '') as string).trim();
  if (!v) return null;
  let url: URL;
  try {
    url = new URL(v);
  } catch {
    return { urlInvalid: true };
  }
  if (url.protocol !== 'https:') return { urlHttps: true };
  if (url.search || v.includes('?')) return { urlQuery: true };
  if (url.username || url.password) return { urlUserInfo: true };
  if (url.hash || v.includes('#')) return { urlFragment: true };
  return null;
}