import type { SchoolName } from "../../../types/school/SchoolName.ts";
import type { UserType } from "../../../types/users/UserType.ts";
import { formatEducation } from "../../../utils/formatEducation.ts";

type UserBadgesProps = {
    userType: UserType;
    school: SchoolName | null;
    programName: string | null;
    className: string | null;
    programActive: boolean | null;
    classActive: boolean | null;
};

export default function UserBadges({
    userType,
    school,
    programName,
    className,
    programActive,
    classActive,
}: UserBadgesProps) {
    const schoolColor =
        school === "VH" ? "bg-(--color-vh-primary)" : "bg-(--color-th-primary)";

    const isEducationArchived =
        programActive === false || classActive === false;

    const programColor = isEducationArchived
        ? "bg-(--color-education-archived)"
        : school === "VH"
          ? "bg-(--color-vh-primary-light)"
          : "bg-(--color-th-primary-light)";

    return (
        <div className="flex flex-wrap items-center gap-2">
            {/* Användartyp */}
            <span className="inline-flex w-fit rounded-full bg-(--color-primary-soft) px-3 py-1 text-sm font-semibold text-(--color-primary)">
                {userType === "STUDENT" ? "Student" : "Lärare"}
            </span>

            {/* Skoltillhörighet */}
            {school && (
                <span
                    className={`inline-flex w-fit rounded-full px-3 py-1 text-sm font-semibold text-white ${schoolColor}`}
                    title={
                        school === "TH"
                            ? "Teknikhögskolan"
                            : "Vårdyrkeshögskolan"
                    }
                >
                    {school}
                </span>
            )}

            {/* Utbildning och klass */}
            {programName && (
                <span
                    className={`inline-flex w-fit max-w-full rounded-full px-3 py-1 text-sm font-semibold text-white wrap-break-word ${programColor}`}
                >
                    {formatEducation(programName, className)}
                </span>
            )}
        </div>
    );
}
