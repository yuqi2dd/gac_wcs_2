package com.worldline.wcs.web.bizparameters.tabpagelink.repository;

import com.worldline.wcs.web.bizparameters.tabpagelink.entity.TabPageLink;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface TabPageLinkRepository extends JpaRepository<TabPageLink, String>, JpaSpecificationExecutor<TabPageLink> {
}
