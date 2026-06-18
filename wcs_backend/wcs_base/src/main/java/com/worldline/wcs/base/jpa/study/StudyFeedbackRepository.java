package com.worldline.wcs.base.jpa.study;

import com.worldline.wcs.base.jpa.study.StudyFeedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface StudyFeedbackRepository extends JpaRepository<StudyFeedback, String>, JpaSpecificationExecutor<StudyFeedback> {
}
