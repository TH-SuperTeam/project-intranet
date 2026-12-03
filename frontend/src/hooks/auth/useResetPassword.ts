import { useMutation } from "@tanstack/react-query";
import { resetPassword } from "../../services/auth/authApi.ts";
import type { ResetPasswordRequest } from "../../types/auth/ResetPasswordRequest.ts";

const useResetPassword = () => {
    return useMutation({
        mutationFn: (request: ResetPasswordRequest) => resetPassword(request),
    });
};

export default useResetPassword;
