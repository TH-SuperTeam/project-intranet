import { GraduationCap, Plus } from "lucide-react";
import type { Program } from "../../types/school/Program.ts";
import type { SchoolClass } from "../../types/school/SchoolClass.ts";
import SchoolClassRow from "./SchoolClassRow.tsx";
import EditButton from "../common/buttons/EditButton.tsx";
import CreateButton from "../common/buttons/CreateButton.tsx";
import ArchiveButton from "../common/buttons/ArchiveButton.tsx";
import DeleteButton from "../common/buttons/DeleteButton.tsx";
import styles from "./Education.module.css";

type ProgramCardProps = {
    program: Program;
    classes: SchoolClass[];
    onEdit: (program: Program) => void;
    onCreateClass: (programId: number) => void;
    onEditClass: (schoolClass: SchoolClass) => void;
    onToggleArchive: (program: Program) => void;
    onToggleClassArchive: (schoolClass: SchoolClass) => void;
    onDelete: (program: Program) => void;
    onDeleteClass: (schoolClass: SchoolClass) => void;
};

const ProgramCard = ({
    program,
    classes,
    onEdit,
    onCreateClass,
    onEditClass,
    onToggleArchive,
    onToggleClassArchive,
    onDelete,
    onDeleteClass,
}: ProgramCardProps) => {
    return (
        <article className={styles.programCard}>
            <div className={styles.programHeader}>
                <GraduationCap size={24} />

                <div className={styles.programInfo}>
                    <h3>{program.name}</h3>

                    <span className={styles.classCount}>
                        {classes.length}{" "}
                        {classes.length === 1 ? "klass" : "klasser"}
                    </span>
                </div>

                <span
                    className={
                        program.isActive
                            ? styles.activeStatus
                            : styles.archivedStatus
                    }
                >
                    {program.isActive ? "Aktiv" : "Arkiverad"}
                </span>

                <div className={styles.rowActions}>
                    <EditButton iconOnly onClick={() => onEdit(program)} />

                    <ArchiveButton
                        isActive={program.isActive}
                        onClick={() => onToggleArchive(program)}
                    />

                    {!program.isActive && (
                        <DeleteButton
                            iconOnly
                            onClick={() => onDelete(program)}
                        />
                    )}
                </div>
            </div>

            <div className={styles.classList}>
                {classes.length === 0 ? (
                    <p className={styles.emptyClasses}>
                        Inga klasser att visa.
                    </p>
                ) : (
                    classes.map((schoolClass) => (
                        <SchoolClassRow
                            key={schoolClass.id}
                            schoolClass={schoolClass}
                            isProgramActive={program.isActive}
                            onEdit={onEditClass}
                            onToggleArchive={onToggleClassArchive}
                            onDelete={onDeleteClass}
                        />
                    ))
                )}
            </div>

            {program.isActive && (
                <div className={styles.programActions}>
                    <CreateButton onClick={() => onCreateClass(program.id)}>
                        <Plus size={16} />
                        Lägg till klass
                    </CreateButton>
                </div>
            )}
        </article>
    );
};

export default ProgramCard;
