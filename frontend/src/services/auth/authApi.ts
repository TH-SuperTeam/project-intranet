import type { AuthUser } from "../../types/auth/AuthUser.ts";
import type { ForgotPasswordRequest } from "../../types/auth/ForgotPasswordRequest.ts";
import type { LoginRequest } from "../../types/auth/LoginRequest.ts";
import type { LoginResponse } from "../../types/auth/LoginResponse.ts";
import type { ResetPasswordRequest } from "../../types/auth/ResetPasswordRequest.ts";
import { API_URL, apiFetch, publicApiFetch } from "../api.ts";

export type LoginErrorType =
    | "SERVICE_UNAVAILABLE"
    | "INVALID_CREDENTIALS"
    | "ACCOUNT_INACTIVE";

export class LoginError extends Error {
    constructor(
        public readonly type: LoginErrorType,
        message: string,
    ) {
        super(message);
        this.name = "LoginError";
    }
}

export const login = async (
    credentials: LoginRequest,
): Promise<LoginResponse> => {
    let res: Response;

    try {
        res = await publicApiFetch("/api/auth/login", {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
            },
            body: JSON.stringify(credentials),
        });
    } catch {
        throw new LoginError(
            "SERVICE_UNAVAILABLE",
            "Det går inte att nå tjänsten just nu. Vänligen försök igen senare.",
        );
    }

    if (res.status === 401) {
        throw new LoginError(
            "INVALID_CREDENTIALS",
            "Fel e-postadress eller lösenord.",
        );
    }

    if (res.status === 403) {
        throw new LoginError(
            "ACCOUNT_INACTIVE",
            "Ditt konto är inte aktivt. Kontakta en administratör för hjälp.",
        );
    }

    if (!res.ok) {
        throw new LoginError(
            "SERVICE_UNAVAILABLE",
            "Det går inte att nå tjänsten just nu. Vänligen försök igen senare.",
        );
    }

    return res.json();
};

export const logoutRequest = async (): Promise<void> => {
    const response = await apiFetch("/api/auth/logout", {
        method: "POST",
    });

    if (!response.ok) {
        throw new Error("Kunde inte logga ut.");
    }
};

export const getCurrentUser = async (token: string): Promise<AuthUser> => {
    const res = await fetch(`${API_URL}/api/users/me`, {
        headers: {
            Authorization: `Bearer ${token}`,
        },
    });

    if (!res.ok) {
        throw new Error("Kunde inte verifiera inloggningen.");
    }

    return res.json();
};

export const forgotPassword = async (
    request: ForgotPasswordRequest,
): Promise<void> => {
    const res = await publicApiFetch("/api/auth/forgot-password", {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
        },
        body: JSON.stringify(request),
    });

    if (!res.ok) {
        throw new Error("Kunde inte skicka begäran. Försök igen.");
    }
};

export const resetPassword = async (
    request: ResetPasswordRequest,
): Promise<void> => {
    const res = await publicApiFetch("/api/auth/reset-password", {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
        },
        body: JSON.stringify(request),
    });

    if (res.status === 400) {
        throw new Error(
            "Länken är ogiltig eller har gått ut. Begär en ny länk.",
        );
    }

    if (!res.ok) {
        throw new Error("Kunde inte uppdatera lösenordet. Försök igen.");
    }
};

export const validateResetToken = async (token: string): Promise<void> => {
    const res = await publicApiFetch("/api/auth/validate-reset-token", {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
        },
        body: JSON.stringify({ token }),
    });

    if (res.status === 400) {
        throw new Error(
            "Länken är ogiltig eller har gått ut. Begär en ny länk.",
        );
    }

    if (!res.ok) {
        throw new Error("Kunde inte kontrollera länken. Försök igen.");
    }
};
