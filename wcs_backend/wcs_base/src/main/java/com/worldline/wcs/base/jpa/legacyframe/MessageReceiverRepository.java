package com.worldline.wcs.base.jpa.legacyframe;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

public interface MessageReceiverRepository
        extends JpaRepository<MessageReceiver, Integer>, JpaSpecificationExecutor<MessageReceiver> {

    /** 未读收件数量：is_sender is null 且 mread='N'。 */
    long countByReceiverAndIsSenderIsNullAndMsgRead(String receiver, String msgRead);

    /** 收件列表分页。 */
    Page<MessageReceiver> findByReceiverAndIsSenderIsNullOrderByMsgDescMrIdDesc(
            String receiver, Pageable pageable);

    /** 发件列表分页。 */
    Page<MessageReceiver> findByReceiverAndIsSenderOrderByMsgDescMrIdDesc(
            String receiver, String isSender, Pageable pageable);

    boolean existsByMsgAndReceiver(Integer msg, String receiver);

    Optional<MessageReceiver> findFirstByMsgAndReceiverAndIsSender(
            Integer msg, String receiver, String isSender);

    long countByMsg(Integer msg);

    List<MessageReceiver> findByMsgAndIsSenderIsNullOrderByMrIdAsc(Integer msg);

    @Query(value = "select HIBERNATE_SEQUENCE.nextval from dual", nativeQuery = true)
    Integer nextSequenceId();
}
