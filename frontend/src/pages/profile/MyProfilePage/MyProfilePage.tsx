import { useState } from "react"
import type { ChangeEvent, FormEvent } from "react"
import { Mail, CalendarDays, ShieldCheck, Pencil } from "lucide-react"

import { useMyProfile } from "../../../hooks/users/useMyProfile.ts"
import useUpdateMyProfile from "../../../hooks/users/useUpdateMyProfile.ts"
import useChangePassword from "../../../hooks/users/useChangePassword.ts"
import type { UpdateProfileRequest } from "../../../types/users/UpdateProfileRequest.ts"
import { AccessRole } from "../../../types/users/AccessRole.ts"
import { AVATAR_IDS } from "../../../utils/avatarUtils.ts"
import type { AvatarId } from "../../../utils/avatarUtils.ts"
import styles from "./MyProfilePage.module.css"
import EditProfileForm from "../../../components/users/forms/my-profile/EditProfileForm/EditProfileForm.tsx"
import ChangeEmailForm from "../../../components/users/forms/my-profile/ChangeEmailForm/ChangeEmailForm.tsx"
import ChangePasswordForm from "../../../components/users/forms/my-profile/ChangePasswordForm/ChangePasswordForm.tsx"
import UserBadges from "../../../components/common/media/UserBadges.tsx"
import { ProfileSkeleton } from "../../../components/common/loaders/skeletons/ProfileSkeleton/ProfileSkeleton.tsx"
import UserAvatar from "../../../components/common/media/UserAvatar.tsx"
import ErrorState from "../../../components/common/errors/ErrorState/ErrorState.tsx"
import SuccessMessage from "../../../components/common/feedback/SuccessMessage/SuccessMessage.tsx"

