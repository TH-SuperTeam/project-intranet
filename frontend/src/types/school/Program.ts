import type { SchoolName } from "./SchoolName.ts";

export interface Program {
    id: number;
    name: string;
    schoolId: number;
    school: SchoolName;
    isActive: boolean;
}
