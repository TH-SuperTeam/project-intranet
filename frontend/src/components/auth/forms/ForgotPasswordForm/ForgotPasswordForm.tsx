import type { FormEvent } from "react"
import { Mail } from "lucide-react"
import SubmitButton from "../../../common/buttons/SubmitButton.tsx"
import styles from "../../AuthPages.module.css"

type ForgotPasswordFormProps = {
  email: string
  onEmailChange: (email: string) => void
  validationError: string
  serverError: string | null
  isPending: boolean
  onSubmit: (event: FormEvent<HTMLFormElement>) => void
}

const ForgotPasswordForm = ({
  email,
  onEmailChange,
  validationError,
  serverError,
  isPending,
  onSubmit,
}: ForgotPasswordFormProps) => (
  <form onSubmit={onSubmit} noValidate className={styles.form}>
    <div className={styles.formGroup}>
      <label htmlFor="email" className={styles.label}>
        E-postadress
      </label>

      <div className={styles.inputWrapper}>
        <Mail className={styles.inputIcon} strokeWidth={1.8} aria-hidden="true" />
        <input
          id="email"
          type="email"
          autoComplete="username"
          placeholder="namn@teknikhogskolan.se"
          value={email}
          onChange={(event) => onEmailChange(event.target.value)}
          required
          className={styles.input}
        />
      </div>
    </div>

    {validationError && (
      <p role="alert" className={styles.errorMessage}>
        {validationError}
      </p>
    )}

    {serverError && (
      <p role="alert" className={styles.errorMessage}>
        {serverError}
      </p>
    )}

    <div className={styles.submitWrapper}>
      <SubmitButton isPending={isPending} submitLabel="Skicka länk" pendingLabel="Skickar..." />
    </div>
  </form>
)

export default ForgotPasswordForm
