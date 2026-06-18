package com.worldline.wcs.base.jpa.telnbrmemo;

import com.worldline.wcs.base.jpa.telnbrmemo.TelnbrMemo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface TelnbrMemoRepository extends JpaRepository<TelnbrMemo, TelnbrMemoId>, JpaSpecificationExecutor<TelnbrMemo> {
}
