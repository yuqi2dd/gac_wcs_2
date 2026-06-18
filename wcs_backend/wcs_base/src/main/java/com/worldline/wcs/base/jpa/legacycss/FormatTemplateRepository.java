package com.worldline.wcs.base.jpa.legacycss;

import com.worldline.wcs.base.jpa.legacycss.FormatTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface FormatTemplateRepository extends JpaRepository<FormatTemplate, String>, JpaSpecificationExecutor<FormatTemplate> {
}
