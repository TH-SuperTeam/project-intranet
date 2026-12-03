import { useQuery } from "@tanstack/react-query";
import { getPublicNews } from "../../services/news/newsApi.ts";

export const usePublicNews = () => {
    return useQuery({
        queryKey: ["publicNews"],
        queryFn: getPublicNews,
        refetchInterval: 60 * 1000,
        refetchIntervalInBackground: true,
        retry: 3,
        retryDelay: 1000,
    });
};
