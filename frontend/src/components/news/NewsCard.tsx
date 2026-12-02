import { Link, useLocation } from "react-router-dom";
import type { News } from "../../types/news/News.ts";
import styles from "./News.module.css";
import NewsImage from "../common/media/NewsImage.tsx";

interface NewsCardProps {
    news: News;
}

const NewsCard = ({ news }: NewsCardProps) => {
    const location = useLocation();

    const formattedDate = new Date(news.createdAt).toLocaleDateString("sv-SE", {
        day: "numeric",
        month: "short",
        year: "numeric",
    });

    return (
        <li>
            <Link
                to={`/news/${news.id}`}
                state={{ from: location.pathname + location.search }}
                className={styles.newsCard}
            >
                <NewsImage
                    src={news.newsImageUrl}
                    className={styles.newsImage}
                />

                <div className={styles.newsInfo}>
                    <div className={styles.cardHeader}>
                        <h2 className={styles.title}>{news.title}</h2>

                        <time dateTime={news.createdAt} className={styles.date}>
                            {formattedDate}
                        </time>
                    </div>

                    <p className={styles.content}>{news.content}</p>

                    <span className={styles.readMore} aria-hidden="true">
                        Läs mer <span>→</span>
                    </span>
                </div>
            </Link>
        </li>
    );
};

export default NewsCard;
