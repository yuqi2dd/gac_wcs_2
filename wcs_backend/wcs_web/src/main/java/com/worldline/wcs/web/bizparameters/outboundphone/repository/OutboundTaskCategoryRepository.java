package com.worldline.wcs.web.bizparameters.outboundphone.repository;

import com.worldline.wcs.web.bizparameters.taskcategory.entity.TaskCategory;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface OutboundTaskCategoryRepository extends JpaRepository<TaskCategory, String> {

    @Query("""
            select tc
            from TaskCategory tc
            where tc.caseTypeId = 'PHONE_COLL'
            order by tc.taskCategoryId asc
            """)
    List<TaskCategory> findPhoneCollTaskCategories();
}
