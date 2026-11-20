export type Role = "USER" | "ADMIN";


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
}

export interface AuthResponse {
  token:string;
  email:string;
  role:Role;
}

export interface Session{
  email:string;
  role:Role;
}
