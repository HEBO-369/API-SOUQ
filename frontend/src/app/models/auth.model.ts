// export type Role = "USER" | "ADMIN";
export type Role = 'USER' | 'NORMAL_ADMIN' | 'SUPER_ADMIN';

export interface LoginRequest{
  email:string;
  password:string;
}

export interface SignupRequest{
  username:string;
  email:string;
  password:string;
  firstName:string | undefined;
  lastName:string | undefined;
  registerAsSeller:boolean;
}

export interface AuthResponse {
  token:string;
  email:string;
  role:Role;
  hasBuyerProfile:boolean;
  hasSellerProfile:boolean;
}

export interface Session{
  email:string;
  role:Role;
  hasBuyerProfile?:boolean;
  hasSellerProfile?:boolean;
}
