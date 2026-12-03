import { createContext } from "react";
import type { AuthUser } from "../types/auth/AuthUser.ts";
import type { LoginRequest } from "../types/auth/LoginRequest.ts";

export type AuthContextType = {
    user: AuthUser | null;
    isAuthenticated: boolean;
    isLoading: boolean;
    loginUser: (credentials: LoginRequest) => Promise<void>;
    logout: () => Promise<void>;
};

export const AuthContext = createContext<AuthContextType | undefined>(
    undefined,
);
