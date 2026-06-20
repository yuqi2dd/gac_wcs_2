package com.worldline.wcs.base.jpa.legacyframe;

import com.worldline.wcs.base.jpa.legacyframe.ContentTemplate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ContentTemplateRepository extends JpaRepository<ContentTemplate, String>, JpaSpecificationExecutor<ContentTemplate> {

    List<ContentTemplate> findAllByOrderByContentTypeAscContentTemplateIdAsc();

    List<ContentTemplate> findByContentTypeOrderByContentTemplateIdAsc(String contentType);
}
