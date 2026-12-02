
import { useAuth } from "../auth/useAuth.ts";
import { AccessRole } from "../../types/users/AccessRole.ts";

const useCanManageNews = () => {
    const { user } = useAuth();

    return user?.accessRole === AccessRole.ADMIN;
};

export { useCanManageNews };
