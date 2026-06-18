package com.worldline.wcs.base.jpa.cases;

import com.worldline.wcs.base.jpa.cases.ContractSum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ContractSumRepository extends JpaRepository<ContractSum, String>, JpaSpecificationExecutor<ContractSum> {
}
