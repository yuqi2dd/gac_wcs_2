package com.worldline.wcs.base.jpa.outboundphone;

import com.worldline.wcs.base.jpa.outboundphone.dto.OutboundPhoneCategoryMappingRow;
import com.worldline.wcs.base.jpa.outboundphone.OutboundPhoneCategoryMapping;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

public interface OutboundPhoneCategoryMappingRepository extends JpaRepository<OutboundPhoneCategoryMapping, String>, JpaSpecificationExecutor<OutboundPhoneCategoryMapping> {

    boolean existsByPhoneNoAndTaskCategoryId(String phoneNo, String taskCategoryId);

    @Query("""
            select new com.worldline.wcs.base.jpa.outboundphone.dto.OutboundPhoneCategoryMappingRow(
                m.id,
                m.taskCategoryId,
                tc.taskCategoryNameCn,
                tc.taskCategoryNameEn,
                m.phoneNo
            )
            from OutboundPhoneCategoryMapping m
            left join TaskCategory tc on tc.taskCategoryId = m.taskCategoryId
            order by m.taskCategoryId asc, m.phoneNo asc
            """)
    List<OutboundPhoneCategoryMappingRow> findMappingRows();
}
