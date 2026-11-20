export type AuthenticationProvider = 'EXTERNAL' | 'LOCAL';

export interface User {
  id: number;
  email: string;
  auth0UserId: string;
  firstName: string | null;
  lastName: string | null;
  emailVerified: boolean;
  authenticationProvider: AuthenticationProvider;
  createdAt: string; // ISO date string from LocalDateTime
  updatedAt: string;
  username:string;
}