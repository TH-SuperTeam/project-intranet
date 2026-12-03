import type { AccessRole } from "./AccessRole.ts";
import type { UserType } from "./UserType.ts";

export interface CreateUserRequest {
    firstName: string;
    lastName: string;
    email: string;
    password: string;
    userType: UserType;
    accessRole: AccessRole;
    programId: number;
    classId: number | null;
}
