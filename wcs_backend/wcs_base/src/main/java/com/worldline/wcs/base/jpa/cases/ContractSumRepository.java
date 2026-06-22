package com.worldline.wcs.base.jpa.cases;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ContractSumRepository extends JpaRepository<ContractSum, String>, JpaSpecificationExecutor<ContractSum> {

    Optional<ContractSum> findFirstByContractId(Long contractId);

    Optional<ContractSum> findFirstByCaseIdAndContractNo(String caseId, String contractNo);
}
