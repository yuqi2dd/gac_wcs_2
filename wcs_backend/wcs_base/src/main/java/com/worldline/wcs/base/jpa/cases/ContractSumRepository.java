package com.worldline.wcs.base.jpa.cases;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ContractSumRepository extends JpaRepository<ContractSum, String>, JpaSpecificationExecutor<ContractSum> {

    Optional<ContractSum> findFirstByContractId(Long contractId);

    Optional<ContractSum> findFirstByCaseIdAndContractNo(String caseId, String contractNo);

    /** 按合同号取一条汇总记录（外包催收行动导入按合同定位案件）。 */
    Optional<ContractSum> findFirstByContractNo(String contractNo);

    /** 按案件号加载全部合同汇总（预派案按合同拆分）。 */
    List<ContractSum> findByCaseId(String caseId);
}
