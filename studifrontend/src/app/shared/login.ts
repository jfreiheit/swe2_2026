/** Zugangsdaten für POST /user/login. */
export interface LoginRequest {
  username: string;
  password: string;
}

/** Antwort auf einen erfolgreichen Login. */
export interface LoginResponse {
  token: string;
  username: string;
  email: string;
  message: string;
}
