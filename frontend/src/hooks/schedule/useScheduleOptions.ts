import { useQuery } from "@tanstack/react-query";
import { useAuth } from "../auth/useAuth.ts";
import { usePrograms } from "../education/usePrograms.ts";
import { useAllClasses } from "../education/useAllClasses.ts";
import { getClassrooms } from "../../services/school/classroomApi.ts";

export const useScheduleOptions = (includeAllSchools = false) => {
    const { user } = useAuth();

    const programsQuery = usePrograms();
    const classesQuery = useAllClasses();

    const classroomsQuery = useQuery({
        queryKey: ["classrooms"],
        queryFn: getClassrooms,
    });

    const programs = programsQuery.data ?? [];

    const visiblePrograms = includeAllSchools
        ? programs
        : programs.filter((program) => program.school === user?.school);

    const schoolProgramIds = new Set(
        visiblePrograms.map((program) => program.id),
    );

    const allClasses = classesQuery.data ?? [];

    const classes = allClasses.filter((schoolClass) =>
        schoolProgramIds.has(schoolClass.programId),
    );

    return {
        programs,
        allClasses,
        classes,
        classrooms: classroomsQuery.data ?? [],
        isLoading:
            programsQuery.isLoading ||
            classesQuery.isLoading ||
            classroomsQuery.isLoading,
        isError:
            programsQuery.isError ||
            classesQuery.isError ||
            classroomsQuery.isError,
    };
};
