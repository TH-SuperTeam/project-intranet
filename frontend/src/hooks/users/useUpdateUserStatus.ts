import { useMutation, useQueryClient } from "@tanstack/react-query";
import { updateUserStatus } from "../../services/users/usersApi.ts";
import type { Status } from "../../types/users/Status.ts";

const useUpdateUserStatus = () => {
    const queryClient = useQueryClient();

    return useMutation({
        mutationFn: ({ userId, status }: { userId: number; status: Status }) =>
            updateUserStatus(userId, status),

        onSuccess: async (_data, variables) => {
            await Promise.all([
                queryClient.invalidateQueries({
                    queryKey: ["users"],
                }),
                queryClient.invalidateQueries({
                    queryKey: ["userProfile", variables.userId],
                }),
            ]);
        },
    });
};

export default useUpdateUserStatus;
