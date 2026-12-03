import { Routes, Route, Navigate } from "react-router-dom";
import "./App.css";
import NewsPage from "./pages/news/NewsPage.tsx";
import NewsDetailsPage from "./pages/news/NewsDetailsPage.tsx";
import CreateNewsPage from "./pages/news/CreateNewsPage.tsx";
import EditNewsPage from "./pages/news/EditNewsPage.tsx";
import { AudienceProvider } from "./contexts/AudienceProvider.tsx";
import { AuthProvider } from "./contexts/AuthProvider.tsx";
import UsersPage from "./pages/users/UsersPage.tsx";
import CreateUsersPage from "./pages/users/CreateUsersPage.tsx";
import LoginPage from "./pages/auth/LoginPage.tsx";
import DashboardPage from "./pages/dashboard/DashboardPage.tsx";
import ProtectedRoute from "./components/auth/ProtectedRoute.tsx";
import AdminRoute from "./components/auth/AdminRoute.tsx";
import MainLayout from "./layouts/MainLayout/MainLayout.tsx";
import PublicDashboardPage from "./pages/dashboard/PublicDashboardPage.tsx";
import MyProfilePage from "./pages/profile/MyProfilePage/MyProfilePage.tsx";
import UserProfilePage from "./pages/profile/UserProfilePage/UserProfilePage.tsx";
import EducationPage from "./pages/education/EducationPage.tsx";
import SchedulePage from "./pages/schedule/SchedulePage/SchedulePage.tsx";
import ThemeManager from "./components/auth/ThemeManager.tsx";
import ForgotPasswordPage from "./pages/auth/ForgotPasswordPage.tsx";
import ResetPasswordPage from "./pages/auth/ResetPasswordPage.tsx";
import NotFoundPage from "./pages/errors/NotFoundPage/NotFoundPage.tsx";

function App() {
    return (
        <>
            <AuthProvider>
                <ThemeManager />
                <AudienceProvider>
                    <Routes>
                        <Route path="/login" element={<LoginPage />} />
                        <Route
                            path="/public"
                            element={<PublicDashboardPage />}
                        />
                        <Route
                            path="/login/forgot-password"
                            element={<ForgotPasswordPage />}
                        />
                        <Route
                            path="/reset-password"
                            element={<ResetPasswordPage />}
                        />

                        <Route element={<ProtectedRoute />}>
                            <Route path="*" element={<NotFoundPage />} />

                            {/* All authenticated users */}
                            <Route element={<MainLayout />}>
                                <Route
                                    path="/dashboard"
                                    element={<DashboardPage />}
                                />
                                <Route
                                    path="/profile"
                                    element={<MyProfilePage />}
                                />
                                <Route path="/news" element={<NewsPage />} />
                                <Route
                                    path="/news/:id"
                                    element={<NewsDetailsPage />}
                                />
                                <Route path="/users" element={<UsersPage />} />
                                <Route
                                    path="/users/:id"
                                    element={<UserProfilePage />}
                                />
                                <Route
                                    path="/schedule"
                                    element={<SchedulePage />}
                                />

                                {/* Admin only */}
                                <Route element={<AdminRoute />}>
                                    <Route
                                        path="/news/create"
                                        element={<CreateNewsPage />}
                                    />
                                    <Route
                                        path="/news/:id/edit"
                                        element={<EditNewsPage />}
                                    />
                                    <Route
                                        path="/users/create"
                                        element={<CreateUsersPage />}
                                    />
                                    <Route
                                        path="/admin/education"
                                        element={<EducationPage />}
                                    />
                                </Route>
                            </Route>
                        </Route>

                        <Route
                            path="/"
                            element={<Navigate to="/dashboard" replace />}
                        />
                    </Routes>
                </AudienceProvider>
            </AuthProvider>
        </>
    );
}

export default App;
