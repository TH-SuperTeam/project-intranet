import { useState } from "react";
import type { FormEvent } from "react";
import { useMutation, useQueryClient } from "@tanstack/react-query";
import { publishNews } from "../../services/news/newsApi.ts";
import { TargetAudience } from "../../types/users/TargetAudience.ts";
import BackLink from "../../components/common/navigation/BackLink.tsx";
import styles from "../../components/news/forms/NewsForm/NewsForm.module.css";
import NewsForm from "../../components/news/forms/NewsForm/NewsForm.tsx";

const CreateNewsPage = () => {
    // State för formulärets värden
    const [title, setTitle] = useState("");
    const [content, setContent] = useState("");
    const [targetAudience, setTargetAudience] = useState<TargetAudience[]>([]);
    const [validationError, setValidationError] = useState("");
    const [newsImageUrl, setNewsImageUrl] = useState<string | null>(null);

    const queryClient = useQueryClient();

    // Hanterar publicering av nyheter via TanStack Query. Fungerar som useQuery men för POST/PUT/DELETE-anrop. mutationFn är den funktion som körs när användaren klickar på Publicera.
    const mutation = useMutation({
        mutationFn: publishNews,

        onSuccess: () => {
            // Markerar nyhetslistan som inaktuell så att den hämtas om.
            queryClient.invalidateQueries({ queryKey: ["news"] });

            // Återställer formuläret
            setTitle("");
            setContent("");
            setTargetAudience([]);
            setValidationError("");
            setNewsImageUrl(null);
        },
    });

    // Körs när användaren klickar på Publicera. Den här funktionen tar emot en händelse från ett formulär.
    const handleSubmit = (e: FormEvent<HTMLFormElement>) => {
        //Vi vill preventa att formuläre utför sitt vanliga standardbeteende. Vi hanterar det själv med JavaScript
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

        // Skickar nyheten till backend via POST /api/news
        mutation.mutate({
            title: title.trim(),
            content: content.trim(),
            targetAudience,
            newsImageUrl: newsImageUrl,
        });
    };
    return (
        <div className={styles.container}>
            <BackLink to="/news" />
            <h1 className={styles.title}>Skapa en nyhet</h1>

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
                submitLabel="Publicera"
                pendingLabel="Publicerar..."
                errorMessage="Kunde inte publicera nyhet."
                successMessage="Nyheten är publicerad!"
            />
        </div>
    );
};

export default CreateNewsPage;
