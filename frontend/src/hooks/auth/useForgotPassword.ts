import { useMutation } from "@tanstack/react-query";
import type { ForgotPasswordRequest } from "../../types/auth/ForgotPasswordRequest.ts";
import { forgotPassword } from "../../services/auth/authApi.ts";

const useForgotPassword = () => {
    return useMutation({
        mutationFn: (request: ForgotPasswordRequest) => forgotPassword(request),
    });
};

export default useForgotPassword;
