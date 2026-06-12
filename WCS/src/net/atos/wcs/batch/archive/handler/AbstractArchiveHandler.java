package net.atos.wcs.batch.archive.handler;

import net.atos.wcs.batch.GacBatchConstants;
import net.atos.wcs.entity.archive.SmArchiveCaseDetail;
import org.apache.log4j.Logger;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.utils.BeanUtils;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 抽象归档处理器基类
 * 提供通用的归档处理逻辑，减少重复代码
 * 子类只需要实现实体类相关的抽象方法即可
 */
public abstract class AbstractArchiveHandler implements ArchiveHandler, GacBatchConstants {

    protected final Logger logger = Logger.getLogger(this.getClass());

    // 归档状态常量
    protected static final String ARCHIVE_STATUS_SUCCESS = "SUCCESS";
    protected static final String ARCHIVE_STATUS_FAIL = "FAILED";
    protected static final String ARCHIVE_STATUS_PARTIAL = "PARTIAL";
    protected static final String ARCHIVE_STATUS_RUNNING = "RUNNING";

    protected static final String ARCHIVE_FLAG = "ARCHIVE";
    protected static final String RESTORE_FLAG = "RESTORE";

    private static final ThreadLocal<String> ARCHIVE_TYPE_CONTEXT = new ThreadLocal<String>();
    private static final ThreadLocal<String> RESTORE_TYPE_CONTEXT = new ThreadLocal<String>();

    protected static final int DATA_BATCH_SIZE = 1000;
    protected static final int MAX_RETRY_COUNT = 3;

    private static final ExecutorService ASYNC_RESTORE_DELETE_EXECUTOR = Executors.newFixedThreadPool(3);

    protected String currentBatchId;

    @Override
    public void setCurrentBatchId(String batchId) {
        this.currentBatchId = batchId;
    }

    /**
     * 通用的单案件归档实现
     * 子类无需重写此方法，除非有特殊逻辑
     */
    @Override
    public boolean archiveBySingleCase(String caseId, String contractNo, String contractId) {
        logger.info("开始归档案件: " + caseId + ", 表: " + getTableName());

        // 确定归档类型（由调用方显式设置）
        String archiveType = determineArchiveType();

        int retryCount = 0;
        while (retryCount < MAX_RETRY_COUNT) {
            try {
                // 1. 查询待归档数据（传递所有参数，由子类根据 caseIdFieldPath 选择使用哪个）
                List<?> archivedDatas = findArchiveDataByCase(caseId, contractNo, contractId);
                if (archivedDatas == null || archivedDatas.isEmpty()) {
                    logger.info("案件 " + caseId + " 在表 " + getTableName() + " 中没有数据，跳过归档");
                    recordCaseArchiveDetail(caseId, contractNo, contractId, true, "无数据，跳过归档", archiveType, 0);
                    return true;
                }

                // 2. 执行归档操作（事务处理）
                boolean success = executeArchiveTransaction(archivedDatas, caseId);

                if (success) {
                    recordCaseArchiveDetail(caseId, contractNo, contractId, true, "归档成功", archiveType, archivedDatas.size());
                    logger.info("案件 " + caseId + " 在表 " + getTableName() + " 归档成功");
                    return true;
                }

                retryCount++;
                if (retryCount < MAX_RETRY_COUNT) {
                    logger.warn("案件 " + caseId + "归档失败，准备第 " + (retryCount + 1) + " 次重试");
                    // 等待2秒后重试
                    Thread.sleep(2000);
                } else {
                    // 达到最大重试次数，记录失败详情
                    recordCaseArchiveDetail(caseId, contractNo, contractId, false, "重试 " + MAX_RETRY_COUNT + " 次后仍然失败", archiveType, 0);
                    logger.error("案件 " + caseId + " 在表 " + getTableName() + " 归档失败，已达最大重试次数，跳过此表继续处理");
                    return false;
                }

            } catch (Exception e) {
                retryCount++;
                logger.error("案件 " + caseId + "归档第 " + retryCount + " 次尝试失败", e);

                if (retryCount >= MAX_RETRY_COUNT) {
                    recordCaseArchiveDetail(caseId, contractNo, contractId, false, "重试 " + MAX_RETRY_COUNT + " 次后仍然失败: " + e.getMessage(), archiveType, 0);
                    logger.error("案件 " + caseId + " 在归档表 " + getTableName() + " 失败，已达最大重试次数，跳过此表继续处理", e);
                    return false; // 返回失败，但不抛出异常
                }

                try {
                    Thread.sleep(2000); // 等待2秒后重试
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("重试等待被中断", ie);
                }
            }
        }

        return false;
    }

