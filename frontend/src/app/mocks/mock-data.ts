import { ApiSummary, Bounty, Category   } from '../models';
import { CurrentUser } from '../models/user';

export const MOCK_CATEGORIES: Category[] = [
  { id: 1, name: 'OCR', type: 'use_case' },
  { id: 2, name: 'Currency', type: 'use_case' },
  { id: 3, name: 'Text analysis', type: 'use_case' },
  { id: 4, name: 'Maps', type: 'use_case' },
  { id: 5, name: 'Documents', type: 'use_case' },
  { id: 6, name: 'Images', type: 'use_case' },
  { id: 7, name: 'AI models', type: 'use_case' },
];

const cat = (...ids: number[]) => MOCK_CATEGORIES.filter(c => ids.includes(c.id));

export const MOCK_API_SUMMARIES: ApiSummary[] = [
  {
    id: 1, slug: 'receipt-ocr', title: 'Receipt OCR',
    description: 'Turn a photo of a receipt into vendor, date and total.',
    hostingType: 'HOSTED', thumbnailUrl: null,
    languages: ['Python'], categories: cat(1, 5), startingPrice: 9.99,
  },
  {
    id: 2, slug: 'egp-rates', title: 'EGP rates',
    description: 'Black-market and bank rates side by side, refreshed every hour.',
    hostingType: 'EXTERNAL', thumbnailUrl: null,
    languages: ['Node.js'], categories: cat(2), startingPrice: 2.99,
  },
  {
    id: 3, slug: 'arabic-sentiment', title: 'Arabic sentiment',
    description: 'Reads Egyptian dialect and scores a review from negative to positive.',
    hostingType: 'HOSTED', thumbnailUrl: null,
    languages: ['Python'], categories: cat(3, 7), startingPrice: 19.99,
  },
  {
    id: 4, slug: 'pdf-to-text', title: 'PDF to text',
    description: 'Extracts clean text and tables from scanned or digital PDFs.',
    hostingType: 'HOSTED', thumbnailUrl: null,
    languages: ['Java'], categories: cat(5), startingPrice: 4.99,
  },
];

export const MOCK_BOUNTIES: Bounty[] = [
  { id: 1, title: 'Handwritten Arabic to text, as an API.', requirements: '', rewardAmount: 250, status: 'OPEN', submissionsCount: 2, createdAt: '2026-11-10T09:00:00Z' },
  { id: 2, title: 'Egyptian addresses to map coordinates.', requirements: '', rewardAmount: 50, status: 'IN_REVIEW', submissionsCount: 1, createdAt: '2026-11-12T09:00:00Z' },
  { id: 3, title: 'Detect profanity in Franco-Arab chat messages.', requirements: '', rewardAmount: 150, status: 'OPEN', submissionsCount: 0, createdAt: '2026-11-15T09:00:00Z' },
];
export const MOCK_IS_LOGGED_IN = true;
export const MOCK_CURRENT_USER: CurrentUser = {
  id: 1,
  username: 'mohamed3li',
  firstName: 'Mohamed',
  lastName: 'Ali',
  role: 'buyer',
  hasBuyerProfile: true,
  hasSellerProfile: false,
};