package com.worldline.wcs.base.jpa.study;

import com.worldline.wcs.base.jpa.study.StudyPerson;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface StudyPersonRepository extends JpaRepository<StudyPerson, String>, JpaSpecificationExecutor<StudyPerson> {
}
