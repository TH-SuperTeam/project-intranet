import { useParams } from "react-router-dom";
import styles from "../../components/news/News.module.css";
import NewsDetails from "../../components/news/NewsDetails.tsx";
import { useNewsById } from "../../hooks/news/useNewsById.ts";
import { ListSkeleton } from "../../components/common/loaders/skeletons/ListSkeleton/ListSkeleton.tsx";
import ErrorState from "../../components/common/errors/ErrorState/ErrorState.tsx";

const NewsDetailsPage = () => {
    // useParams returns the :id from the URL, always as a string (or undefined)
    const { id } = useParams();

    // Converted to a number so it can be compared with user.id (a number).
    // Something like /users/abc becomes NaN, which matches no user and is handled below
    const newsId = Number(id);

    const { data: news, isPending, isError } = useNewsById(newsId);

    if (isPending)
        return (
            <div className={styles.newsDetails}>
                <div
                    className={`${styles.detailsCard} ${styles.detailsSkeleton}`}
                >
                    <ListSkeleton variant="news" count={1} />
                </div>
            </div>
        );

    if (isError)
        return (
            <article className={styles.newsDetails}>
                <ErrorState resource="nyhet" />
            </article>
        );

    return <NewsDetails news={news} />;
};

export default NewsDetailsPage;
