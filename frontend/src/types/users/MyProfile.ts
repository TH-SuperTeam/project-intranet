import type { AccessRole } from "./AccessRole.ts";
import type { SchoolName } from "../school/SchoolName.ts";
import type { UserType } from "./UserType.ts";

export interface MyProfile {
    id: number;
    firstName: string;
    lastName: string;
    email: string;
    profileImageUrl: string | null;
    userType: UserType;
    bio: string | null;
    accessRole: AccessRole;
    createdAt: string;
    school: SchoolName | null;
    programId: number | null;
    programName: string | null;
    programActive: boolean | null;
    classId: number | null;
    className: string | null;
    classActive: boolean | null;
}
