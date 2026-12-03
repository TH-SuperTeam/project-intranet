
import type { ReactNode } from "react";
import { AudienceContext } from "./AudienceContext.ts";
import { TargetAudience } from "../types/users/TargetAudience.ts";
import { UserType } from "../types/users/UserType.ts";
import { useAuth } from "../hooks/auth/useAuth.ts";

export const AudienceProvider = ({ children }: { children: ReactNode }) => {
    const { user } = useAuth();

    const audience =
        user?.userType === UserType.TEACHER
            ? TargetAudience.TEACHER
            : TargetAudience.STUDENT;

    return (
        <AudienceContext value={{ audience }}>
            {children}
        </AudienceContext>
    );
};
