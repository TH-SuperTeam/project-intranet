import { useState, type FormEvent } from "react";
import { Link, useSearchParams } from "react-router-dom";
import useResetPassword from "../../hooks/auth/useResetPassword.ts";
import styles from "../../components/auth/AuthPages.module.css";
import useValidateResetToken from "../../hooks/auth/useValidateResetToken.ts";
import ResetPasswordForm from "../../components/auth/forms/ResetPasswordForm/ResetPasswordForm.tsx";

// Länk som ser ut som SubmitButton
const linkButtonClass =
    "inline-block rounded-lg bg-(--color-secondary-light) px-4 py-2 text-sm font-semibold text-(--color-secondary-dark) transition-colors duration-200 hover:bg-(--color-secondary) hover:text-(--color-text-white) focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-(--color-secondary-dark)";

const ResetPasswordPage = () => {
    const [searchParams] = useSearchParams();
    const token = searchParams.get("token");

    const [newPassword, setNewPassword] = useState("");
    const [confirmPassword, setConfirmPassword] = useState("");
    const [showNewPassword, setShowNewPassword] = useState(false);
    const [showConfirmPassword, setShowConfirmPassword] = useState(false);
    const [validationError, setValidationError] = useState("");

    const mutation = useResetPassword();

    const tokenCheck = useValidateResetToken(token);

    if (tokenCheck.error instanceof TypeError) {
        return (
            <main className={`${styles.formSection} ${styles.authPage}`}>
                <div className={styles.loginCard}>
                    <div className={styles.cardHeader}>
                        <h1 className={styles.formTitle}>Något gick fel</h1>
                        <p className={styles.formDescription}>
                            Kunde inte ansluta till servern. Försök igen.
                        </p>
                    </div>

                    <button
                        type="button"
                        onClick={() => tokenCheck.refetch()}
                        className={`${linkButtonClass} cursor-pointer`}
                    >
                        Försök igen
                    </button>
                </div>
            </main>
        );
    }

    if (!token || tokenCheck.isError) {
        return (
            <main className={`${styles.formSection} ${styles.authPage}`}>
                <div className={styles.loginCard}>
                    <div className={styles.cardHeader}>
                        <h1 className={styles.formTitle}>Ogiltig länk</h1>
                        <p className={styles.formDescription}>
                            Länken är ogiltig eller har gått ut.
                        </p>
                    </div>

                    <Link
                        to="/login/forgot-password"
                        className={linkButtonClass}
                    >
                        Begär en ny länk
                    </Link>
                </div>
            </main>
        );
    }

    if (tokenCheck.isPending) {
        return (
            <main className={`${styles.formSection} ${styles.authPage}`}>
                <div className={styles.loginCard}>
                    <p role="status" className={styles.formDescription}>
                        Kontrollerar länken...
                    </p>
                </div>
            </main>
        );
    }

    const handleSubmit = (e: FormEvent<HTMLFormElement>) => {
        e.preventDefault();
        setValidationError("");
        mutation.reset();

        if (!token) return;

        if (newPassword.length < 12) {
            setValidationError(
                "Det nya lösenordet måste vara minst 12 tecken.",
            );
            return;
        }

        if (newPassword !== confirmPassword) {
            setValidationError("De nya lösenorden matchar inte.");
            return;
        }

        // Bekräftelsefältet skickas inte till backend
        mutation.mutate({ token, newPassword });
    };

    return (
        <main className={`${styles.formSection} ${styles.authPage}`}>
            <div className={styles.loginCard}>
                <div className={styles.cardHeader}>
                    <h1 className={styles.formTitle}>Nytt lösenord</h1>

                    {!mutation.isSuccess && (
                        <p className={styles.formDescription}>
                            Välj ett nytt lösenord med minst 12 tecken.
                        </p>
                    )}
                </div>

                {mutation.isSuccess ? (
                    <>
                        <p role="status" className={styles.successMessage}>
                            Ditt lösenord är ändrat. Du kan nu logga in med det
                            nya lösenordet.
                        </p>

                        <Link to="/login" className={`${linkButtonClass} mt-4`}>
                            Gå till inloggningen
                        </Link>
                    </>
                ) : (
                    <ResetPasswordForm
                        newPassword={newPassword}
                        onNewPasswordChange={setNewPassword}
                        confirmPassword={confirmPassword}
                        onConfirmPasswordChange={setConfirmPassword}
                        showNewPassword={showNewPassword}
                        onToggleNewPassword={() =>
                            setShowNewPassword(previous => !previous)
                        }
                        showConfirmPassword={showConfirmPassword}
                        onToggleConfirmPassword={() =>
                            setShowConfirmPassword(previous => !previous)
                        }
                        validationError={validationError}
                        serverError={
                            mutation.isError
                                ? mutation.error instanceof TypeError
                                    ? "Kunde inte ansluta till servern. Försök igen."
                                    : mutation.error.message
                                : null
                        }
                        isNetworkError={mutation.error instanceof TypeError}
                        isPending={mutation.isPending}
                        linkButtonClass={linkButtonClass}
                        onSubmit={handleSubmit}
                    />
                )}
            </div>
        </main>
    );
};

export default ResetPasswordPage;
