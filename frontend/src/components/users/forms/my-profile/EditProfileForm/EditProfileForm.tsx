import type { ChangeEvent, FormEvent } from "react"
import AvatarPicker from "../../../../common/inputs/AvatarPicker/AvatarPicker.tsx"
import type { AvatarId } from "../../../../../utils/avatarUtils.ts"
import type { UpdateProfileRequest } from "../../../../../types/users/UpdateProfileRequest.ts"
import styles from "./EditProfileForm.module.css"

type EditProfileFormProps = {
  formData: UpdateProfileRequest
  selectedAvatarId: AvatarId | null
  showAvatarPicker: boolean
  onAvatarSelect: (avatarId: AvatarId | null) => void
  onFieldChange: (event: ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => void
  errorMessage: string | null
  isPending: boolean
  onSubmit: (event: FormEvent<HTMLFormElement>) => void
  onCancel: () => void
}

const EditProfileForm = ({
  formData,
  selectedAvatarId,
  showAvatarPicker,
  onAvatarSelect,
  onFieldChange,
  errorMessage,
  isPending,
  onSubmit,
  onCancel,
}: EditProfileFormProps) => (
  <form className={styles.editForm} onSubmit={onSubmit}>
    {showAvatarPicker && <AvatarPicker selectedAvatarId={selectedAvatarId} onSelect={onAvatarSelect} />}

    <label className={styles.formField}>
      Förnamn
      <input type="text" name="firstName" value={formData.firstName} onChange={onFieldChange} required />
    </label>

    <label className={styles.formField}>
      Efternamn
      <input type="text" name="lastName" value={formData.lastName} onChange={onFieldChange} required />
    </label>

    <label className={styles.formField}>
      Om mig
      <textarea name="bio" value={formData.bio ?? ""} onChange={onFieldChange} maxLength={500} rows={5} />
    </label>

    {errorMessage && <div className={styles.errorMessage}>{errorMessage}</div>}

    <div className={styles.formActions}>
      <button type="submit" className={styles.saveButton} disabled={isPending}>
        {isPending ? "Sparar..." : "Spara ändringar"}
      </button>

      <button type="button" className={styles.cancelButton} onClick={onCancel}>
        Avbryt
      </button>
    </div>
  </form>
)

export default EditProfileForm
