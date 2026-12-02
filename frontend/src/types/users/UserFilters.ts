import type { SchoolName } from "../school/SchoolName.ts";
import type { Status } from "./Status.ts";
import type { UserType } from "./UserType.ts";

export interface UserFilters {
    school: SchoolName | null;
    programId: number | null;
    classId: number | null;
    status: Status | null;
    userType: UserType | null;
}
