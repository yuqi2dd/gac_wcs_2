package com.worldline.wcs.base.jpa.legacycc;

import com.worldline.wcs.base.jpa.legacycc.TmpTaskTypeAuth;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

public interface TmpTaskTypeAuthRepository extends JpaRepository<TmpTaskTypeAuth, String>, JpaSpecificationExecutor<TmpTaskTypeAuth> {

    boolean existsByTaskCategoryIdAndContentTemplateId(String taskCategoryId, String contentTemplateId);

    boolean existsByTaskCategoryIdAndContentTemplateIdAndIdNot(
            String taskCategoryId,
            String contentTemplateId,
            String id);

    boolean existsByContentTemplateId(String contentTemplateId);

    @Query(value = "select to_char(SEQ_TASKTYPE_AUTH.nextval) from dual", nativeQuery = true)
    String nextId();
}
