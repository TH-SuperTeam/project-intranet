import { useParams } from "react-router-dom";
import BackLink from "../../components/common/navigation/BackLink.tsx";
import styles from "../../components/news/forms/NewsForm/NewsForm.module.css";
import EditNewsForm from "../../components/news/forms/EditNewsForm.tsx";
import { useNewsById } from "../../hooks/news/useNewsById.ts";
import { PacmanSpinner } from "../../components/common/loaders/spinners/PacmanSpinner.tsx";
import ErrorState from "../../components/common/errors/ErrorState/ErrorState.tsx";

const EditNewsPage = () => {
    // Hämtar nyhetens ID från URL:en, exempelvis /news/5/edit
    const { id } = useParams();
    const newsId = Number(id);

    // Hämtar nyheten som ska redigeras
    const { data: news, isLoading, isError } = useNewsById(newsId);

    if (!id || !Number.isSafeInteger(newsId) || newsId <= 0) {
        return <p>Ogiltigt nyhets-ID.</p>;
    }

    if (isLoading) {
        return <PacmanSpinner />;
    }

    if (isError) {
        return <ErrorState resource="nyheten" />;
    }

    if (!news) {
        return <p>Nyheten hittades inte.</p>;
    }

    return (
        <div className={styles.container}>
            <BackLink to={`/news/${news.id}`} />

            <h1 className={styles.title}>Redigera nyhet</h1>

            <EditNewsForm key={news.id} news={news} />
        </div>
    );
};

export default EditNewsPage;
