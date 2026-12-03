import DashboardLayout from "../../components/dashboard/DashboardLayout.tsx";
import DashboardHeader from "../../components/dashboard/DashboardHeader.tsx";
import NewsWidget from "../../components/widgets/NewsWidget.tsx";
import { useAuth } from "../../hooks/auth/useAuth.ts";
import { useAudience } from "../../hooks/useAudience.ts";
import WeatherWidget from "../../components/widgets/WeatherWidget.tsx";
import TransportWidget from "../../components/widgets/TransportWidget.tsx";
import { PacmanSpinner } from "../../components/common/loaders/spinners/PacmanSpinner.tsx";

const DashboardPage = () => {
    const { user, isLoading } = useAuth();
    const { audience } = useAudience();

    if (isLoading) {
        return <PacmanSpinner />;
    }

    if (!user) {
        return null;
    }

    return (
        <DashboardLayout
            header={
                <DashboardHeader
                    firstName={user.firstName}
                    profileImageUrl={user.profileImageUrl}
                    school={user.school}
                />
            }
            mainWidget={<NewsWidget audience={audience} />}
            sideWidgets={
                <>
                    <WeatherWidget />
                    <TransportWidget />
                </>
            }
        />
    );
};

export default DashboardPage;
