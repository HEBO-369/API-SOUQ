export type AdminLevel = 'SUPER_ADMIN' | 'NORMAL_ADMIN';
export interface CreateAdminRequest {
  email: string;
  password: string;
  firstName: string;
  lastName: string;
  adminLevel: AdminLevel;
}