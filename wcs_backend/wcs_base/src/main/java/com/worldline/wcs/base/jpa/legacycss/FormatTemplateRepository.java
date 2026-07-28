package com.worldline.wcs.base.jpa.legacycss;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/** 格式/信函模板仓储。 */
public interface FormatTemplateRepository
        extends JpaRepository<FormatTemplate, String>, JpaSpecificationExecutor<FormatTemplate> {

    /** 按模板类型加载下拉选项，代码升序。 */
    List<FormatTemplate> findByTemplateTypeOrderByTemplateCodeAsc(String templateType);
}
