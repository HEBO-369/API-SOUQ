export type UserRole = 'buyer' | 'seller' | 'admin';

export interface CurrentUser {
  id: number;
  username: string;
  firstName: string;
  lastName: string;
  role: UserRole;
  hasBuyerProfile: boolean;
  hasSellerProfile: boolean;
}