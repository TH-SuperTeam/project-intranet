import { useQuery } from "@tanstack/react-query";
import { getClassroomsToday } from "../../services/school/classroomApi.ts";

export const useClassroomsToday = () => {
    const today = new Date().toLocaleDateString("sv-SE", {
        timeZone: "Europe/Stockholm",
    });

    return useQuery({
        queryKey: ["classroomsToday", today],
        queryFn: getClassroomsToday,
        refetchInterval: 30_000,
        refetchOnWindowFocus: true,
        retry: 3,
        retryDelay: 1000,
    });
};
