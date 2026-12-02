
import { createContext } from "react";
import type { TargetAudience } from "../types/users/TargetAudience.ts";

export type AudienceContextValue = {
    audience: TargetAudience;
};

export const AudienceContext = createContext<AudienceContextValue | null>(null);
