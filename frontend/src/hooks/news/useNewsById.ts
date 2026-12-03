import { useQuery } from "@tanstack/react-query";
import { getNewsById } from "../../services/news/newsApi.ts";

const useNewsById = (id: number) => {
    return useQuery({
        queryKey: ["news", id],
        queryFn: () => getNewsById(id),
    });
};

export { useNewsById };
