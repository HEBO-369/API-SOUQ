import { BountyStatus } from '../../bounty/models/bounty.model';

export interface AdminBounty {
  id: number;
  title: string;
  requirements: string;
  rewardAmount: number;
  buyerId: number | null;
  buyerUsername: string | null;
  status: BountyStatus;
  rejectionReason: string | null;
  createdAt: string;
  updatedAt: string;
}
