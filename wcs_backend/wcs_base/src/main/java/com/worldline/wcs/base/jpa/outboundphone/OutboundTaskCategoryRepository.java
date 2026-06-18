package com.worldline.wcs.base.jpa.outboundphone;

import com.worldline.wcs.base.jpa.taskcategory.TaskCategory;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

public interface OutboundTaskCategoryRepository extends JpaRepository<TaskCategory, String>, JpaSpecificationExecutor<TaskCategory> {

    @Query("""
            select tc
            from TaskCategory tc
            where tc.caseTypeId = 'PHONE_COLL'
            order by tc.taskCategoryId asc
            """)
    List<TaskCategory> findPhoneCollTaskCategories();
}
