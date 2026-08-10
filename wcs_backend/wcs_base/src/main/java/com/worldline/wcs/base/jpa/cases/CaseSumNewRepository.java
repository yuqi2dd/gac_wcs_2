package com.worldline.wcs.base.jpa.cases;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CaseSumNewRepository extends JpaRepository<CaseSumNew, String>, JpaSpecificationExecutor<CaseSumNew> {

    /**
     * 经销商名称变更后，同步案件汇总表中的经销商名称展示字段。
     *
     * @param dealerId   经销商主键
     * @param dealerName 新的经销商名称
     * @return 受影响行数
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update CaseSumNew c set c.dealerNme = :dealerName where c.dealerId = :dealerId")
    int updateDealerNameByDealerId(@Param("dealerId") String dealerId, @Param("dealerName") String dealerName);
}
