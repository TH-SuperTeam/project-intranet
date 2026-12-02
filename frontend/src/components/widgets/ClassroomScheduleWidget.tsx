import { CalendarDays } from "lucide-react";
import { useClassroomsToday } from "../../hooks/schedule/useClassroomsToday.ts";
import styles from "./Widgets.module.css";
import ErrorState from "../common/errors/ErrorState/ErrorState.tsx";

const formatTime = (time: string) => time.slice(0, 5);

const ClassroomScheduleWidget = () => {
    const { data, isLoading, isError } = useClassroomsToday();
    const header = (
        <div className={styles.infoWidgetHeader}>
            <CalendarDays size={22} />
            <h2>Dagens lektioner</h2>
        </div>
    );

    if (isLoading) {
        return (
            <section
                className={`${styles.infoWidget} ${styles.classroomWidget}`}
            >
                {header}
                <p className={styles.emptyState} role="status">
                    Hämtar dagens schema…
                </p>
            </section>
        );
    }

    if (isError && !data) {
        return (
            <section
                className={`${styles.infoWidget} ${styles.classroomWidget}`}
            >
                <ErrorState resource="dagens schema" />
            </section>
        );
    }

    return (
        <section className={`${styles.infoWidget} ${styles.classroomWidget}`}>
            {header}

            {!data?.classrooms.length ? (
                <p className={styles.emptyState}>Inga klassrum hittades.</p>
            ) : (
                <div className={styles.classroomGrid}>
                    {data.classrooms.map(classroom => {
                        return (
                            <article
                                className={styles.classroomCard}
                                key={classroom.id}
                            >
                                <div className={styles.classroomHeader}>
                                    <h3>{classroom.name}</h3>
                                    <span
                                        className={`${styles.classroomStatus} ${
                                            classroom.status === "OCCUPIED"
                                                ? styles.classroomOccupied
                                                : styles.classroomAvailable
                                        }`}
                                    >
                                        {classroom.status === "OCCUPIED"
                                            ? "Pågår"
                                            : "Ledig"}
                                    </span>
                                </div>

                                {classroom.bookings.length > 0 ? (
                                    classroom.bookings.map(booking => (
                                        <div
                                            className={styles.classroomLesson}
                                            data-school={booking.school}
                                            key={`${booking.classId}-${booking.startTime}`}
                                        >
                                            <strong>
                                                {booking.programName}{" "}
                                                {booking.className}
                                            </strong>
                                            <span>
                                                {formatTime(booking.startTime)}–
                                                {formatTime(booking.endTime)}
                                            </span>
                                        </div>
                                    ))
                                ) : (
                                    <p className={styles.classroomFree}>
                                        {classroom.hasHadBookingsToday
                                            ? "Inga fler lektioner idag"
                                            : "Inga lektioner idag"}
                                    </p>
                                )}
                            </article>
                        );
                    })}
                </div>
            )}
        </section>
    );
};

export default ClassroomScheduleWidget;
