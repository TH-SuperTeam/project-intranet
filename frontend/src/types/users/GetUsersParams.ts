import type { UserFilters } from "./UserFilters.ts";

export type GetUsersParams = {
    search: string;
    page: number;
    size: number;
    filters: UserFilters;
};
