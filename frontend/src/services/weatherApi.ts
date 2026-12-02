import type { Weather } from "../types/Weather";
import { publicApiFetch } from "./api";

export async function getWeather(): Promise<Weather> {
    const response = await publicApiFetch("/api/weather");

    if (!response.ok) {
        throw new Error("Kunde inte hämta vädeinformationen.");
    }

    return response.json();
}
