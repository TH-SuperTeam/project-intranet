import type { UserType } from "./UserType.ts";
import type { AccessRole } from "./AccessRole.ts";
import type { Status } from "./Status.ts";
import type { SchoolName } from "../school/SchoolName.ts";

export interface UserProfile {
    id: number;
    firstName: string;
    lastName: string;
    profileImageUrl: string | null;
    email: string;
    userType: UserType;
    accessRole: AccessRole;
    status: Status | null;
    bio: string | null;
    school: SchoolName | null;
    programId: number | null;
    programName: string | null;
    programActive: boolean | null;
    classId: number | null;
    className: string | null;
    classActive: boolean | null;
}
