package com.worldline.wcs.base.jpa.collectioncode;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CollectionCodeRepository extends JpaRepository<CollectionCode, String>, JpaSpecificationExecutor<CollectionCode> {

    /** 按催收代码名称查找，例如手工退案 USQT。 */
    Optional<CollectionCode> findFirstByCollectionCodeName(String collectionCodeName);
}

