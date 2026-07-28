package com.worldline.wcs.base.jpa.legacycss;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

/**
 * 催收员坐席映射仓储。
 */
public interface UserAgentRepository extends JpaRepository<UserAgent, Integer>, JpaSpecificationExecutor<UserAgent> {

    /** 判断指定催收员是否已存在坐席映射。 */
    boolean existsByUserId(String userId);

    /**
     * 查询尚未建立坐席映射的系统用户 ID 列表，供新增页下拉使用。
     */
    @Query(
            value =
                    "SELECT u.USER_ID FROM SM_USER u WHERE u.USER_ID NOT IN (SELECT a.USER_ID FROM SM_USER_AGENT a) ORDER BY u.USER_ID",
            nativeQuery = true)
    List<String> findUnmappedUserIds();
}
