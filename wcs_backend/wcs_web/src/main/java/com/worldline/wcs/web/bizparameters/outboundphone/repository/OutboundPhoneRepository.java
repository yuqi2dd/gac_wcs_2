package com.worldline.wcs.web.bizparameters.outboundphone.repository;

import com.worldline.wcs.web.bizparameters.outboundphone.entity.OutboundPhone;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OutboundPhoneRepository extends JpaRepository<OutboundPhone, String>, JpaSpecificationExecutor<OutboundPhone> {

    boolean existsByPhoneNo(String phoneNo);

    boolean existsByPhoneNoAndSapIdNot(String phoneNo, String sapId);

    @Query("""
            select op
            from OutboundPhone op
            where op.isValid = 'Y'
            order by op.phoneNo asc
            """)
    List<OutboundPhone> findValidPhones();

    @Query("""
            select count(m)
            from OutboundPhoneCategoryMapping m
            where m.phoneNo = :phoneNo
            """)
    long countMappingsByPhoneNo(@Param("phoneNo") String phoneNo);
}
