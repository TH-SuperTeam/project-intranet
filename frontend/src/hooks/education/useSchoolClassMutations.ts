import { useMutation, useQueryClient } from "@tanstack/react-query";
import {
    createClass,
    updateClass,
    archiveClass,
    restoreClass,
    deleteClass,
} from "../../services/school/schoolClassApi.ts";
import type { SchoolClassRequest } from "../../types/school/SchoolClassRequest.ts";

export const useSchoolClassMutations = () => {
    const queryClient = useQueryClient();

    const invalidateClasses = async () => {
        await queryClient.invalidateQueries({
            queryKey: ["classes"],
        });
    };

    const invalidateClassesAndUsers = async () => {
        await Promise.all([
            invalidateClasses(),
            queryClient.invalidateQueries({ queryKey: ["users"] }),
            queryClient.invalidateQueries({ queryKey: ["userProfile"] }),
            queryClient.invalidateQueries({ queryKey: ["myProfile"] }),
        ]);
    };

    const createMutation = useMutation({
        mutationFn: createClass,
        onSuccess: invalidateClasses,
    });

    const updateMutation = useMutation({
        mutationFn: ({
            id,
            schoolClass,
        }: {
            id: number;
            schoolClass: SchoolClassRequest;
        }) => updateClass(id, schoolClass),
        onSuccess: invalidateClassesAndUsers,
    });

    const archiveMutation = useMutation({
        mutationFn: archiveClass,
        onSuccess: invalidateClassesAndUsers,
    });

    const restoreMutation = useMutation({
        mutationFn: restoreClass,
        onSuccess: invalidateClassesAndUsers,
    });

    const deleteMutation = useMutation({
        mutationFn: deleteClass,
        onSuccess: invalidateClasses,
    });

    return {
        createMutation,
        updateMutation,
        archiveMutation,
        restoreMutation,
        deleteMutation,
    };
};
