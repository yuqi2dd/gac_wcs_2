package com.worldline.wcs.base.jpa.tabpagelink;

import com.worldline.wcs.base.jpa.tabpagelink.TabPageLink;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface TabPageLinkRepository extends JpaRepository<TabPageLink, String>, JpaSpecificationExecutor<TabPageLink> {
}
