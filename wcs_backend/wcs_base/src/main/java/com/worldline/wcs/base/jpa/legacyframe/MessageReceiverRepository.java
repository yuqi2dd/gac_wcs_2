package com.worldline.wcs.base.jpa.legacyframe;

import com.worldline.wcs.base.jpa.legacyframe.MessageReceiver;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface MessageReceiverRepository extends JpaRepository<MessageReceiver, Integer>, JpaSpecificationExecutor<MessageReceiver> {
}
