package com.worldline.wcs.base.jpa.collectioncode;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

public interface CustCollectionRepository extends JpaRepository<CustCollection, String>, JpaSpecificationExecutor<CustCollection> {

    /** 生成催收记录主键，对齐旧 CommonIDGenerator(SEQ_CUST_COLLECTION)。 */
    @Query(value = "select to_char(SEQ_CUST_COLLECTION.nextval) from dual", nativeQuery = true)
    String nextId();
}
