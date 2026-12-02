import type { News } from "../../types/news/News.ts";
import BackLink from "../common/navigation/BackLink.tsx";
import styles from "./News.module.css";
import { useDeleteNews } from "../../hooks/news/useDeleteNews.ts";
import ConfirmDialog from "../common/dialogs/ConfirmDialog.tsx";

import DeleteButton from "../common/buttons/DeleteButton.tsx";
import EditButton from "../common/buttons/EditButton.tsx";
import NewsImage from "../common/media/NewsImage.tsx";
import { useState } from "react";
import { useCanManageNews } from "../../hooks/news/useCanManageNews.ts";
import { useLocation } from "react-router-dom";

interface NewsDetailsProps {
    news: News;
}

const NewsDetails = ({ news }: NewsDetailsProps) => {
    const [showConfirm, setShowConfirm] = useState(false);

    const location = useLocation();

    // Använd ursprungssidan eller nyhetssidan som standard
    const backTo = location.state?.from ?? "/news";

    const formattedDate = new Date(news.createdAt).toLocaleDateString("sv-SE", {
        day: "numeric",
        month: "long",
        year: "numeric",
    });
    const canManageNews = useCanManageNews();

    const mutation = useDeleteNews();

    // Hanterar visningen av bekräftelsedialogen för att radera nyheten
    const handleDelete = () => {
        if (!canManageNews) return;

        setShowConfirm(true);
    };

    const confirmDelete = () => {
        if (!canManageNews) return;

        mutation.mutate(news.id, {
            onSuccess: () => setShowConfirm(false),
        });
    };

    return (
        <>
            <article className={styles.newsDetails}>
                <BackLink to={backTo} />

                <div className={styles.detailsCard}>
                    <NewsImage
                        src={news.newsImageUrl}
                        className={styles.newsDetailsImage}
                    />
                    <header className={styles.detailsHeader}>
                        <time
                            dateTime={news.createdAt}
                            className={styles.detailsDate}
                        >
                            {formattedDate}
                        </time>
                        <h1 className={styles.detailsTitle}>{news.title}</h1>
                    </header>

                    <div className={styles.detailsDivider} />

                    <p className={styles.detailsContent}>{news.content}</p>
                </div>

                <div className="flex items-center justify-end gap-2">
                    {canManageNews && (
                        <EditButton to={`/news/${news.id}/edit`} />
                    )}
                    {canManageNews && (
                        <DeleteButton
                            onClick={handleDelete}
                            isPending={mutation.isPending}
                        />
                    )}

                    {canManageNews && showConfirm && (
                        <ConfirmDialog
                            message="Är du säker på att du vill ta bort nyheten?"
                            onConfirm={confirmDelete}
                            onCancel={() => setShowConfirm(false)}
                            isPending={mutation.isPending}
                            errorMessage={
                                mutation.isError
                                    ? mutation.error.message
                                    : undefined
                            }
                        />
                    )}
                </div>
            </article>
        </>
    );
};

export default NewsDetails;
