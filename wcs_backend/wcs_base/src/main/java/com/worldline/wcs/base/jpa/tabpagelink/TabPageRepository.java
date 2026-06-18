package com.worldline.wcs.base.jpa.tabpagelink;

import com.worldline.wcs.base.jpa.tabpagelink.TabPage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface TabPageRepository extends JpaRepository<TabPage, String>, JpaSpecificationExecutor<TabPage> {
}
