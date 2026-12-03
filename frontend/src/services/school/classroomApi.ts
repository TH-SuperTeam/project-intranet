import { apiFetch, publicApiFetch } from "../api.ts";
import type { Classroom } from "../../types/schedule/Classroom.ts";
import type { ClassroomToday } from "../../types/schedule/ClassroomToday.ts";

export const getClassrooms = async (): Promise<Classroom[]> => {
    const response = await apiFetch("/api/classrooms");

    if (!response.ok) {
        throw new Error("Kunde inte hämta klassrum.");
    }

    return response.json();
};

export const getClassroomsToday = async (): Promise<ClassroomToday> => {
    const response = await publicApiFetch("/api/classrooms/today");

    if (!response.ok) {
        throw new Error("Kunde inte hämta dagens klassrumsschema.");
    }

    return response.json();
};
