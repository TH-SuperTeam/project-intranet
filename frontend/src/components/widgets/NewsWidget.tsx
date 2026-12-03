import { Link } from "react-router-dom"
import { Newspaper, ArrowRight } from "lucide-react"
import { useNews } from "../../hooks/news/useNews.ts"
import type { TargetAudience } from "../../types/users/TargetAudience.ts"
import styles from "./Widgets.module.css"
import NewsImage from "../common/media/NewsImage.tsx"
import { ListSkeleton } from "../common/loaders/skeletons/ListSkeleton/ListSkeleton.tsx"
import ErrorState from "../common/errors/ErrorState/ErrorState.tsx"

interface NewsWidgetProps {
  audience: TargetAudience
}

const NewsWidget = ({ audience }: NewsWidgetProps) => {
  const { data: news, isPending, isError } = useNews({ audience })

  if (isPending) {
    return <ListSkeleton variant="news" />
  }

  if (isError) {
    return (
      <section className={styles.newsWidget}>
        <ErrorState resource="nyheterna" />
      </section>
    )
  }

  const latestNews = news.content.slice(0, 3)

  return (
    <section className={styles.newsWidget}>
      <div className={styles.widgetHeader}>
        <div className={styles.widgetTitle}>
          <Newspaper size={24} />
          <h2>Skolnyheter</h2>
        </div>

        <Link to="/news" className={styles.viewAll}>
          Visa alla nyheter
          <ArrowRight size={18} />
        </Link>
      </div>

      {latestNews.length === 0 ? (
        <p className={styles.emptyState}>Det finns inga publicerade nyheter just nu.</p>
      ) : (
        <ul className={styles.newsList}>
          {latestNews.map((item) => (
            <li key={item.id}>
              <Link to={`/news/${item.id}`} state={{ from: "/dashboard" }} className={styles.newsItem}>
                <NewsImage src={item.newsImageUrl} className={styles.newsWidgetImage} />
                <div className={styles.newsContent}>
                  <h3>{item.title}</h3>

                  <p>{item.content}</p>

                  <time dateTime={item.createdAt}>
                    {new Date(item.createdAt).toLocaleDateString("sv-SE", {
                      day: "numeric",
                      month: "short",
                      year: "numeric",
                    })}
                  </time>
                </div>

                <ArrowRight size={18} className={styles.newsArrow} />
              </Link>
            </li>
          ))}
        </ul>
      )}
    </section>
  )
}

export default NewsWidget
