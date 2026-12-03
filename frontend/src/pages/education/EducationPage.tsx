import { useState } from "react"
import { Plus } from "lucide-react"
import { usePrograms } from "../../hooks/education/usePrograms.ts"
import { useAllClasses } from "../../hooks/education/useAllClasses.ts"
import { useSchools } from "../../hooks/education/useSchools.ts"
import { useProgramMutations } from "../../hooks/education/useProgramMutations.ts"
import { useProgramForm } from "../../hooks/education/useProgramForm.ts"
import { useSchoolClassForm } from "../../hooks/education/useSchoolClassForm.ts"
import { useEducationActions } from "../../hooks/education/useEducationActions.ts"
import { EducationSkeleton } from "../../components/common/loaders/skeletons/EducationSkeleton.tsx"
import ProgramCard from "../../components/education/ProgramCard.tsx"
import ProgramForm from "../../components/education/forms/ProgramForm.tsx"
import FormModal from "../../components/common/forms/FormModal.tsx"
import CreateButton from "../../components/common/buttons/CreateButton.tsx"
import EducationConfirmDialogs from "../../components/education/EducationConfirmDialogs.tsx"
import SchoolClassForm from "../../components/education/forms/SchoolClassForm.tsx"
import { useSchoolClassMutations } from "../../hooks/education/useSchoolClassMutations.ts"
import styles from "../../components/education/Education.module.css"
import ErrorState from "../../components/common/errors/ErrorState/ErrorState.tsx"

const schools = [
  { code: "TH", name: "Teknikhögskolan" },
  { code: "VH", name: "Vårdyrkeshögskolan" },
] as const

const EducationPage = () => {
  const [includeArchived, setIncludeArchived] = useState(false)

  const programsQuery = usePrograms(includeArchived)
  const classesQuery = useAllClasses(includeArchived)
  const schoolsQuery = useSchools()

  const programMutations = useProgramMutations()

  const {
    isProgramFormOpen,
    editingProgram,
    isFormPending,
    formError,
    openCreateProgram,
    openEditProgram,
    closeProgramForm,
    handleProgramSubmit,
  } = useProgramForm(programMutations)

  const schoolClassMutations = useSchoolClassMutations()

  const educationActions = useEducationActions(programMutations, schoolClassMutations)

  const { openArchiveDialog, openDeleteDialog } = educationActions

  const {
    isClassFormOpen,
    editingClass,
    defaultProgramId,
    isClassFormPending,
    classFormError,
    openCreateClass,
    openEditClass,
    closeClassForm,
    handleClassSubmit,
  } = useSchoolClassForm(schoolClassMutations)

  const programs = programsQuery.data ?? []
  const classes = classesQuery.data ?? []

  const isPending = programsQuery.isPending || classesQuery.isPending || schoolsQuery.isPending

  const isError = programsQuery.isError || classesQuery.isError || schoolsQuery.isError

  return (
    <section className={styles.educationPage}>
      <div className={styles.pageHeader}>
        <div>
          <h1>Utbildningar</h1>
          <p>Hantera skolornas utbildningsprogram och klasser.</p>
        </div>

        <div className={styles.headerActions}>
          <label className={styles.archiveFilter}>
            <input type="checkbox" checked={includeArchived} onChange={(e) => setIncludeArchived(e.target.checked)} />
            Visa arkiverade
          </label>

          <CreateButton onClick={openCreateProgram} disabled={schoolsQuery.isPending || schoolsQuery.isError}>
            <Plus size={18} />
            Skapa utbildning
          </CreateButton>
        </div>
      </div>

      {isPending ? (
        <EducationSkeleton />
      ) : isError ? (
        <ErrorState resource="utbildningar" />
      ) : (
        schools.map((school) => {
          const schoolPrograms = programs.filter((program) => program.school === school.code)

          return (
            <section key={school.code} className={styles.schoolSection}>
              <h2>{school.name}</h2>

              <div className={styles.programList}>
                {schoolPrograms.length === 0 ? (
                  <p className={styles.emptyPrograms}>Inga utbildningar att visa.</p>
                ) : (
                  schoolPrograms.map((program) => (
                    <ProgramCard
                      key={program.id}
                      program={program}
                      classes={classes.filter((schoolClass) => schoolClass.programId === program.id)}
                      onEdit={openEditProgram}
                      onCreateClass={openCreateClass}
                      onEditClass={openEditClass}
                      onToggleArchive={(program) =>
                        openArchiveDialog({
                          type: "program",
                          item: program,
                        })
                      }
                      onToggleClassArchive={(schoolClass) =>
                        openArchiveDialog({
                          type: "class",
                          item: schoolClass,
                        })
                      }
                      onDelete={(program) =>
                        openDeleteDialog({
                          type: "program",
                          item: program,
                        })
                      }
                      onDeleteClass={(schoolClass) =>
                        openDeleteDialog({
                          type: "class",
                          item: schoolClass,
                        })
                      }
                    />
                  ))
                )}
              </div>
            </section>
          )
        })
      )}

      {isProgramFormOpen && (
        <FormModal
          title={editingProgram ? "Redigera utbildning" : "Skapa utbildning"}
          onClose={closeProgramForm}
          isPending={isFormPending}>
          <ProgramForm
            key={editingProgram?.id ?? "create"}
            program={editingProgram}
            schools={schoolsQuery.data ?? []}
            isPending={isFormPending}
            errorMessage={formError}
            onSubmit={handleProgramSubmit}
            onCancel={closeProgramForm}
          />
        </FormModal>
      )}

      {isClassFormOpen && (
        <FormModal
          title={editingClass ? "Redigera klass" : "Skapa klass"}
          onClose={closeClassForm}
          isPending={isClassFormPending}>
          <SchoolClassForm
            key={editingClass?.id ?? "create"}
            schoolClass={editingClass}
            defaultProgramId={defaultProgramId}
            programs={programs}
            isPending={isClassFormPending}
            errorMessage={classFormError}
            onSubmit={handleClassSubmit}
            onCancel={closeClassForm}
          />
        </FormModal>
      )}

      <EducationConfirmDialogs actions={educationActions} />
    </section>
  )
}

export default EducationPage
