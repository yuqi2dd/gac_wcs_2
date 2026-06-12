package net.atos.wcs.batch.archive.handler;

import java.util.List;

/**
 * 归档处理器接口
 * 定义表归档和恢复的标准操作
 */
public interface ArchiveHandler {
    
    /**
     * 获取处理器名称
     */
    String getHandlerName();
    
    /**
     * 获取处理的表名
     */
    String getTableName();
    
    /**
     * 设置当前批次ID
     */
    void setCurrentBatchId(String batchId);

    /**
     * 对单个案件执行归档操作
     * 
     * @param caseId 案件ID
     * @param contractNo 合同号
     * @param contractId 合同ID
     * @return 是否成功
     */
    boolean archiveBySingleCase(String caseId, String contractNo, String contractId);

    /**
     * 对单个案件执行恢复操作
     * 
     * @param caseId 案件ID
     * @param contractNo 合同号
     * @param contractId 合同ID
     * @return 是否成功
     */
    boolean restoreBySingleCase(String caseId, String contractNo, String contractId);
}
