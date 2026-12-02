import { useState, type FormEvent } from "react"
import { useMutation } from "@tanstack/react-query"
import { useNavigate } from "react-router-dom"
import { useAuth } from "../../hooks/auth/useAuth.ts"
import styles from "../../components/auth/AuthPages.module.css"
import LoginForm from "../../components/auth/forms/LoginForm/LoginForm.tsx"
import Logo from "../../components/common/media/Logo.tsx"
import VHUnderline from "../../assets/logos/vh-underline.svg?react"
import VHCircle from "../../assets/logos/vh-circle.svg?react"
import VHNotes from "../../assets/logos/vh-notes.svg?react"
import VHHeart from "../../assets/logos/vh-heart.svg?react"
import { SchoolName } from "../../types/school/SchoolName.ts"
import { LoginError } from "../../services/auth/authApi.ts"
import { ShieldBan } from "lucide-react"

const LoginPage = () => {
  const [email, setEmail] = useState("")
  const [password, setPassword] = useState("")
  const [validationError, setValidationError] = useState("")
  const [showPassword, setShowPassword] = useState(false)
  const [showInactiveAccountModal, setShowInactiveAccountModal] = useState(false)

  const { loginUser } = useAuth()
  const navigate = useNavigate()

  const mutation = useMutation({
    mutationFn: loginUser,
    onSuccess: () => {
      setPassword("")
      navigate("/dashboard", { replace: true })
    },
    onError: (error) => {
      if (error instanceof LoginError && error.type === "ACCOUNT_INACTIVE") {
        setShowInactiveAccountModal(true)
      }
    },
  })

  const handleSubmit = (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault()
    setValidationError("")
    mutation.reset()
    setShowInactiveAccountModal(false)

    const trimmedEmail = email.trim()

    if (!trimmedEmail || !password) {
      setValidationError("Fyll i e-postadress och lösenord.")
      return
    }

    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/

    if (!emailRegex.test(trimmedEmail)) {
      setValidationError("Ange en giltig e-postadress.")
      return
    }

    mutation.mutate({
      email: trimmedEmail,
      password,
    })
  }

  return (
    <main className={styles.loginPage}>
      {/* Welcome section */}
      <section className={styles.welcomeSection}>
        <div className={styles.welcomeLogos}>
          <Logo school={SchoolName.TH} variant="horizontal" className={styles.thLogo} />
          <div className={styles.vhBrand}>
            <Logo school={SchoolName.VH} variant="horizontal" className={styles.vhLogo} />
            <VHUnderline className={styles.vhUnderline} aria-hidden="true" />
          </div>
          <div className={styles.welcomeDecoration} aria-hidden="true">
            {Array.from({ length: 36 }, (_, index) => (
              <span key={index} />
            ))}
          </div>
        </div>

        <div className={styles.welcomeContent}>
          <h1 className={styles.welcomeTitle}>
            Välkommen till{" "}
            <span className={styles.highlightWord}>
              ditt
              <VHCircle className={styles.wordCircle} aria-hidden="true" preserveAspectRatio="none" />
            </span>{" "}
            skolintranät
          </h1>
          <p className={styles.welcomeText}>
            Här hittar du nyheter, information och smarta verktyg som förenklar din vardag på skolan.
          </p>
        </div>
        <div className={styles.vhDecorations} aria-hidden="true">
          <VHNotes className={styles.vhNotes} />
          <VHHeart className={styles.vhHeart} />
        </div>
      </section>

      {/* Login section */}
      <section className={styles.formSection}>
        <div className={styles.formDecoration} aria-hidden="true" />

        <div className={styles.loginCard}>
          <div className={styles.cardHeader}>
            <div className={styles.loginLogos}>
              <Logo school={SchoolName.TH} variant="stacked" className={styles.loginThLogo} />
              <Logo school={SchoolName.VH} variant="stacked" className={styles.loginVhLogo} />
            </div>

            <h2 className={styles.formTitle}>Logga in</h2>
            <p className={styles.formDescription}>Använd ditt skolkonto för att logga in.</p>
          </div>

          <LoginForm
            email={email}
            onEmailChange={setEmail}
            password={password}
            onPasswordChange={setPassword}
            showPassword={showPassword}
            onTogglePassword={() => setShowPassword((previous) => !previous)}
            validationError={validationError}
            serverError={
              mutation.error instanceof LoginError && mutation.error.type === "SERVICE_UNAVAILABLE"
                ? "Det går inte att nå tjänsten just nu. Vänligen försök igen senare."
                : mutation.error instanceof LoginError && mutation.error.type === "INVALID_CREDENTIALS"
                  ? "Fel e-postadress eller lösenord."
                  : null
            }
            isPending={mutation.isPending}
            onSubmit={handleSubmit}
          />
        </div>

        {showInactiveAccountModal && (
          <div className={styles.modalOverlay}>
            <section
              className={styles.accountModal}
              role="alertdialog"
              aria-modal="true"
              aria-labelledby="inactiveAccountTitle"
              aria-describedby="inactiveAccountDescription">
              <ShieldBan size={30} />
              <h2 id="inactiveAccountTitle">Kontot är inaktivt</h2>
              <p id="inactiveAccountDescription">Ditt konto är inte aktivt. Kontakta en administratör för hjälp.</p>
              <button type="button" className={styles.modalButton} onClick={() => setShowInactiveAccountModal(false)}>
                Stäng
              </button>
            </section>
          </div>
        )}
      </section>
    </main>
  )
}

export default LoginPage