    /**
     * 通用的单案件恢复实现
     * 子类无需重写此方法，除非有特殊逻辑
     */
    @Override
    public boolean restoreBySingleCase(String caseId, String contractNo, String contractId) {
        logger.info("开始恢复案件: " + caseId + ", 表: " + getTableName());

        // 确定恢复类型（由调用方显式设置）
        String restoreType = determineRestoreType();

        int retryCount = 0;
        while (retryCount < MAX_RETRY_COUNT) {
            try {
                // 1. 查询归档库中的数据（传递所有参数，由子类根据 caseIdFieldPath 选择使用哪个）
                List<?> archivedDatas = findRestoreDataByCase(caseId, contractNo, contractId);
                if (archivedDatas == null || archivedDatas.isEmpty()) {
                    logger.info("案件 " + caseId + " 在归档库表 " + getTableName() + " 中没有数据，跳过恢复");
                    // 记录恢复详细信息（无数据）
                    recordCaseRestoreDetail(caseId, contractNo, contractId, true, "无归档数据", restoreType, 0);
                    return true;
                }

                // 2. 执行恢复操作（事务处理）
                boolean success = executeRestoreTransaction(archivedDatas, caseId);

                if (success) {
                    logger.info("案件 " + caseId + " 在表 " + getTableName() + " 恢复成功");
                    // 记录恢复详细信息（成功）
                    recordCaseRestoreDetail(caseId, contractNo, contractId, true, "恢复成功", restoreType, archivedDatas.size());
                    return true;
                }

                retryCount++;
                if (retryCount < MAX_RETRY_COUNT) {
                    logger.warn("案件 " + caseId + "恢复失败，准备第 " + (retryCount + 1) + " 次重试");
                    Thread.sleep(2000); // 等待2秒后重试
                } else {
                    // 达到最大重试次数，记录失败详情
                    recordCaseRestoreDetail(caseId, contractNo, contractId, false, "重试 " + MAX_RETRY_COUNT + " 次后仍然失败", restoreType, 0);
                    logger.error("案件 " + caseId + " 在表 " + getTableName() + " 恢复失败，已达最大重试次数，跳过此表继续处理");
                    return false;
                }

            } catch (Exception e) {
                retryCount++;
                logger.error("案件 " + caseId + " 恢复第 " + retryCount + " 次尝试失败", e);

                if (retryCount >= MAX_RETRY_COUNT) {
                    // 记录恢复详细信息（失败）
                    recordCaseRestoreDetail(caseId, contractNo, contractId, false, "恢复失败: " + e.getMessage(), restoreType, 0);
                    logger.error("案件 " + caseId + " 在恢复表 " + getTableName() + " 失败，已达最大重试次数，跳过此表继续处理", e);
                    return false; // 返回失败，但不抛出异常
                }

                try {
                    Thread.sleep(2000); // 等待2秒后重试
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("重试等待被中断", ie);
                }
            }
        }

        return false;
    }


    /**
     * 通用的归档事务处理
     */
    private boolean executeArchiveTransaction(final List<?> archivedDatas, final String caseId) {
        try {
            HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
                public Object doInHibernate(Session session) throws HibernateException {
                    for (Object archivedData : archivedDatas) {
                        // 输出当前对象的所有字段值（用于调试）
                        //logEntityFields(archivedData, "归档数据");

                        try {
                            // 1. 创建归档副本
                            Object archiveCopy = createArchiveCopy(archivedData);

                            // 2. 保存到归档库
                            saveToArchiveDatabase(archiveCopy);

                            // 3. 删除生产库数据
                            if (needsRefreshBeforeDelete()) {
                                // 通过主键重新查询实体，确保在当前会话中
                                Object freshEntity = HibernateTemplateEx.getInstance().get(archivedData.getClass(), getEntityId(archivedData));
                                if (freshEntity != null) {
                                    HibernateTemplateEx.getInstance().delete(freshEntity);
                                }
                            } else {
                                HibernateTemplateEx.getInstance().delete(archivedData);
                            }
                            // 4. 记录调试日志
                            logger.debug("案件 " + caseId + " 事务处理成功");

                        } catch (Exception e) {
                            logger.error("案件 " + caseId + " 事务处理失败", e);
                            throw new HibernateException("事务处理失败", e);
                        }
                    }
                    return Boolean.TRUE;
                }
            });


