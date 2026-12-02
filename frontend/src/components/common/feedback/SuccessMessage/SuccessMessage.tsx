import { useEffect } from "react"
import styles from "./SuccessMessage.module.css"

type SuccessMessageProps = {
  message: string
  onDismiss?: () => void
}

const SuccessMessage = ({ message, onDismiss }: SuccessMessageProps) => {
  useEffect(() => {
    if (!message || !onDismiss) return

    const timeoutId = window.setTimeout(onDismiss, 5000)
    return () => window.clearTimeout(timeoutId)
  }, [message, onDismiss])

  if (!message) return null

  return (
    <p className={styles.success} role="status">
      {message}
    </p>
  )
}

export default SuccessMessage
