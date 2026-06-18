package com.worldline.wcs.base.jpa.tabpagelink.repository;

import com.worldline.wcs.base.jpa.tabpagelink.entity.TabPage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TabPageRepository extends JpaRepository<TabPage, String> {
}
