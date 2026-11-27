export type AuthenticationProvider = 'EXTERNAL' | 'LOCAL';

export interface User {
  id: number;
  email: string;
  auth0UserId: string | null;
  firstName: string | null;
  lastName: string | null;
  emailVerified: boolean | null;
  authenticationProvider: AuthenticationProvider;
  createdAt: string; // ISO date string from LocalDateTime
  updatedAt: string | null;
  username:string;
}