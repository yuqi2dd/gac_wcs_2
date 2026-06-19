package com.worldline.wcs.base.jpa.legacyframe;

import com.worldline.wcs.base.jpa.legacyframe.ContentType;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ContentTypeRepository extends JpaRepository<ContentType, String>, JpaSpecificationExecutor<ContentType> {

    List<ContentType> findByContentTypeIdNotOrderByContentTypeIdAsc(String contentTypeId);
}
