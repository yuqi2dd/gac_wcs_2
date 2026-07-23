package com.worldline.wcs.base.jpa.legacyframe;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MessageReplyRepository
        extends JpaRepository<MessageReply, Integer>, JpaSpecificationExecutor<MessageReply> {

    List<MessageReply> findByMessageOrderByReplyTimeAsc(Integer message);

    void deleteByMessage(Integer message);

    /** 发件人打开详情时，将该消息下回复标为已读。 */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update MessageReply r
               set r.msgRead = 'Y'
             where r.message = :messageId
            """)
    int markReadByMessageId(@Param("messageId") Integer messageId);
}
