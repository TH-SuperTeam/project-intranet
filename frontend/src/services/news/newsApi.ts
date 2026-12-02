import type { CreateNewsRequest } from "../../types/news/CreateNewsRequest.ts";
import type { News } from "../../types/news/News.ts";
import { apiFetch, publicApiFetch } from "../api.ts";

export const publishNews = async (news: CreateNewsRequest) => {
    const res = await apiFetch("/api/news", {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
        },
        body: JSON.stringify(news),
    });

    if (!res.ok) {
        throw new Error("Kunde inte publicera nyheten.");
    }

    return res.json();
};

export interface PaginatedNews {
    content: News[];
    totalElements: number;
    totalPages: number;
    number: number;
    size: number;
    first: boolean;
    last: boolean;
}

export const getNews = async (
    page: number = 0,
    size: number = 10,
    search: string = "",
): Promise<PaginatedNews> => {
    const params = new URLSearchParams({
        page: String(page),
        size: String(size),
    });

    if (search.trim()) {
        params.append("search", search.trim());
    }

    const res = await apiFetch(`/api/news?${params}`);

    if (!res.ok) {
        throw new Error(`Kunde inte hämta nyheter (${res.status}).`);
    }

    return res.json();
};

export const getNewsById = async (id: number): Promise<News> => {
    const res = await apiFetch(`/api/news/${id}`);

    if (!res.ok) {
        throw new Error(`Kunde inte hämta nyheten (${res.status}).`);
    }

    return res.json();
};

export const updateNews = async (
    id: number,
    news: CreateNewsRequest,
): Promise<News> => {
    const res = await apiFetch(`/api/news/${id}`, {
        method: "PUT",
        headers: {
            "Content-Type": "application/json",
        },
        body: JSON.stringify(news),
    });

    if (!res.ok) {
        throw new Error(`Kunde inte uppdatera nyheten (${res.status}).`);
    }

    return res.json();
};

export const deleteNews = async (id: number): Promise<void> => {
    const res = await apiFetch(`/api/news/${id}`, {
        method: "DELETE",
    });

    if (!res.ok) {
        throw new Error("Kunde inte ta bort nyheten.");
    }
};

export const getPublicNews = async (): Promise<PaginatedNews> => {
    const res = await publicApiFetch("/api/public/news");

    if (!res.ok) {
        throw new Error(`Kunde inte hämta publika nyheter (${res.status}).`);
    }

    return res.json();
};
