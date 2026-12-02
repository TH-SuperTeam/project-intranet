import type { FormEvent } from "react"
import styles from "./ChangeEmailForm.module.css"

type ChangeEmailFormProps = {
  email: string
  currentEmail: string
  onEmailChange: (email: string) => void
  errorMessage: string | null
  isPending: boolean
  onSubmit: (event: FormEvent<HTMLFormElement>) => void
}

const ChangeEmailForm = ({ email, currentEmail, onEmailChange, errorMessage, isPending, onSubmit }: ChangeEmailFormProps) => (
  <form className={styles.editForm} onSubmit={onSubmit}>
    <h4>Ändra e-postadress</h4>

    <label className={styles.formField}>
      E-postadress
      <input type="email" value={email} onChange={(event) => onEmailChange(event.target.value)} required />
    </label>

    {errorMessage && <div className={styles.errorMessage}>{errorMessage}</div>}

    <button
      type="submit"
      className={styles.saveButton}
      disabled={isPending || email.trim() === currentEmail}
    >
      {isPending ? "Sparar..." : "Spara e-postadress"}
    </button>
  </form>
)

export default ChangeEmailForm
