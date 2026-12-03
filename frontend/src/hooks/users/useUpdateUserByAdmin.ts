import { useMutation, useQueryClient } from "@tanstack/react-query";
import { updateUserByAdmin } from "../../services/users/usersApi.ts";
import type { AdminUpdateUserRequest } from "../../types/users/AdminUpdateUserRequest.ts";

const useUpdateUserByAdmin = () => {
    const queryClient = useQueryClient();

    return useMutation({
        mutationFn: ({
            userId,
            user,
        }: {
            userId: number;
            user: AdminUpdateUserRequest;
        }) => updateUserByAdmin(userId, user),

        onSuccess: (_data, variables) => {
            queryClient.invalidateQueries({ queryKey: ["users"] });

            queryClient.invalidateQueries({
                queryKey: ["userProfile", variables.userId],
            });
        },
    });
};

export default useUpdateUserByAdmin;
