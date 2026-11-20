export type BountyStatus =
  | 'OPEN'
  | 'IN_REVIEW'
  | 'FULFILLED'
  | 'CLOSED';

export type BuyerBountyStatus =
  | BountyStatus
  | 'PENDING'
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
  fieldErrors?: Partial<Record<'title' | 'requirements' | 'rewardAmount', string>>;
  status?: number;
}

export interface BountySubmissionFormData {
  codePayload: string;
}

export interface BountySubmissionResponse {
  id: number;
  bountyId: number;
  codePayload: string;
  status: 'PENDING' | 'APPROVED' | 'REJECTED';
  submissionDate: string;
  updatedAt: string;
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
