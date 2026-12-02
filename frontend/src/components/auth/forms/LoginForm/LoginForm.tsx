import type { FormEvent } from "react"
import { Link } from "react-router-dom"
import SubmitButton from "../../../common/buttons/SubmitButton.tsx"
import styles from "../../AuthPages.module.css"

type LoginFormProps = {
  email: string
  onEmailChange: (email: string) => void
  password: string
  onPasswordChange: (password: string) => void
  showPassword: boolean
  onTogglePassword: () => void
  validationError: string
  serverError: string | null
  isPending: boolean
  onSubmit: (event: FormEvent<HTMLFormElement>) => void
}

const LoginForm = ({
  email,
  onEmailChange,
  password,
  onPasswordChange,
  showPassword,
  onTogglePassword,
  validationError,
  serverError,
  isPending,
  onSubmit,
}: LoginFormProps) => (
  <form onSubmit={onSubmit} noValidate className={styles.form}>
    <div className={styles.formGroup}>
      <label htmlFor="email" className={styles.label}>
        E-postadress
      </label>

      <div className={styles.inputWrapper}>
        <svg
          className={styles.inputIcon}
          aria-hidden="true"
          viewBox="0 0 24 24"
          fill="none"
          stroke="currentColor"
          strokeWidth="1.8"
        >
          <rect x="3" y="5" width="18" height="14" rx="2" />
          <path d="m3 7 9 6 9-6" />
        </svg>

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

    <div className={styles.formGroup}>
      <label htmlFor="password" className={styles.label}>
        Lösenord
      </label>

      <div className={styles.inputWrapper}>
        <svg
          className={styles.inputIcon}
          aria-hidden="true"
          viewBox="0 0 24 24"
          fill="none"
          stroke="currentColor"
          strokeWidth="1.8"
        >
          <rect x="5" y="10" width="14" height="11" rx="2" />
          <path d="M8 10V7a4 4 0 0 1 8 0v3" />
        </svg>

        <input
          id="password"
          type={showPassword ? "text" : "password"}
          autoComplete="current-password"
          placeholder="Ditt lösenord"
          value={password}
          onChange={(event) => onPasswordChange(event.target.value)}
          required
          className={styles.input}
        />

        <button
          type="button"
          className={styles.passwordToggle}
          aria-label={showPassword ? "Dölj lösenord" : "Visa lösenord"}
          aria-pressed={showPassword}
          onClick={onTogglePassword}
        >
          {showPassword ? (
            <svg aria-hidden="true" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8">
              <path d="M3 3l18 18" />
              <path d="M10.6 10.6a2 2 0 0 0 2.8 2.8" />
              <path d="M9.9 5.3A10.8 10.8 0 0 1 12 5c5 0 9 7 9 7a15 15 0 0 1-3.2 3.7" />
              <path d="M6.1 6.1C3.7 7.8 3 12 3 12s4 7 9 7a9 9 0 0 0 4.2-1" />
            </svg>
          ) : (
            <svg aria-hidden="true" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8">
              <path d="M2 12s4-7 10-7 10 7 10 7-4 7-10 7S2 12 2 12Z" />
              <circle cx="12" cy="12" r="3" />
            </svg>
          )}
        </button>
      </div>

      <Link to="/login/forgot-password" className={styles.forgotLink}>
        Glömt lösenord?
      </Link>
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
      <SubmitButton isPending={isPending} submitLabel="Logga in" pendingLabel="Loggar in..." />
    </div>
  </form>
)

export default LoginForm
