import { useQuery } from "@tanstack/react-query";
import { getUsers } from "../../services/users/usersApi.ts";
import type { GetUsersParams } from "../../types/users/GetUsersParams.ts";

const useUsers = (params: GetUsersParams) => {
    return useQuery({
        queryKey: ["users", params],
        queryFn: () => getUsers(params),
    });
};

export { useUsers };
