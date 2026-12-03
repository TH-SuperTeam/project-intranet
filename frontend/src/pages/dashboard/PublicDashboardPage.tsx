import DashboardLayout from "../../components/dashboard/DashboardLayout.tsx"
import PublicDashboardHeader from "../../components/dashboard/PublicDashboardHeader.tsx"
import ClassroomScheduleWidget from "../../components/widgets/ClassroomScheduleWidget.tsx"
import PublicNewsWidget from "../../components/widgets/PublicNewsWidget.tsx"
import WeatherWidget from "../../components/widgets/WeatherWidget.tsx"
import TransportWidget from "../../components/widgets/TransportWidget.tsx"
import styles from "../../components/dashboard/Dashboard.module.css"

const PublicDashboardPage = () => {
	return (
		<div className={styles.publicDashboard}>
			<DashboardLayout
				header={<PublicDashboardHeader />}
				mainWidget={
					<div className={styles.publicWidgetColumn}>
						<PublicNewsWidget />
						<ClassroomScheduleWidget />
					</div>
				}
				sideWidgets={
					<>
						<WeatherWidget variant="public" />
						<TransportWidget />
					</>
				}
			/>
		</div>
	)
}

export default PublicDashboardPage
