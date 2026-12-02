import type { TargetAudience } from "../users/TargetAudience.ts";

export interface News {
    id: number;
    title: string;
    content: string;
    userId: number;
    isPublished: boolean;
    targetAudience: TargetAudience[];
    createdAt: string;
    newsImageUrl: string | null;
}
