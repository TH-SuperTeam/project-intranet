package com.superteam.intranet.repository.school;

import com.superteam.intranet.model.school.School;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SchoolRepository extends JpaRepository<School, Long> {
}