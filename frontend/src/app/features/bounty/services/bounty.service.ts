import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, of } from 'rxjs';
import { delay } from 'rxjs/operators';
import { Bounty, BountyStatus } from '../models/bounty.model';

// ENDPOINT: GET /api/bounties?status=<OPEN|IN_REVIEW|FULFILLED|CLOSED>  (status optional)
const ENDPOINT = '/api/bounties';

// MOCK-START: delete this block when the real endpoint works
const ago = (days: number): string =>
  new Date(Date.now() - days * 24 * 60 * 60 * 1000).toISOString();

const MOCK_BOUNTIES: Bounty[] = [
  {
    id: 1,
    title: 'Handwritten Arabic text to text, as an API.',
    requirements:
      'Accept a high-resolution image containing handwritten Arabic text and return editable UTF-8 text.\nThe API should handle connected letters, mixed Arabic and numeric values, and document-quality scans.\nResponses should include the detected text and a confidence score.',
    rewardAmount: 3000,
    status: 'OPEN',
    createdAt: ago(1),
    submissionsCount: 2,
    buyerUsername: 'doc-desk',
  },
  {
    id: 2,
    title: 'Egyptian addresses to map coordinates.',
    requirements:
      'Convert informal Egyptian addresses and landmarks into latitude and longitude coordinates.\nInput should support Arabic and English, including governorate, district, street, and nearby landmark fields.\nReturn normalized address components and a confidence value.',
    rewardAmount: 1800,
    status: 'IN_REVIEW',
    createdAt: ago(4),
    submissionsCount: 1,
    buyerUsername: 'cairo-maps',
  },
  {
    id: 3,
    title: 'Detect profanity in Franco-Arab chat messages.',
    requirements:
      'Analyze short Franco-Arab chat messages and detect insults or profane expressions written with Latin characters and mixed Arabic digits.\nThe response should identify the matched category and a severity score.\nAccount for spelling variations, obfuscated words, emojis, and repeated characters.',
    rewardAmount: 2200,
    status: 'OPEN',
    createdAt: ago(7),
    submissionsCount: 0,
    buyerUsername: 'community-safe',
  },
  {
    id: 4,
    title: 'Egyptian national ID card data extraction.',
    requirements:
      'Extract printed identity fields from an Egyptian national ID card image or PDF.\nReturn the full name, national ID number, address, and date of birth when confidently recognized.\nThe service must reject blurry or partially visible documents and describe validation issues.',
    rewardAmount: 2500,
    status: 'OPEN',
    createdAt: ago(10),
    submissionsCount: 1,
    buyerUsername: 'verify-eg',
  },
  {
    id: 5,
    title: 'Extract tables from scanned Arabic invoices.',
    requirements:
      'Process a scanned or photographed Arabic invoice and return structured line items.\nEach result should include item name, quantity, unit price, tax, discount, and total.\nPreserve the original order and support invoices with stamps, handwriting, borders, and multiple tables.',
    rewardAmount: 1500,
    status: 'IN_REVIEW',
    createdAt: ago(14),
    submissionsCount: 1,
    buyerUsername: 'invoice-flow',
  },
  {
    id: 6,
    title: 'Arabic text diacritization (tashkeel).',
    requirements:
      'Add standard Arabic diacritics to modern standard Arabic and Egyptian text passed as plain UTF-8.\nThe API should preserve punctuation and paragraph structure.\nHandle names, numbers, and common domain abbreviations without producing unreliable output.',
    rewardAmount: 1200,
    status: 'OPEN',
    createdAt: ago(21),
    submissionsCount: 0,
    buyerUsername: 'read-ar',
  },
  {
    id: 7,
    title: 'Product photo background removal.',
    requirements:
      'Return a transparent PNG for a single product photo supplied by URL or multipart upload.\nKeep small details such as handles, strings, reflective surfaces, and transparent packaging.\nReturn the processed dimensions and a suggested image quality score.',
    rewardAmount: 900,
    status: 'FULFILLED',
    createdAt: ago(30),
    submissionsCount: 2,
    buyerUsername: 'souq-studio',
  },
  {
    id: 8,
    title: 'Egyptian Arabic speech to text (short clips).',
    requirements:
      'Transcribe short Egyptian Arabic audio clips from customer calls and voice notes.\nSupport common accents, background noise, speaker changes, code-switching, and timestamps for each phrase.\nThe response should include transcript text and a confidence estimate.',
    rewardAmount: 4000,
    status: 'OPEN',
    createdAt: ago(45),
    submissionsCount: 0,
    buyerUsername: 'call-insights',
  },
  {
    id: 9,
    title: 'Black-market vs bank EGP rate comparison feed.',
    requirements:
      'Publish a machine-readable comparison of bank and market Egyptian pound exchange rates.\nThe feed should include source name, buy rate, sell rate, currency, fetch time, and data freshness.\nInclude USD as the initial supported pair and document when a source is unavailable.',
    rewardAmount: 700,
    status: 'CLOSED',
    createdAt: ago(60),
    submissionsCount: 0,
    buyerUsername: 'egp-watch',
  },
];
// MOCK-END

@Injectable({
  providedIn: 'root',
})
export class BountyService {
  private readonly http = inject(HttpClient);

  getBounties(status?: BountyStatus): Observable<Bounty[]> {
    let params = new HttpParams();
    if (status) params = params.set('status', status);

    // MOCK-SWITCH: replace this line with the real HTTP call
    // (this.http.get<Bounty[]>(ENDPOINT, { params })) and delete the MOCK block above
    const mockResult = status
      ? MOCK_BOUNTIES.filter((bounty) => bounty.status === status)
      : MOCK_BOUNTIES;

    // Real HTTP call: this.http.get<Bounty[]>(ENDPOINT, { params });
    return of(mockResult).pipe(delay(400));
  }
}
