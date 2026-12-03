import { useMutation } from "@tanstack/react-query"
import { changePassword } from "../../services/users/usersApi.ts"
import type { ChangePasswordRequest } from "../../types/auth/ChangePasswordRequest.ts"

const useChangePassword = () => {
  return useMutation({
    mutationFn: (request: ChangePasswordRequest) => changePassword(request),
  })
}

export default useChangePassword
