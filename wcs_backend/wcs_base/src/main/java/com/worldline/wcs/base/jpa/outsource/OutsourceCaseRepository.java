package com.worldline.wcs.base.jpa.outsource;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface OutsourceCaseRepository extends JpaRepository<OutsourceCase, String>, JpaSpecificationExecutor<OutsourceCase> {

    Optional<OutsourceCase> findFirstByCaseIdAndStatus(String caseId, String status);

    List<OutsourceCase> findByCaseIdIn(Collection<String> caseIds);

    /** 按任务定位外包案件（手工退案勾选值为 taskId）。 */
    Optional<OutsourceCase> findFirstByTaskId(String taskId);

    /** 按案件号兜底查找外包案件。 */
    Optional<OutsourceCase> findFirstByCaseId(String caseId);

    /** 按合同号查找当前外包案件（预派案创建/更新时复用）。 */
    Optional<OutsourceCase> findFirstByContractNo(String contractNo);

    /** 按案件号集合与状态批量加载（批量改岗位/退案日期/外包类型）。 */
    List<OutsourceCase> findByCaseIdInAndStatus(Collection<String> caseIds, String status);
}
