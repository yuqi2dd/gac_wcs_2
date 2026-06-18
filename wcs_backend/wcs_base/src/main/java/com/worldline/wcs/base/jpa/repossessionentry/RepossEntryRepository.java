package com.worldline.wcs.base.jpa.repossessionentry;

import com.worldline.wcs.base.jpa.repossessionentry.RepossEntry;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface RepossEntryRepository extends JpaRepository<RepossEntry, String>, JpaSpecificationExecutor<RepossEntry> {
    Optional<RepossEntry> findFirstByCaseId(String caseId);
}
