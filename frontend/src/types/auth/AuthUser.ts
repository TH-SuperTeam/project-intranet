import type { AccessRole } from "../users/AccessRole.ts";
import type { SchoolName } from "../school/SchoolName.ts";
import type { Status } from "../users/Status.ts";
import type { UserType } from "../users/UserType.ts";

export type AuthUser = {
    id: number;
    firstName: string;
    lastName: string;
    email: string;
    userType: UserType;
    accessRole: AccessRole;
    status: Status;
    createdAt: string;
    profileImageUrl: string | null;
    school: SchoolName | null;
};
