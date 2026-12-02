import { useQuery } from "@tanstack/react-query";
import { getClasses } from "../../services/school/schoolClassApi.ts";

const useAllClasses = (includeArchived: boolean = false) => {
    return useQuery({
        queryKey: ["classes", "all", includeArchived],
        queryFn: () => getClasses(includeArchived),
    });
};

export { useAllClasses };
