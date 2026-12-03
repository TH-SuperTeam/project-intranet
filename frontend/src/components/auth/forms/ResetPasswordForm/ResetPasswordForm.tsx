import type { FormEvent } from "react"
import { Link } from "react-router-dom"
import { Eye, EyeOff, Lock } from "lucide-react"
import SubmitButton from "../../../common/buttons/SubmitButton.tsx"
import styles from "../../AuthPages.module.css"

type ResetPasswordFormProps = {
  newPassword: string
  onNewPasswordChange: (password: string) => void
  confirmPassword: string
  onConfirmPasswordChange: (password: string) => void
  showNewPassword: boolean
  onToggleNewPassword: () => void
  showConfirmPassword: boolean
  onToggleConfirmPassword: () => void
  validationError: string
  serverError: string | null
  isNetworkError: boolean
  isPending: boolean
  linkButtonClass: string
  onSubmit: (event: FormEvent<HTMLFormElement>) => void
}

const ResetPasswordForm = ({
  newPassword,
  onNewPasswordChange,
  confirmPassword,
  onConfirmPasswordChange,
  showNewPassword,
  onToggleNewPassword,
  showConfirmPassword,
  onToggleConfirmPassword,
  validationError,
  serverError,
  isNetworkError,
  isPending,
  linkButtonClass,
  onSubmit,
}: ResetPasswordFormProps) => (
  <form onSubmit={onSubmit} noValidate className={styles.form}>
    <div className={styles.formGroup}>
      <label htmlFor="newPassword" className={styles.label}>
        Nytt lösenord
      </label>

      <div className={styles.inputWrapper}>
        <Lock className={styles.inputIcon} strokeWidth={1.8} aria-hidden="true" />
        <input
          id="newPassword"
          type={showNewPassword ? "text" : "password"}
          autoComplete="new-password"
          placeholder="Minst 12 tecken"
          value={newPassword}
          onChange={(event) => onNewPasswordChange(event.target.value)}
          required
          className={styles.input}
        />
        <button
          type="button"
          className={styles.passwordToggle}
          aria-label={showNewPassword ? "Dölj lösenord" : "Visa lösenord"}
          aria-pressed={showNewPassword}
          onClick={onToggleNewPassword}
        >
          {showNewPassword ? <EyeOff strokeWidth={1.8} aria-hidden="true" /> : <Eye strokeWidth={1.8} aria-hidden="true" />}
        </button>
      </div>
    </div>

    <div className={styles.formGroup}>
      <label htmlFor="confirmPassword" className={styles.label}>
        Bekräfta nytt lösenord
      </label>

      <div className={styles.inputWrapper}>
        <Lock className={styles.inputIcon} strokeWidth={1.8} aria-hidden="true" />
        <input
          id="confirmPassword"
          type={showConfirmPassword ? "text" : "password"}
          autoComplete="new-password"
          placeholder="Upprepa lösenordet"
          value={confirmPassword}
          onChange={(event) => onConfirmPasswordChange(event.target.value)}
          required
          className={styles.input}
        />
        <button
          type="button"
          className={styles.passwordToggle}
          aria-label={showConfirmPassword ? "Dölj lösenord" : "Visa lösenord"}
          aria-pressed={showConfirmPassword}
          onClick={onToggleConfirmPassword}
        >
          {showConfirmPassword ? <EyeOff strokeWidth={1.8} aria-hidden="true" /> : <Eye strokeWidth={1.8} aria-hidden="true" />}
        </button>
      </div>
    </div>

    {validationError && (
      <p role="alert" className={styles.errorMessage}>
        {validationError}
      </p>
    )}

    {serverError && (
      <div role="alert" className={styles.errorMessage}>
        <p>{serverError}</p>
        {!isNetworkError && (
          <Link to="/login/forgot-password" className={`${linkButtonClass} mt-3`}>
            Begär en ny länk
          </Link>
        )}
      </div>
    )}

    <div className={styles.submitWrapper}>
      <SubmitButton isPending={isPending} submitLabel="Spara nytt lösenord" pendingLabel="Sparar..." />
    </div>
  </form>
)

export default ResetPasswordForm