            return Boolean.TRUE;

        } catch (Exception e) {
            logger.error("案件 " + caseId + " 执行归档事务失败", e);
            return false;
        }
    }

    /**
     * 通用的恢复事务处理
     */
    private boolean executeRestoreTransaction(final List<?> archivedDatas, final String caseId) {
        try {
            HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
                public Object doInHibernate(Session session) throws HibernateException {
                    for (Object archivedData : archivedDatas) {
                        // 输出当前对象的所有字段值（用于调试）
                        //logEntityFields(archivedData, "恢复数据");

                        try {
                            // 1. 创建恢复副本
                            Object restoreCopy = createRestoreCopy(archivedData);

                            // 2. 保存到生产库
                            saveToProductionDatabase(restoreCopy);

                            // 3. 删除归档库数据
                            if (needsRefreshBeforeDelete()) {
                                // 通过主键重新查询实体，确保在当前会话中
                                Object freshEntity = HibernateTemplateEx.getInstanceBackup().get(archivedData.getClass(), getEntityId(archivedData));
                                if (freshEntity != null) {
                                    HibernateTemplateEx.getInstanceBackup().delete(freshEntity);
                                }
                            } else {
                                HibernateTemplateEx.getInstanceBackup().delete(archivedData);
                            }

                            logger.debug("案件 " + caseId + " 恢复事务处理成功");

                        } catch (Exception e) {
                            logger.error("案件 " + caseId + " 恢复事务处理失败", e);
                            throw new HibernateException("恢复事务处理失败", e);
                        }
                    }
                    return Boolean.TRUE;
                }
            });


            return Boolean.TRUE;

        } catch (Exception e) {
            logger.error("案件 " + caseId + " 执行归档事务失败", e);
            return false;
        }
    }

    /**
     * 通用的BeanUtils对象拷贝方法
     */
    protected Object createCopyWithBeanUtils(Object original, Class<?> targetClass) {
        try {
            Object copy = targetClass.newInstance();
            BeanUtils.copyProperties(original, copy);
            return copy;
        } catch (Exception e) {
            throw new RuntimeException("创建对象副本失败", e);
        }
    }

    /**
     * 记录案件归档详细信息
     */
    protected void recordCaseArchiveDetail(String caseId, String contractNo, String contractId, boolean isSuccess, String remark) {
        recordCaseArchiveDetail(caseId, contractNo, contractId, isSuccess, remark, null, null);
    }

    /**
     * 记录案件归档详细信息（完整版本）
     */
    protected void recordCaseArchiveDetail(String caseId, String contractNo, String contractId,
                                           boolean isSuccess, String remark, String archiveType, Integer recordCount) {
        try {
            String status = isSuccess ? ARCHIVE_STATUS_SUCCESS : ARCHIVE_STATUS_FAIL;
            createCaseArchiveDetail(caseId, contractId, contractNo, getTableName(), ARCHIVE_FLAG,
                    remark, archiveType, recordCount, status);
        } catch (Exception e) {
            logger.error("记录案件归档详细信息失败: " + caseId, e);
        }
    }

    /**
     * 记录案件恢复详细信息
     */
    protected void recordCaseRestoreDetail(String caseId, String contractNo, String contractId,
                                           boolean isSuccess, String remark, String restoreType, Integer recordCount) {
        try {
            String status = isSuccess ? ARCHIVE_STATUS_SUCCESS : ARCHIVE_STATUS_FAIL;
            createCaseArchiveDetail(caseId, contractId, contractNo, getTableName(), RESTORE_FLAG,
                    remark, restoreType, recordCount, status);
        } catch (Exception e) {
            logger.error("记录案件恢复详细信息失败: " + caseId, e);
        }
    }

    protected String recordCaseRestoreDetailWithStatus(String caseId, String contractNo, String contractId,
                                                       String remark, String restoreType, Integer recordCount,
                                                       String status) {
        try {
            return createCaseArchiveDetailRecord(caseId, contractId, contractNo, getTableName(), RESTORE_FLAG,
                    remark, restoreType, recordCount, status);
        } catch (Exception e) {
            logger.error("记录案件恢复中间状态失败: " + caseId, e);
            return null;
        }
    }

    protected void submitAsyncRestoreCleanupTask(final String taskName, final Runnable task) {
        ASYNC_RESTORE_DELETE_EXECUTOR.submit(new Runnable() {
            public void run() {
                try {
                    task.run();
                } catch (Throwable t) {
                    logger.error("异步恢复清理任务执行失败: " + taskName, t);
                }
            }
        });
    }

    /**
     * 确定恢复类型（由调用方显式设置）
     */
    protected String determineRestoreType() {
        String type = RESTORE_TYPE_CONTEXT.get();
        return type != null ? type : "BATCH";
    }

    /**
     * 确定归档类型（由调用方显式设置）
     */
    protected String determineArchiveType() {
        String type = ARCHIVE_TYPE_CONTEXT.get();
        return type != null ? type : "BATCH";
    }

    public static void setArchiveType(String archiveType) {
        ARCHIVE_TYPE_CONTEXT.set(archiveType);
    }

    public static void clearArchiveType() {
        ARCHIVE_TYPE_CONTEXT.remove();
    }

    public static void setRestoreType(String restoreType) {
        RESTORE_TYPE_CONTEXT.set(restoreType);
    }

    public static void clearRestoreType() {
        RESTORE_TYPE_CONTEXT.remove();
    }

    /**
     * 创建案件归档明细
     */
    protected void createCaseArchiveDetail(String caseId, String contractId, String contractNo,
                                           String tableName, String archiveRestoreFlag, String remark,
                                           String restoreType, Integer recordCount, String status) {
        createCaseArchiveDetailRecord(caseId, contractId, contractNo, tableName, archiveRestoreFlag,
                remark, restoreType, recordCount, status);
    }

    protected String createCaseArchiveDetailRecord(String caseId, String contractId, String contractNo,
                                                   String tableName, String archiveRestoreFlag, String remark,
                                                   String restoreType, Integer recordCount, String status) {
        SmArchiveCaseDetail detail = new SmArchiveCaseDetail();
        detail.setCaseId(caseId);
        detail.setContractId(contractId);
        detail.setContractNo(contractNo);
        detail.setArchiveRestoreFlag(archiveRestoreFlag);
        detail.setArchiveRestoreDate(new Date());
        detail.setTableName(tableName);
        detail.setDatabaseName("WCS_ARCHIVE");
        detail.setBatchId(currentBatchId);
        detail.setRestoreType(restoreType);
        detail.setArchiveRestoreRecordCount(recordCount);
        detail.setStatus(status); // 设置状态字段
        detail.setCreateTime(new Date());
        detail.setUpdateTime(new Date());
        detail.setRemark(truncateRemark(remark));

        HibernateTemplateEx.getInstance().save(detail);
        return detail.getId();
    }

    protected void updateCaseArchiveDetail(final String detailId, final String remark,
                                           final Integer recordCount, final String status) {
        if (detailId == null || detailId.length() == 0) {
            logger.warn("更新案件归档明细失败: detailId为空");
            return;
        }

        try {
            HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
                public Object doInHibernate(Session session) throws HibernateException {
                    SmArchiveCaseDetail detail = (SmArchiveCaseDetail) session.get(SmArchiveCaseDetail.class, detailId);
                    if (detail == null) {
                        logger.warn("未找到待更新的案件归档明细, detailId=" + detailId);
                        return null;
                    }

                    detail.setStatus(status);
                    detail.setArchiveRestoreRecordCount(recordCount);
                    detail.setRemark(truncateRemark(remark));
                    detail.setUpdateTime(new Date());
                    return null;
                }
            });
        } catch (Exception e) {
            logger.error("更新案件归档明细失败, detailId=" + detailId, e);
        }
    }

    protected String truncateRemark(String remark) {
        // Oracle VARCHAR2(500) 是按字节计算，中文字符占3字节，所以最多166个字符 (500/3≈166)
        // 为安全起见，截断到160个字符
        if (remark != null && remark.length() > 160) {
            return remark.substring(0, 160);
        }
        return remark;
    }

    @Override
    public String toString() {
        return getHandlerName() + "[表:" + getTableName() + "]";
    }

    // ============== 抽象方法，子类必须实现 ==============

    /**
     * 查询指定案件的待归档数据
     *
     * @param caseId     案件ID
     * @param contractNo 合同号
     * @param contractId 合同ID
     * @return 待归档数据列表
     */
    protected abstract List<?> findArchiveDataByCase(String caseId, String contractNo, String contractId);

    /**
     * 查询指定案件的待恢复数据（从归档库）
     *
     * @param caseId     案件ID
     * @param contractNo 合同号
     * @param contractId 合同ID
     * @return 待恢复数据列表
     */
    protected abstract List<?> findRestoreDataByCase(String caseId, String contractNo, String contractId);

    /**
     * 创建归档副本
     * 子类实现具体的归档逻辑（如设置特殊标记等）
     */
    protected abstract Object createArchiveCopy(Object original);

    /**
     * 创建恢复副本
     * 子类实现具体的恢复逻辑（如恢复特殊标记等）
     */
    protected abstract Object createRestoreCopy(Object archived);

    /**
     * 保存到归档库
     * 某些实体可能需要特殊的保存逻辑，由子类实现
     */
    protected abstract void saveToArchiveDatabase(Object entity);

    /**
     * 保存到生产库
     * 某些实体可能需要特殊的保存逻辑，由子类实现
     */
    protected abstract void saveToProductionDatabase(Object entity);

    /**
     * 获取实体的主键值
     */
    protected abstract Serializable getEntityId(Object entity);

    /**
     * 输出实体对象的所有字段值（用于调试）
     * 使用反射获取所有字段及其值
     *
     * @param entity 实体对象
     * @param prefix 日志前缀（如"归档数据"或"恢复数据"）
     */
    protected void logEntityFields(Object entity, String prefix) {
        if (entity == null) {
            logger.info(prefix + ": null");
            return;
        }

        try {
            StringBuilder sb = new StringBuilder();
            sb.append("\n========== ").append(prefix).append(" [").append(entity.getClass().getSimpleName()).append("] ==========\n");

            // 使用反射获取所有字段
            java.lang.reflect.Field[] fields = entity.getClass().getDeclaredFields();
            for (java.lang.reflect.Field field : fields) {
                try {
                    field.setAccessible(true);
                    Object value = field.get(entity);

                    // 格式化输出字段名和值
                    sb.append("  ").append(field.getName()).append(" = ");

                    if (value == null) {
                        sb.append("null");
                    } else if (value instanceof String) {
                        sb.append("\"").append(value).append("\"");
                    } else if (value instanceof java.util.Date) {
                        sb.append(new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format((java.util.Date) value));
                    } else if (value instanceof java.util.Collection) {
                        sb.append("[Collection, size=").append(((java.util.Collection) value).size()).append("]");
                    } else if (value instanceof java.util.Map) {
                        sb.append("[Map, size=").append(((java.util.Map) value).size()).append("]");
                    } else {
                        // 对于其他类型，检查是否是实体对象（避免递归输出关联对象的所有字段）
                        String valueStr = value.toString();
                        if (valueStr.length() > 100) {
                            sb.append(valueStr.substring(0, 100)).append("...");
                        } else {
                            sb.append(valueStr);
                        }
                    }
                    sb.append("\n");

                } catch (Exception e) {
                    sb.append("  ").append(field.getName()).append(" = [无法访问: ").append(e.getMessage()).append("]\n");
                }
            }

            sb.append("========================================\n");
            logger.info(sb.toString());

        } catch (Exception e) {
            logger.error("输出实体字段失败: " + e.getMessage(), e);
        }
    }

    /**
     * 是否需要先查后删
     * 默认不需要先查后删
     */
    protected boolean needsRefreshBeforeDelete() {
        return false;
    }
}