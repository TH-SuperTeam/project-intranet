
package com.superteam.intranet.mapper.classroom;

import com.superteam.intranet.dto.classroom.ClassroomRequest;
import com.superteam.intranet.dto.classroom.ClassroomResponse;
import com.superteam.intranet.model.classroom.Classroom;

public class ClassroomMapper {

    // Entity -> Response DTO
    public static ClassroomResponse toResponse(Classroom classroom) {
        return new ClassroomResponse(
                classroom.getId(),
                classroom.getName()
        );
    }

    // Request DTO -> Entity
    public static Classroom toEntity(ClassroomRequest request) {
        Classroom classroom = new Classroom();

        classroom.setName(request.name());

        return classroom;
    }
}
