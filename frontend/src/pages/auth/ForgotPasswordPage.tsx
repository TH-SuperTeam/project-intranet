import { useState, type FormEvent } from "react";
import useForgotPassword from "../../hooks/auth/useForgotPassword.ts";
import BackLink from "../../components/common/navigation/BackLink.tsx";
import styles from "../../components/auth/AuthPages.module.css";
import ForgotPasswordForm from "../../components/auth/forms/ForgotPasswordForm/ForgotPasswordForm.tsx";

const ForgotPasswordPage = () => {
    const [email, setEmail] = useState("");
    const [validationError, setValidationError] = useState("");

    const mutation = useForgotPassword();

    const handleSubmit = (e: FormEvent<HTMLFormElement>) => {
        e.preventDefault();
        setValidationError("");
        mutation.reset();

        const trimmedEmail = email.trim();

        if (!trimmedEmail) {
            setValidationError("Fyll i din e-postadress.");
            return;
        }

        if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(trimmedEmail)) {
            setValidationError("Ange en giltig e-postadress.");
            return;
        }

        mutation.mutate({ email: trimmedEmail });
    };

    return (
        <main className={`${styles.formSection} ${styles.authPage}`}>
            <div className={styles.loginCard}>
                <div className="mb-6">
                    <BackLink to="/login" label="Tillbaka till inloggningen" />
                </div>

                <div className={styles.cardHeader}>
                    <h1 className={styles.formTitle}>Glömt lösenord?</h1>

                    {!mutation.isSuccess && (
                        <p className={styles.formDescription}>
                            Ange din e-postadress så skickar vi en länk där du
                            kan välja ett nytt lösenord.
                        </p>
                    )}
                </div>

                {mutation.isSuccess ? (
                    <p role="status" className={styles.successMessage}>
                        Om e-postadressen finns hos oss har vi skickat en länk
                        för att återställa lösenordet. Länken är giltig i 10
                        minuter.
                    </p>
                ) : (
                    <ForgotPasswordForm
                        email={email}
                        onEmailChange={setEmail}
                        validationError={validationError}
                        serverError={
                            mutation.isError
                                ? mutation.error instanceof TypeError
                                    ? "Kunde inte ansluta till servern. Försök igen."
                                    : mutation.error.message
                                : null
                        }
                        isPending={mutation.isPending}
                        onSubmit={handleSubmit}
                    />
                )}
            </div>
        </main>
    );
};

export default ForgotPasswordPage;
