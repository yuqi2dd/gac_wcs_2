package com.worldline.wcs.base.jpa.letter;

import com.worldline.wcs.base.jpa.letter.CmLetterContent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CmLetterContentRepository extends JpaRepository<CmLetterContent, String>, JpaSpecificationExecutor<CmLetterContent> {
}
