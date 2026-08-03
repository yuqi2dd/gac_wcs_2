package com.worldline.wcs.base.jpa.outautoassign;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

/**
 * 导出/下载操作日志仓储。
 */
public interface ExportDownloadLogRepository
        extends JpaRepository<ExportDownloadLog, String>, JpaSpecificationExecutor<ExportDownloadLog> {

    /**
     * 取导出日志主键序列下一值。
     *
     * @return 序列字符串 ID
     */
    @Query(value = "select to_char(seq_export_download_log.nextval) from dual", nativeQuery = true)
    String nextId();
}
