package com.worldline.wcs.base.jpa.writeoff;

import com.worldline.wcs.base.jpa.writeoff.Writeoffs;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface WriteoffsRepository extends JpaRepository<Writeoffs, String>, JpaSpecificationExecutor<Writeoffs> {
    Optional<Writeoffs> findFirstByCaseIdAndWriteOffFlag(String caseId, String writeOffFlag);

    Optional<Writeoffs> findFirstByCaseIdOrderByApprovedDateDesc(String caseId);

    /** 按合同 ID 取核销信息，用于核销后外包金额重算。 */
    Optional<Writeoffs> findFirstByContractId(Long contractId);
}
