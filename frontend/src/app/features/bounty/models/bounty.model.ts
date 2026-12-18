export type BountyStatus =
  | 'OPEN'
  | 'IN_REVIEW'
  | 'FULFILLED'
  | 'CLOSED';

export type BuyerBountyStatus =
  | BountyStatus
  | 'PENDING'
  | 'REJECTED';

export type BountySubmissionStatus =
  | 'PENDING'
  | 'ACCEPTED'
  | 'REJECTED';

export interface Bounty {
  id: number;
  title: string;
  requirements: string;
  rewardAmount: number;
  status: BountyStatus;
  createdAt: string;
  submissionsCount: number;
  buyerUsername: string;
  buyerId?: number;
}

export interface BountyFormData {
  title: string;
  requirements: string;
  rewardAmount: number;
}

export interface BuyerBounty {
  id: number;
  title: string;
  requirements: string;
  rewardAmount: number;
  status: BuyerBountyStatus;
  createdAt: string;
  updatedAt: string;
  submissionsCount: number;
  editable: boolean;
}

export interface BountyApiError {
  message: string;
  fieldErrors?: Partial<Record<'title' | 'requirements' | 'rewardAmount' | 'apiId' | 'codePayload', string>>;
  status?: number;
}

export interface BountySubmissionFormData {
  apiId: number;
  codePayload?: string | null;
}

export interface SubmittedApiSummary {
  id: number;
  title: string;
  slug: string;
  shortDescription?: string | null;
  status?: string | null;
  thumbnailUrl?: string | null;
}

export interface BountySubmissionResponse {
  id: number;
  bountyId: number;
  sellerId: number;
  sellerUsername: string;
  sellerName?: string | null;
  apiId: number | null;
  api: SubmittedApiSummary | null;
  codePayload: string | null;
  status: BountySubmissionStatus;
  submissionDate: string;
  updatedAt: string;
}

export const BOUNTY_STATUS_LABELS: Record<BountyStatus, string> = {
  OPEN: 'Open',
  IN_REVIEW: 'In review',
  FULFILLED: 'Fulfilled',
  CLOSED: 'Closed',
};

export function parseRequirementSections(
  requirements: string,
): { title: string; text: string }[] {
  const inputIndex = requirements.search(/\bInput:\s*/);
  const outputIndex = requirements.search(/\bOutput:\s*/);

  if (inputIndex < 0 && outputIndex < 0) {
    return [{ title: '', text: requirements }];
  }

  const sections: { title: string; text: string }[] = [];
  const firstIndex = inputIndex >= 0 ? inputIndex : outputIndex;
  const intro = requirements.slice(0, firstIndex).trim();
  if (intro) sections.push({ title: '', text: intro });

  if (inputIndex >= 0) {
    const end = outputIndex > inputIndex ? outputIndex : requirements.length;
    sections.push({
      title: 'Input',
      text: requirements.slice(inputIndex + 'Input:'.length, end).trim(),
    });
  }

  if (outputIndex >= 0) {
    sections.push({
      title: 'Output',
      text: requirements.slice(outputIndex + 'Output:'.length).trim(),
    });
  }

  return sections;
}

export const BOUNTY_VALIDATION = {
  titleMin: 5,
  titleMax: 255,
  requirementsMin: 20,
  requirementsMax: 5000,
  rewardMin: 1,
  rewardMax: 1000000,
  rewardDecimalPlaces: 2,
} as const;
