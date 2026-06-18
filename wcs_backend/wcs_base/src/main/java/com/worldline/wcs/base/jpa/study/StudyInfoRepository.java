package com.worldline.wcs.base.jpa.study;

import com.worldline.wcs.base.jpa.study.StudyInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface StudyInfoRepository extends JpaRepository<StudyInfo, String>, JpaSpecificationExecutor<StudyInfo> {
}
