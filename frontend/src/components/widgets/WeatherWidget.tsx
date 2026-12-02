import WeatherIcon from "./WeatherIcon.tsx";
import { useWeather } from "../../hooks/weather/useWeather.ts";
import styles from "./Widgets.module.css";
import { Wind, CloudSun } from "lucide-react";
import { useEffect, useState } from "react";
import { ListSkeleton } from "../common/loaders/skeletons/ListSkeleton/ListSkeleton.tsx";
import ErrorState from "../common/errors/ErrorState/ErrorState.tsx";

// Omvandlar vindriktning i grader till väderstreck
function getWindDirection(degrees: number): string {
    const directions = ["N", "NO", "Ö", "SO", "S", "SV", "V", "NV"];

    const index = Math.round(degrees / 45) % 8;

    return directions[index];
}

// Formaterar prognostiden till svensk tid
function formatWeatherTime(time: string): string {
    return new Date(time).toLocaleTimeString("sv-SE", {
        hour: "2-digit",
        minute: "2-digit",
        timeZone: "Europe/Stockholm",
    });
}

type WeatherWidgetProps = {
    variant?: "default" | "public";
};

const WeatherWidget = ({ variant = "default" }: WeatherWidgetProps) => {
    const { data, isPending, isError } = useWeather();

    const [currentTime, setCurrentTime] = useState(() =>
        new Date().toISOString(),
    );

    // Uppdaterar aktuell tid varje minut
    useEffect(() => {
        const interval = window.setInterval(() => {
            setCurrentTime(new Date().toISOString());
        }, 60_000);

        return () => window.clearInterval(interval);
    }, []);

    const publicForecasts = (() => {
        if (!data || variant !== "public") return [];

        const now = new Date(currentTime);

        return data.hourlyForecasts
            .filter(forecast => new Date(forecast.time) > now)
            .sort(
                (a, b) =>
                    new Date(a.time).getTime() - new Date(b.time).getTime(),
            )
            .slice(0, 4);
    })();

    return (
        <section
            className={`${styles.infoWidget} ${styles.weatherWidget} ${
                variant === "public" ? styles.publicWeatherWidget : ""
            }`}
        >
            <header className={styles.infoWidgetHeader}>
                <div className={styles.widgetTitle}>
                    <CloudSun size={24} aria-hidden="true" />
                    <h2>Vädret på Kalkstensvägen 3A</h2>
                </div>

                {/* Visar när väderinformationen senast hämtades */}
                {data && (
                    <p className={styles.weatherUpdated}>
                        Uppdaterad{" "}
                        {new Date(data.updatedAt).toLocaleTimeString("sv-SE", {
                            hour: "2-digit",
                            minute: "2-digit",
                            timeZone: "Europe/Stockholm",
                        })}
                    </p>
                )}
            </header>

            <div className={styles.infoWidgetContent}>
                {isPending ? (
                    <ListSkeleton variant="list" count={2} />
                ) : isError && !data ? (
                    <ErrorState resource="väderinformationen" />
                ) : variant === "public" ? (
                    /* Kompakt väderwidget för publik TV-skärm */
                    <div className={styles.publicWeatherContent}>
                        <div className={styles.publicWeatherCurrent}>
                            <WeatherIcon
                                weatherCode={data.weatherCode}
                                forecastTime={currentTime}
                                size={60}
                            />

                            <div className={styles.publicWeatherCurrentDetails}>
                                <p className={styles.weatherTemperature}>
                                    {Math.round(data.temperature)} °C
                                </p>

                                <p className={styles.weatherCondition}>
                                    {data.condition}
                                </p>
                            </div>

                            <p className={styles.weatherWind}>
                                <Wind size={16} aria-hidden="true" />
                                {Math.round(data.windSpeed)} m/s (
                                {getWindDirection(data.windDirection)})
                            </p>
                        </div>

                        {/* Visar upp till fyra kommande prognoser */}
                        <div className={styles.publicWeatherForecasts}>
                            {publicForecasts.map(forecast => (
                                <div
                                    key={forecast.time}
                                    className={styles.publicWeatherForecastItem}
                                >
                                    <span
                                        className={
                                            styles.publicWeatherForecastTime
                                        }
                                    >
                                        {formatWeatherTime(forecast.time)}
                                    </span>

                                    <WeatherIcon
                                        weatherCode={forecast.weatherCode}
                                        forecastTime={forecast.time}
                                        size={42}
                                    />

                                    <span
                                        className={
                                            styles.publicWeatherForecastTemperature
                                        }
                                    >
                                        {Math.round(forecast.temperature)}°
                                    </span>
                                </div>
                            ))}
                        </div>
                    </div>
                ) : (
                    /* Befintlig väderwidget för inloggad dashboard */
                    <div className={styles.weatherContent}>
                        <div className={styles.weatherMain}>
                            <p className={styles.weatherTemperature}>
                                {Math.round(data.temperature)} °C
                            </p>

                            <div className={styles.weatherDetails}>
                                <p className={styles.weatherCondition}>
                                    {data.condition}
                                </p>

                                <p className={styles.weatherWind}>
                                    <Wind size={16} aria-hidden="true" />
                                    {Math.round(data.windSpeed)} m/s (
                                    {getWindDirection(data.windDirection)})
                                </p>
                            </div>

                            <WeatherIcon
                                weatherCode={data.weatherCode}
                                forecastTime={currentTime}
                                size={120}
                            />
                        </div>

                        <div className={styles.weatherHourly}>
                            {data.hourlyForecasts.map(forecast => (
                                <div
                                    key={forecast.time}
                                    className={styles.weatherHourlyItem}
                                >
                                    <p className={styles.weatherHourlyTime}>
                                        {formatWeatherTime(forecast.time)}
                                    </p>

                                    <WeatherIcon
                                        weatherCode={forecast.weatherCode}
                                        forecastTime={forecast.time}
                                        size={48}
                                    />

                                    <p
                                        className={
                                            styles.weatherHourlyTemperature
                                        }
                                    >
                                        {Math.round(forecast.temperature)} °C
                                    </p>
                                </div>
                            ))}
                        </div>
                    </div>
                )}
            </div>
        </section>
    );
};

export default WeatherWidget;
