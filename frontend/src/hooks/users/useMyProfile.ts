import { useQuery } from "@tanstack/react-query"
import { getMyProfile } from "../../services/users/usersApi.ts"

export const useMyProfile = () => {
  return useQuery({
    queryKey: ["myProfile"],
    queryFn: getMyProfile,
  })
}
