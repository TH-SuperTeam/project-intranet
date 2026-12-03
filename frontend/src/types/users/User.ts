import type { AccessRole } from "./AccessRole.ts";
import type { SchoolName } from "../school/SchoolName.ts";
import type { Status } from "./Status.ts";
import type { UserType } from "./UserType.ts";

export interface User {
    id: number;
    firstName: string;
    lastName: string;
    email: string;
    userType: UserType;
    accessRole: AccessRole;
    status: Status;
    profileImageUrl: string | null;
    school: SchoolName | null;
    programId: number | null;
    programName: string | null;
    programActive: boolean | null;
    classId: number | null;
    className: string | null;
    classActive: boolean | null;
}
