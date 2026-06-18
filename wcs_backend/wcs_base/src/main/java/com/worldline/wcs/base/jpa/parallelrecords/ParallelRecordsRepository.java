package com.worldline.wcs.base.jpa.parallelrecords;

import com.worldline.wcs.base.jpa.parallelrecords.ParallelRecords;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ParallelRecordsRepository extends JpaRepository<ParallelRecords, String>, JpaSpecificationExecutor<ParallelRecords> {
}
