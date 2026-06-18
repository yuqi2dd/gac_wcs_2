package com.worldline.wcs.base.jpa.assesscompany;

import com.worldline.wcs.base.jpa.assesscompany.AssessCompany;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AssessCompanyRepository extends JpaRepository<AssessCompany, String>, JpaSpecificationExecutor<AssessCompany> {
}
