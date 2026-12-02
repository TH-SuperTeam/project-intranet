import { useState, type FormEvent } from "react";
import type { News } from "../../../types/news/News.ts";
import { TargetAudience } from "../../../types/users/TargetAudience.ts";
import { useUpdateNews } from "../../../hooks/news/useUpdateNews.ts";
import NewsForm from "./NewsForm/NewsForm.tsx";

const EditNewsForm = ({ news }: { news: News }) => {
    // State för formulärets värden, med nyhetens befintliga information
    const [title, setTitle] = useState(news.title);
    const [content, setContent] = useState(news.content);
    const [targetAudience, setTargetAudience] = useState<TargetAudience[]>(
        news.targetAudience,
    );
    const [newsImageUrl, setNewsImageUrl] = useState<string | null>(
        news.newsImageUrl,
    );
    const [validationError, setValidationError] = useState("");

    const mutation = useUpdateNews();

    // Körs när användaren klickar på Spara ändringar
    const handleSubmit = (e: FormEvent<HTMLFormElement>) => {
        e.preventDefault();

        setValidationError("");

        // Kontrollerar att obligatoriska fält är ifyllda
        if (!title.trim() || !content.trim()) {
            setValidationError("Titel och innehåll måste fyllas i.");
            return;
        }

        if (title.trim().length > 255) {
            setValidationError("Titeln får innehålla max 255 tecken.");
            return;
        }

        if (targetAudience.length === 0) {
            setValidationError("Välj minst en målgrupp.");
            return;
        }

        if (
            targetAudience.includes(TargetAudience.PUBLIC_DASHBOARD) &&
            content.length > 300
        ) {
            return;
        }

        // Skickar den uppdaterade nyheten till backend via PUT
        mutation.mutate({
            id: news.id,
            news: {
                title: title.trim(),
                content: content.trim(),
                targetAudience,
                newsImageUrl: newsImageUrl,
            },
        });
    };

    return (
        <NewsForm
            title={title}
            setTitle={setTitle}
            content={content}
            setContent={setContent}
            targetAudience={targetAudience}
            setTargetAudience={setTargetAudience}
            newsImageUrl={newsImageUrl}
            setNewsImageUrl={setNewsImageUrl}
            validationError={validationError}
            mutation={mutation}
            handleSubmit={handleSubmit}
            submitLabel="Spara ändringar"
            pendingLabel="Sparar..."
            errorMessage="Redigering av nyheten misslyckades. Försök igen."
            successMessage="Nyheten är uppdaterad!"
        />
    );
};

export default EditNewsForm;
