import type { Departure } from "../../types/transport/Departure.ts";
import { publicApiFetch } from "../api.ts";

export async function getTransport(): Promise<Array<Departure>> {
    const response = await publicApiFetch("/api/transport/departures");

    if (!response.ok) {
        throw new Error("Kunde inte hämta bussinformationen.");
    }

    return response.json();
}
