package com.worldline.wcs.base.jpa.legacycc;

import com.worldline.wcs.base.jpa.legacycc.AgentWhiteListItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AgentWhiteListItemRepository extends JpaRepository<AgentWhiteListItem, String>, JpaSpecificationExecutor<AgentWhiteListItem> {
}
