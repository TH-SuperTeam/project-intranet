import type { TargetAudience } from "../users/TargetAudience.ts";

export interface CreateNewsRequest {
    title: string;
    content: string;
    targetAudience: TargetAudience[];
    newsImageUrl: string | null;
}