const MyProfilePage = () => {
  const { data: profile, isLoading, isError } = useMyProfile()
  const updateProfile = useUpdateMyProfile()
  const changePassword = useChangePassword()

  // Separate editing states
  const [isEditingProfile, setIsEditingProfile] = useState(false)
  const [isEditingAccount, setIsEditingAccount] = useState(false)

  const [showAvatarPicker, setShowAvatarPicker] = useState(false)
  const [selectedAvatarId, setSelectedAvatarId] = useState<AvatarId | null>(null)

  // Password visibility states
  const [showCurrentPassword, setShowCurrentPassword] = useState(false)
  const [showNewPassword, setShowNewPassword] = useState(false)
  const [showConfirmPassword, setShowConfirmPassword] = useState(false)

  // Profile form
  const [formData, setFormData] = useState<UpdateProfileRequest>({
    firstName: "",
    lastName: "",
    email: "",
    bio: "",
    profileImageUrl: null,
  })

  // Account form
  const [email, setEmail] = useState("")
  const [currentPassword, setCurrentPassword] = useState("")
  const [newPassword, setNewPassword] = useState("")
  const [confirmPassword, setConfirmPassword] = useState("")
  const [passwordError, setPasswordError] = useState("")

  const handleEditProfile = () => {
    if (!profile) return

    setFormData({
      firstName: profile.firstName,
      lastName: profile.lastName,
      email: profile.email,
      bio: profile.bio,
      profileImageUrl: profile.profileImageUrl,
    })

    const savedAvatar = AVATAR_IDS.find((avatarId) => profile.profileImageUrl === `dicebear:${avatarId}`) ?? null

    setSelectedAvatarId(savedAvatar)
    setShowAvatarPicker(false)
    updateProfile.reset()
    setIsEditingProfile(true)
  }

  const handleEditAccount = () => {
    if (!profile) return

    setEmail(profile.email)
    setCurrentPassword("")
    setNewPassword("")
    setConfirmPassword("")
    setPasswordError("")

    setShowCurrentPassword(false)
    setShowNewPassword(false)
    setShowConfirmPassword(false)

    updateProfile.reset()
    changePassword.reset()
    setIsEditingAccount(true)
  }

  const handleChange = (event: ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => {
    const { name, value } = event.target

    setFormData((previous) => ({
      ...previous,
      [name]: value,
    }))
  }

  // Save personal information
  const handleProfileSubmit = (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault()

    updateProfile.mutate(
      {
        ...formData,
        bio: formData.bio?.trim() || null,
        profileImageUrl: selectedAvatarId ? `dicebear:${selectedAvatarId}` : formData.profileImageUrl,
      },
      {
        onSuccess: () => {
          setIsEditingProfile(false)
          setShowAvatarPicker(false)
        },
      },
    )
  }

  // Save email address
  const handleEmailSubmit = (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault()

    if (!profile) return

    updateProfile.mutate({
      firstName: profile.firstName,
      lastName: profile.lastName,
      email: email.trim(),
      bio: profile.bio,
      profileImageUrl: profile.profileImageUrl,
    })
  }

  // Change password
  const handlePasswordSubmit = (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault()
    setPasswordError("")

    if (newPassword.length < 12) {
      setPasswordError("Det nya lösenordet måste vara minst 12 tecken.")
      return
    }

    if (newPassword !== confirmPassword) {
      setPasswordError("De nya lösenorden matchar inte.")
      return
    }

    if (newPassword === currentPassword) {
      setPasswordError("Det nya lösenordet måste skilja sig från det nuvarande.")
      return
    }

    changePassword.mutate(
      {
        currentPassword,
        newPassword,
      },
      {
        onSuccess: () => {
          setCurrentPassword("")
          setNewPassword("")
          setConfirmPassword("")
          setPasswordError("")
          setShowCurrentPassword(false)
          setShowNewPassword(false)
          setShowConfirmPassword(false)
        },
      },
    )
  }

  const handleCancelProfile = () => {
    setIsEditingProfile(false)
    setShowAvatarPicker(false)
    setSelectedAvatarId(null)
    updateProfile.reset()
  }

  const handleCancelAccount = () => {
    setIsEditingAccount(false)
    setCurrentPassword("")
    setNewPassword("")
    setConfirmPassword("")
    setPasswordError("")

    setShowCurrentPassword(false)
    setShowNewPassword(false)
    setShowConfirmPassword(false)

    updateProfile.reset()
    changePassword.reset()
  }

  if (isLoading) {
    return <ProfileSkeleton />
  }

  if (isError || !profile) {
    return (
      <section className={styles.profilePage}>
        <ErrorState resource="profilen" />
      </section>
    )
  }

  const createdAt = new Date(profile.createdAt).toLocaleDateString("sv-SE", {
    year: "numeric",
    month: "long",
    day: "numeric",
  })

  return (
    <section className={styles.profilePage}>
      <header className={styles.pageHeader}>
        <h1>Min profil</h1>
        <p>Här kan du se dina profil- och kontouppgifter.</p>
      </header>

      {updateProfile.isSuccess && <SuccessMessage message="Ändringarna har sparats!" />}
      {changePassword.isSuccess && <SuccessMessage message="Lösenordet har ändrats!" />}

      {/* Profile header */}
      <div className={styles.profileHeader}>
        <div className={styles.avatarSection}>
          <UserAvatar
            size={96}
            profileImageUrl={
              isEditingProfile && selectedAvatarId ? `dicebear:${selectedAvatarId}` : profile.profileImageUrl
            }
          />

          {isEditingProfile && (
            <button
              type="button"
              className={styles.avatarButton}
              onClick={() => setShowAvatarPicker((previous) => !previous)}>
              <Pencil size={16} />
              {showAvatarPicker ? "Dölj avatarer" : "Byt profilbild"}
            </button>
          )}
        </div>

        <div className={styles.profileInfo}>
          <h2>
            {isEditingProfile
              ? `${formData.firstName} ${formData.lastName}`
              : `${profile.firstName} ${profile.lastName}`}
          </h2>

          <UserBadges
            userType={profile.userType}
            school={profile.school}
            programName={profile.programName}
            className={profile.className}
            programActive={profile.programActive}
            classActive={profile.classActive}
          />
        </div>

        {!isEditingProfile && (
          <button type="button" className={styles.editButton} onClick={handleEditProfile}>
            <Pencil size={17} />
            Redigera profil
          </button>
        )}
      </div>

      {/* Edit personal information */}
      {isEditingProfile ? (
        <div className={styles.profileCard}>
          <h3>Redigera personuppgifter</h3>
          <EditProfileForm
            formData={formData}
            selectedAvatarId={selectedAvatarId}
            showAvatarPicker={showAvatarPicker}
            onAvatarSelect={setSelectedAvatarId}
            onFieldChange={handleChange}
            errorMessage={updateProfile.isError ? updateProfile.error.message : null}
            isPending={updateProfile.isPending}
            onSubmit={handleProfileSubmit}
            onCancel={handleCancelProfile}
          />
        </div>
      ) : (
        <div className={styles.profileContent}>
          {/* Personal information */}
          <div className={styles.profileCard}>
            <h3>Om mig</h3>

            <p className={styles.bio}>{profile.bio || "Berätta lite om dig själv."}</p>
          </div>

          {/* Account information */}
          <div className={styles.profileCard}>
            <div className={styles.cardHeader}>
              <h3>Kontouppgifter</h3>

              {!isEditingAccount && (
                <button type="button" className={styles.editButton} onClick={handleEditAccount}>
                  <Pencil size={15} />
                  Ändra
                </button>
              )}
            </div>

            {isEditingAccount ? (
              <div className={styles.accountEditForms}>
                {/* Email */}
                <ChangeEmailForm
                  email={email}
                  currentEmail={profile.email}
                  onEmailChange={setEmail}
                  errorMessage={updateProfile.isError ? updateProfile.error.message : null}
                  isPending={updateProfile.isPending}
                  onSubmit={handleEmailSubmit}
                />

                <div className={styles.sectionDivider} />

                {/* Password */}
                <ChangePasswordForm
                  currentPassword={currentPassword}
                  onCurrentPasswordChange={setCurrentPassword}
                  newPassword={newPassword}
                  onNewPasswordChange={setNewPassword}
                  confirmPassword={confirmPassword}
                  onConfirmPasswordChange={setConfirmPassword}
                  showCurrentPassword={showCurrentPassword}
                  onToggleCurrentPassword={() => setShowCurrentPassword((previous) => !previous)}
                  showNewPassword={showNewPassword}
                  onToggleNewPassword={() => setShowNewPassword((previous) => !previous)}
                  showConfirmPassword={showConfirmPassword}
                  onToggleConfirmPassword={() => setShowConfirmPassword((previous) => !previous)}
                  validationError={passwordError}
                  serverError={changePassword.isError ? changePassword.error.message : null}
                  isPending={changePassword.isPending}
                  onSubmit={handlePasswordSubmit}
                />

                <div className={styles.sectionDivider} />

                <button type="button" className={styles.cancelButton} onClick={handleCancelAccount}>
                  Stäng
                </button>
              </div>
            ) : (
              <div className={styles.accountInfo}>
                <div className={styles.accountInfoItem}>
                  <Mail size={19} />
                  <div>
                    <span>E-postadress</span>
                    <p>{profile.email}</p>
                  </div>
                </div>

                <div className={styles.accountInfoItem}>
                  <CalendarDays size={19} />
                  <div>
                    <span>Kontot skapades</span>
                    <p>{createdAt}</p>
                  </div>
                </div>

                {profile.accessRole === AccessRole.ADMIN && (
                  <div className={styles.accountInfoItem}>
                    <ShieldCheck size={19} />
                    <div>
                      <span>Behörighetsroll</span>
                      <p>Administratör</p>
                    </div>
                  </div>
                )}
              </div>
            )}
          </div>
        </div>
      )}
    </section>
  )
}

export default MyProfilePage
