export type BountyStatus = 'open' | 'in_review' | 'completed';

export interface Bounty {
  id: number;
  title: string;
  requirements: string;
  rewardAmount: number;
  status: BountyStatus;
  submissionsCount: number;
  createdAt: string;  
}
