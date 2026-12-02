
import { Navigate, Outlet } from "react-router-dom";
import { useAuth } from "../../hooks/auth/useAuth.ts";
import { AccessRole } from "../../types/users/AccessRole.ts";

const AdminRoute = () => {
    const { user } = useAuth();

    if (user?.accessRole !== AccessRole.ADMIN) {
        return <Navigate to="/dashboard" replace />;
    }

    return <Outlet />;
};

export default AdminRoute;
