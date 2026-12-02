import type { FormEvent } from "react"
import styles from "./ChangePasswordForm.module.css"

type ChangePasswordFormProps = {
  currentPassword: string
  onCurrentPasswordChange: (password: string) => void
  newPassword: string
  onNewPasswordChange: (password: string) => void
  confirmPassword: string
  onConfirmPasswordChange: (password: string) => void
  showCurrentPassword: boolean
  onToggleCurrentPassword: () => void
  showNewPassword: boolean
  onToggleNewPassword: () => void
  showConfirmPassword: boolean
  onToggleConfirmPassword: () => void
  validationError: string
  serverError: string | null
  isPending: boolean
  onSubmit: (event: FormEvent<HTMLFormElement>) => void
}

type PasswordFieldProps = {
  id: string
  label: string
  value: string
  onChange: (password: string) => void
  isVisible: boolean
  onToggle: () => void
  autoComplete: string
  minLength?: number
}

const PasswordField = ({
  id,
  label,
  value,
  onChange,
  isVisible,
  onToggle,
  autoComplete,
  minLength,
}: PasswordFieldProps) => (
  <label className={styles.formField}>
    {label}
    <div className={styles.passwordInputWrapper}>
      <input
        id={id}
        type={isVisible ? "text" : "password"}
        value={value}
        onChange={(event) => onChange(event.target.value)}
        autoComplete={autoComplete}
        minLength={minLength}
        required
      />
      <button
        type="button"
        className={styles.passwordToggle}
        aria-label={isVisible ? "Dölj lösenord" : "Visa lösenord"}
        aria-pressed={isVisible}
        onClick={onToggle}
      >
        {isVisible ? (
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
  </label>
)

const ChangePasswordForm = ({
  currentPassword,
  onCurrentPasswordChange,
  newPassword,
  onNewPasswordChange,
  confirmPassword,
  onConfirmPasswordChange,
  showCurrentPassword,
  onToggleCurrentPassword,
  showNewPassword,
  onToggleNewPassword,
  showConfirmPassword,
  onToggleConfirmPassword,
  validationError,
  serverError,
  isPending,
  onSubmit,
}: ChangePasswordFormProps) => (
  <form className={styles.editForm} onSubmit={onSubmit}>
    <h4>Ändra lösenord</h4>

    <PasswordField
      id="currentPassword"
      label="Nuvarande lösenord"
      value={currentPassword}
      onChange={onCurrentPasswordChange}
      isVisible={showCurrentPassword}
      onToggle={onToggleCurrentPassword}
      autoComplete="current-password"
    />
    <PasswordField
      id="newPassword"
      label="Nytt lösenord"
      value={newPassword}
      onChange={onNewPasswordChange}
      isVisible={showNewPassword}
      onToggle={onToggleNewPassword}
      autoComplete="new-password"
      minLength={12}
    />
    <PasswordField
      id="confirmPassword"
      label="Bekräfta nytt lösenord"
      value={confirmPassword}
      onChange={onConfirmPasswordChange}
      isVisible={showConfirmPassword}
      onToggle={onToggleConfirmPassword}
      autoComplete="new-password"
      minLength={12}
    />

    {validationError && <div className={styles.errorMessage}>{validationError}</div>}
    {serverError && <div className={styles.errorMessage}>{serverError}</div>}

    <button type="submit" className={styles.saveButton} disabled={isPending}>
      {isPending ? "Ändrar lösenord..." : "Ändra lösenord"}
    </button>
  </form>
)

export default ChangePasswordForm
