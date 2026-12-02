import type { PublicUser } from "../../types/users/PublicUser.ts"
import type { User } from "../../types/users/User.ts"
import UserCard from "./UserCard.tsx"
import styles from "./Users.module.css"
import { ListSkeleton } from "../common/loaders/skeletons/ListSkeleton/ListSkeleton.tsx"
import ErrorState from "../common/errors/ErrorState/ErrorState.tsx"

interface UserListProps {
  users: (User | PublicUser)[]
  isPending: boolean
  isError: boolean
  hasActiveFilters: boolean
}

const UsersList = ({ users, isPending, isError, hasActiveFilters }: UserListProps) => {
  if (isPending) {
    return <ListSkeleton variant="user" />
  }

  if (isError) {
    return <ErrorState resource="användarna" />
  }

  if (users.length === 0) {
    return (
      <div className={styles.emptyState}>
        <h3>{hasActiveFilters ? "Inga matchande användare" : "Inga användare att visa"}</h3>
        <p>
          {hasActiveFilters
            ? "Det finns inga användare som matchar din sökning eller filtrering."
            : "Det finns inga användare att visa just nu."}
        </p>
      </div>
    )
  }

  return (
    <ul className={styles.usersList}>
      {users.map((user) => (
        <UserCard key={user.id} user={user} />
      ))}
    </ul>
  )
}

export default UsersList
