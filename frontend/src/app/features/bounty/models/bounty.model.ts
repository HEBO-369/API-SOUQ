export type BountyStatus =
  | 'OPEN'
  | 'IN_REVIEW'
  | 'FULFILLED'
  | 'CLOSED';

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
