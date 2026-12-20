
export type AdminLevel = 'SUPER_ADMIN' | 'NORMAL_ADMIN' | 'MODERATOR';
export type AdminStatus = 'ACTIVE' | 'NOT_ACTIVE';

export interface Admin {
  id: number;
  email: string;
  username:string;
  firstName: string;
  lastName: string;
  authenticationProvider?: string;
  adminLevel: AdminLevel;
  adminStatus: AdminStatus;
  createdAt: string;
  updatedAt?: string;
}