package net.atos.wcs.archive;

import net.atos.wcs.batch.archive.handler.ArchiveHandlerRegistry;
import net.atos.wcs.batch.archive.handlerjdbc.ArchiveHandlerInitializer;
import net.atos.wcs.entity.archive.SmArchiveCaseStatus;
import net.atos.wcs.entity.cases.CaseSumNew;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.PreparedStatementSetter;
import org.springframework.jdbc.core.RowCallbackHandler;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.EntityManager;
import workbench.core.web.DaoWebAction;
import workbench.exceptions.global.exceptions.Exceptions;

import java.io.IOException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 归档恢复WebAction
 * 提供手工恢复功能，包括WCS库数据恢复和中间库BP表同步
 */
public class ArchiveRestoreWebAction extends DaoWebAction {
    private static final Logger logger = Logger.getLogger(ArchiveRestoreWebAction.class);

    /**
     * 手工归档功能
     * 同时执行WCS库数据归档
     */
    public Object actManualArchive() {
        this.validateAuth_forWCS();
        String caseId = request("caseId").stringValue();

        logger.info("综合手工归档 - 案件ID: " + caseId);

        // 参数验证
        if (StringUtils.isBlank(caseId)) {
            this.setTransientVar("errorMsg", "请提供案件ID");
            return success();
        }
        CaseSumNew casesum = (CaseSumNew) EntityManager.get(CaseSumNew.class, caseId);
        String contractNo = casesum.getContractNo();
        String contractId = String.valueOf(casesum.getContractId());
        if (!"N".equals(casesum.getDisplayFlag()) || !"N".equals(casesum.getSmeFlag())) {
            logger.error("案件 " + caseId + "未出催，不可进行归档操作");
            this.setTransientVar("errorMsg", "归档前置校验失败: 未出催不可进行归档操作");
            return success();
        }

        try {
            StringBuilder resultMsg = new StringBuilder();
            boolean hasError = false;

            // 1. 执行WCS库数据归档
            try {
                boolean wcsResult = executeSingleWcsArchive(caseId, contractNo, contractId);
                if (wcsResult) {
                    resultMsg.append("WCS库数据归档成功; ");
                } else {
                    resultMsg.append("WCS库数据归档失败; ");
                    hasError = true;
                }
            } catch (Exception e) {
                resultMsg.append("WCS库数据归档异常: ").append(e.getMessage()).append("; ");
                hasError = true;
                logger.error("WCS库数据归档异常", e);
            }

            // 2. 设置返回结果
            if (hasError) {
                this.setTransientVar("errorMsg", "综合手工归档部分失败: " + resultMsg.toString());
            } else {
                this.setTransientVar("successMsg", "综合手工归档成功: " + resultMsg.toString());
            }

            return success();

        } catch (Exception e) {
            logger.error("综合手工归档异常", e);
            this.setTransientVar("errorMsg", "综合手工归档异常: " + e.getMessage());
            return success();
        }
    }

    /**
     * AJAX恢复接口：恢复成功后前端跳转，失败提示
     */
    public Object actAjaxRestoreCase() {
        String caseId = request("caseId").stringValue();
        String contractNo = request("contractNo").stringValue();

        logger.info("AJAX恢复 - 合同号: " + contractNo + ", 案件ID: " + caseId);

        RestoreResult result = executeManualFullRestoreInternal(caseId);
        String json = "{\"success\":" + result.isSuccess()
                + ",\"message\":\"" + escapeJson(result.getMessage()) + "\"}";
        this.setTransientVar("ajaxString", json);
        return success();
    }

    /**
     * 综合手工恢复功能
     * 同时执行WCS库数据恢复和中间库BP表同步
     */
    public Object actManualFullRestore() {
        this.validateAuth_forWCS();
        String contractId = request("contractId").stringValue();
        String contractNo = request("contractNo").stringValue();
        String caseId = request("caseId").stringValue();

        logger.info("综合手工恢复 - 合同ID: " + contractId + ", 合同号: " + contractNo + ", 案件ID: " + caseId);

        RestoreResult result = executeManualFullRestoreInternal(caseId);
        if (result.isSuccess()) {
            this.setTransientVar("successMsg", result.getMessage());
        } else {
            this.setTransientVar("errorMsg", result.getMessage());
        }
        return success();
    }


    /**
     * 综合手工恢复核心逻辑（供页面提交与AJAX接口复用）
     */
    private RestoreResult executeManualFullRestoreInternal(String caseId) {
        // 参数验证
        if (StringUtils.isBlank(caseId)) {
            return RestoreResult.fail("请提供案件ID");
        }

        try {
            StringBuilder resultMsg = new StringBuilder();
            boolean hasError = false;

            // 1. 执行WCS库数据恢复
            try {
                SmArchiveCaseStatus caseInfo = findCaseInfoForRestore(caseId);
                if (caseInfo != null) {
                    String validationResult = validateCaseForRestore(caseInfo);
                    if (validationResult == null) {
                        boolean wcsResult = executeSingleWcsRestore(caseInfo);
                        if (wcsResult) {
                            resultMsg.append("WCS库数据恢复成功; ");
                        } else {
                            resultMsg.append("WCS库数据恢复失败; ");
                            hasError = true;
                        }
                    } else {
                        resultMsg.append("WCS库数据恢复跳过: ").append(validationResult).append("; ");
                    }
                } else {
                    resultMsg.append("WCS库数据恢复跳过: 未找到归档案件信息; ");
                }
            } catch (Exception e) {
                resultMsg.append("WCS库数据恢复异常: ").append(e.getMessage()).append("; ");
                hasError = true;
                logger.error("WCS库数据恢复异常", e);
            }

            // 2. 执行BP表同步（参考actManualBpDataSync逻辑）
            try {
                // 通过案件信息获取合同ID
                SmArchiveCaseStatus caseInfo = findCaseInfoForRestore(caseId);
                if (caseInfo != null && StringUtils.isNotBlank(caseInfo.getContractId())) {
                    // 先通过合同获取BP_ID列表
                    List<String> bpIds = getBpIdsFromContract(caseInfo.getContractId());
                    if (bpIds != null && !bpIds.isEmpty()) {
                        // 然后和actManualBpDataSync一样的逻辑
                        BpSyncResult syncResult = executeBpDataSync(bpIds);
                        if (syncResult.isAllSuccess()) {
                            resultMsg.append("BP表同步成功，处理BP_ID数量: ").append(bpIds.size()).append(", 同步记录总数: ").append(syncResult.getTotalRecords()).append("; ");

                            // BP表同步后，刷新CMS客户信息（电话/地址/邮箱）
                            try {
                                CmsCustomerSyncResult cmsResult = syncCmsCustomerInfo(bpIds);
                                if (cmsResult.isAllSuccess()) {
                                    resultMsg.append("CMS客户信息刷新成功，电话/地址/邮箱共写入: ")
                                            .append(cmsResult.getTotalRecords()).append(" 条; ");
                                } else {
                                    resultMsg.append("\n\n CMS客户信息刷新部分失败: ")
                                            .append(cmsResult.getErrorMessage()).append("; ");
                                    hasError = true;
                                }
                            } catch (Exception cmsEx) {
                                resultMsg.append("CMS客户信息刷新异常: ").append(cmsEx.getMessage()).append("; ");
                                hasError = true;
                                logger.error("CMS客户信息刷新异常", cmsEx);
                            }
                        } else {
                            resultMsg.append("\n\n BP表同步部分失败: ").append(syncResult.getErrorMessage()).append("; ");
                            hasError = true;
                        }
                    } else {
                        resultMsg.append("BP表同步跳过: 未找到该合同对应的BP_ID; ");
                    }
                } else {
                    resultMsg.append("BP表同步跳过: 未找到合同信息; ");
                }
            } catch (Exception e) {
                resultMsg.append("BP表同步异常: ").append(e.getMessage()).append("; ");
                hasError = true;
                logger.error("BP表同步异常", e);
            }

            if (hasError) {
                return RestoreResult.fail("综合手工恢复部分失败: " + resultMsg.toString());
            }
            return RestoreResult.ok("综合手工恢复成功: " + resultMsg.toString());

        } catch (Exception e) {
            logger.error("综合手工恢复异常", e);
            return RestoreResult.fail("综合手工恢复异常: " + e.getMessage());
        }
    }


    /**
     * 手工同步BP数据操作
     * 根据输入的BP_ID列表，先删除WCSMD库中对应数据，再从WCSMD_OLF库同步数据
     */
    public Object actManualBpDataSync() {
        this.validateAuth_forBP();
        String bpIds = request("bpIds").stringValue();

        logger.info("手工同步BP数据操作 - BP_ID列表: " + bpIds);

        // 参数验证
        if (StringUtils.isBlank(bpIds)) {
            this.setTransientVar("errorMsg", "请输入BP_ID");
            return success();
        }

        try {
            // 解析BP_ID列表
            String[] bpIdArray = bpIds.split(",");
            List<String> validBpIds = new ArrayList<String>();

            for (int i = 0; i < bpIdArray.length; i++) {
                String bpId = bpIdArray[i].trim();
                if (StringUtils.isNotBlank(bpId) && isNumeric(bpId)) {
                    validBpIds.add(bpId);
                }
            }

            if (validBpIds.isEmpty()) {
                this.setTransientVar("errorMsg", "请输入有效的BP_ID（只能包含数字）");
                return success();
            }

            logger.info("解析得到有效BP_ID数量: " + validBpIds.size() + ", 列表: " + validBpIds);

            // 执行BP数据同步
            BpSyncResult syncResult = executeBpDataSync(validBpIds);

            // 设置返回结果
            if (syncResult.isAllSuccess()) {
                StringBuilder successMsgBuilder = new StringBuilder();
                successMsgBuilder.append("BP数据同步成功 - 处理BP_ID数量: ").append(validBpIds.size())
                        .append(", 同步记录总数: ").append(syncResult.getTotalRecords());

                // BP表同步后，刷新CMS客户信息（电话/地址/邮箱）
                try {
                    CmsCustomerSyncResult cmsResult = syncCmsCustomerInfo(validBpIds);
                    if (cmsResult.isAllSuccess()) {
                        successMsgBuilder.append("; CMS客户信息刷新成功，电话/地址/邮箱共写入: ")
                                .append(cmsResult.getTotalRecords()).append(" 条");
                        this.setTransientVar("successMsg", successMsgBuilder.toString());
                        logger.info(successMsgBuilder.toString());
                    } else {
                        successMsgBuilder.append("; \n\n CMS客户信息刷新部分失败: ")
                                .append(cmsResult.getErrorMessage());
                        this.setTransientVar("errorMsg", successMsgBuilder.toString());
                        logger.error(successMsgBuilder.toString());
                    }
                } catch (Exception cmsEx) {
                    successMsgBuilder.append("; CMS客户信息刷新异常: ").append(cmsEx.getMessage());
                    this.setTransientVar("errorMsg", successMsgBuilder.toString());
                    logger.error("CMS客户信息刷新异常", cmsEx);
                }
            } else {
                // 构建更详细的错误信息
                StringBuilder detailedErrorMsg = new StringBuilder();
                detailedErrorMsg.append("BP数据同步部分失败 - 处理BP_ID: ").append(validBpIds);

                // 添加成功和失败的统计
                int successCount = 0;
                int failedCount = 0;
                StringBuilder successTables = new StringBuilder();
                StringBuilder failedTables = new StringBuilder();

                for (Map.Entry<String, Integer> entry : syncResult.getTableResults().entrySet()) {
                    String tableName = entry.getKey();
                    Integer count = entry.getValue();
                    if (count >= 0) {
                        successCount++;
                        if (successTables.length() > 0) successTables.append(", ");
                        successTables.append(tableName).append("(").append(count).append("条)");
                    } else {
                        failedCount++;
                        if (failedTables.length() > 0) failedTables.append(", ");
                        failedTables.append(tableName);
                    }
                }

                detailedErrorMsg.append("\n 成功同步: ").append(successCount).append("张表 [").append(successTables).append("]");
                detailedErrorMsg.append("\n\n 失败同步: ").append(failedCount).append("张表 [").append(failedTables).append("]");
                detailedErrorMsg.append("\n\n 详细错误: ").append(syncResult.getErrorMessage());

                String errorMsg = detailedErrorMsg.toString();
                this.setTransientVar("errorMsg", errorMsg);
                logger.error(errorMsg);
            }

            return success();

        } catch (Exception e) {
            logger.error("手工同步BP数据异常", e);
            this.setTransientVar("errorMsg", "手工同步BP数据异常: " + e.getMessage());
            return success();
        }
    }


    /**
     * 根据提供的参数查找案件信息用于恢复
     */
    private SmArchiveCaseStatus findCaseInfoForRestore(String caseId) {
        try {
            StringBuilder hql = new StringBuilder();
            hql.append("FROM SmArchiveCaseStatus s WHERE ");
            List params = new ArrayList();

            if (StringUtils.isNotBlank(caseId)) {
                hql.append("s.caseId = ?");
                params.add(caseId);
                return (SmArchiveCaseStatus) HibernateTemplateEx.getInstance()
                        .findOneByHql(new SQL(hql.toString(), params));
            }

            return null;
        } catch (Exception e) {
            logger.error("查找案件信息失败", e);
            return null;
        }
    }

    /**
     * 验证案件是否可以恢复
     */
    private String validateCaseForRestore(SmArchiveCaseStatus caseInfo) {
        if (caseInfo == null) {
            return "案件信息不存在";
        }

        String lastFlag = caseInfo.getLastArchiveRestoreFlag();
        String restoreStatus = caseInfo.getRestoreStatus();

        if (!"ARCHIVE".equals(lastFlag)
                && !("RESTORE".equals(lastFlag) && !"SUCCESS".equals(restoreStatus))) {
            return "该案件最后一次恢复已成功，无法重复恢复";
        }

        if (!"SUCCESS".equals(caseInfo.getArchiveStatus())) {
            return "该案件归档状态不是成功，无法恢复";
        }

        // 可以添加更多验证规则
        return null;
    }


    /**
     * 根据合同ID获取BP_ID列表
     * 参考批量同步的BP白名单逻辑
     */
    private List<String> getBpIdsFromContract(String contractId) {
        try {
            logger.info("根据合同ID获取BP_ID列表 - 合同ID: " + contractId);

            // 与批次白名单口径对齐：合同直连BP + BP_RELATIONSHIP扩展BP。
            final StringBuilder sql = new StringBuilder();
            sql.append("SELECT DISTINCT x.BUSINESS_PARTNER_ID ");
            sql.append("FROM (");
            sql.append("  SELECT cb.BUSINESS_PARTNER_ID ");
            sql.append("  FROM CONTRACT_BP cb ");
            sql.append("  WHERE cb.CONTRACT_ID = ? ");
            sql.append("  UNION ALL ");
            sql.append("  SELECT CASE ");
            sql.append("           WHEN br.BP_PRIMARY_ID = cs.BUSINESS_PARTNER_ID THEN br.BP_SECONDARY_ID ");
            sql.append("           ELSE br.BP_PRIMARY_ID ");
            sql.append("         END AS BUSINESS_PARTNER_ID ");
            sql.append("  FROM CM_CASE_SUM cs ");
            sql.append("  INNER JOIN BP_RELATIONSHIP br ");
            sql.append("    ON (br.BP_PRIMARY_ID = cs.BUSINESS_PARTNER_ID OR br.BP_SECONDARY_ID = cs.BUSINESS_PARTNER_ID) ");
            sql.append("  WHERE cs.CONTRACT_ID = ? ");
            sql.append(") x ");
            sql.append("WHERE x.BUSINESS_PARTNER_ID IS NOT NULL");

            final List<String> bpIds = new ArrayList<String>();
            JdbcTemplateEx.getInstance().query(
                    sql.toString(),
                    new PreparedStatementSetter() {
                        public void setValues(PreparedStatement ps) throws SQLException {
                            ps.setString(1, contractId);
                            ps.setString(2, contractId);
                        }
                    },
                    new RowCallbackHandler() {
                        public void processRow(ResultSet rs) throws SQLException {
                            String bpId = rs.getString(1);
                            if (StringUtils.isNotBlank(bpId)) {
                                bpIds.add(bpId);
                            }
                        }
                    }
            );

            logger.info("从合同ID " + contractId + " 获取到BP_ID数量: " + bpIds.size() + ", 列表: " + bpIds);
            return bpIds;

        } catch (Exception e) {
            logger.error("根据合同ID获取BP_ID列表失败 - 合同ID: " + contractId, e);
            return null;
        }
    }


    /**
     * 执行单笔WCS库数据归档
     * 复用批量归档的逻辑，差异：只处理一个案件，归档方式记录为"MANUAL"
     */
    private boolean executeSingleWcsArchive(String caseId, String contractNo, String contractId) {
        try {
            logger.info("开始执行单笔WCS库数据归档 - 案件ID: " + caseId);

            // 1. 生成批次ID
            String batchId = new SimpleDateFormat("yyyyMMddHHmmssSSS").format(new Date()) + "_MANUAL_ARCHIVE";

            // 2. 初始化处理器并获取归档处理器注册表，设置批次ID
            ArchiveHandlerInitializer.initializeHandlers();
            ArchiveHandlerRegistry registry = ArchiveHandlerRegistry.getInstance();
            registry.setCurrentBatchId(batchId);
            registry.setArchiveType("MANUAL");

            logger.info("注册的归档处理器数量: " + registry.getHandlerCount());

            // 3. 执行单案件归档
            ArchiveHandlerRegistry.ArchiveResult result = registry.executeArchiveBySingleCase(
                    caseId, contractNo, contractId);

            // 4. 根据结果更新案件状态
            if (result.isAllSuccess()) {
                updateCaseArchiveStatusSuccess(caseId, contractNo, contractId);
                logger.info("单笔WCS库数据归档成功 - 案件ID: " + caseId);
                return true;
            } else {
                updateCaseArchiveStatusFailed(caseId, contractNo, contractId, "手工归档部分失败: " + result.toString());
                logger.error("单笔WCS库数据归档失败 - 案件ID: " + caseId + ", 原因: " + result.toString());
                return false;
            }

        } catch (Exception e) {
            logger.error("执行单笔WCS库数据归档异常 - 案件ID: " + caseId, e);
            try {
                updateCaseArchiveStatusFailed(caseId, contractNo, contractId, "手工归档异常: " + e.getMessage());
            } catch (Exception updateEx) {
                logger.error("更新归档状态失败", updateEx);
            }
            return false;
        }
    }

    /**
     * 执行单笔WCS库数据恢复
     * 复用批量恢复的逻辑，差异：只处理一个案件，恢复方式记录为"MANUAL"
     */
    private boolean executeSingleWcsRestore(SmArchiveCaseStatus caseInfo) {
        try {
            logger.info("开始执行单笔WCS库数据恢复 - 案件ID: " + caseInfo.getCaseId());

            // 1. 生成批次ID
            String batchId = new SimpleDateFormat("yyyyMMddHHmmssSSS").format(new Date()) + "_MANUAL_RESTORE";

            // 2. 初始化处理器并获取归档处理器注册表，设置批次ID
            ArchiveHandlerInitializer.initializeHandlers();
            ArchiveHandlerRegistry registry = ArchiveHandlerRegistry.getInstance();
            registry.setCurrentBatchId(batchId);
            registry.setRestoreType("MANUAL");

            logger.info("注册的恢复处理器数量: " + registry.getHandlerCount());

            // 3. 执行单案件恢复（复用批量恢复逻辑）
            ArchiveHandlerRegistry.RestoreResult result = registry.executeRestoreBySingleCase(
                    caseInfo.getCaseId(), caseInfo.getContractNo(), caseInfo.getContractId());

            // 4. 根据结果更新案件状态
            if (result.isAllSuccess()) {
                updateCaseRestoreStatusSuccess(caseInfo);
                logger.info("单笔WCS库数据恢复成功 - 案件ID: " + caseInfo.getCaseId());
                return true;
            } else {
                updateCaseRestoreStatusFailed(caseInfo, "手工恢复部分失败: " + result.toString());
                logger.error("单笔WCS库数据恢复失败 - 案件ID: " + caseInfo.getCaseId() + ", 原因: " + result.toString());
                return false;
            }

        } catch (Exception e) {
            logger.error("执行单笔WCS库数据恢复异常 - 案件ID: " + caseInfo.getCaseId(), e);
            try {
                updateCaseRestoreStatusFailed(caseInfo, "手工恢复异常: " + e.getMessage());
            } catch (Exception updateEx) {
                logger.error("更新恢复状态失败", updateEx);
            }
            return false;
        }
    }


    /**
     * 更新案件归档状态为成功
     */
    private void updateCaseArchiveStatusSuccess(String caseId, String contractNo, String contractId) {
        try {
            // 查找或创建案件归档状态记录
            SmArchiveCaseStatus caseInfo = findOrCreateCaseStatus(caseId, contractNo, contractId);

            caseInfo.setLastArchiveRestoreFlag("ARCHIVE");
            caseInfo.setArchiveStatus("SUCCESS");

            Date date = new Date();
            caseInfo.setLastArchiveTime(date);
            caseInfo.setUpdateTime(date);
            caseInfo.setRemark("手工归档成功");

            HibernateTemplateEx.getInstance().saveOrUpdate(caseInfo);
            logger.info("更新案件归档状态为成功 - 案件ID: " + caseId);

        } catch (Exception e) {
            logger.error("更新案件归档状态失败", e);
            throw new RuntimeException("更新案件归档状态失败", e);
        }
    }

    /**
     * 更新案件归档状态为失败
     */
    private void updateCaseArchiveStatusFailed(String caseId, String contractNo, String contractId, String errorMsg) {
        try {
            // 查找或创建案件归档状态记录
            SmArchiveCaseStatus caseInfo = findOrCreateCaseStatus(caseId, contractNo, contractId);

            caseInfo.setLastArchiveRestoreFlag("ARCHIVE");
            caseInfo.setArchiveStatus("FAILED");
            Date date = new Date();
            caseInfo.setLastArchiveTime(date);
            caseInfo.setUpdateTime(date);
            errorMsg = "手工归档失败: " + errorMsg;
            if (errorMsg != null && errorMsg.length() > 500) {
                caseInfo.setRemark(errorMsg.substring(0, 500));
            } else {
                caseInfo.setRemark(errorMsg);
            }
            HibernateTemplateEx.getInstance().saveOrUpdate(caseInfo);
            logger.info("更新案件归档状态为失败 - 案件ID: " + caseId);

        } catch (Exception e) {
            logger.error("更新案件归档状态失败", e);
        }
    }

    /**
     * 查找或创建案件状态记录
     */
    private SmArchiveCaseStatus findOrCreateCaseStatus(String caseId, String contractNo, String contractId) {
        try {
            // 先尝试查找现有记录
            SmArchiveCaseStatus caseStatus = findCaseInfoForRestore(caseId);
            if (caseStatus != null) {
                return caseStatus;
            }

            // 如果不存在，创建新记录
            caseStatus = new SmArchiveCaseStatus();
            caseStatus.setCaseId(caseId);
            caseStatus.setContractId(contractId);
            caseStatus.setContractNo(contractNo);
            Date date = new Date();
            caseStatus.setArchiveRestoreDate(date);
            caseStatus.setCreateTime(date);
            caseStatus.setUpdateTime(date);
            return caseStatus;

        } catch (Exception e) {
            logger.error("查找或创建案件状态记录失败", e);
            throw new RuntimeException("查找或创建案件状态记录失败", e);
        }
    }

    /**
     * 更新案件恢复状态为成功
     * 复用批量恢复的逻辑，但标记恢复方式为手工
     */
    private void updateCaseRestoreStatusSuccess(SmArchiveCaseStatus caseInfo) {
        try {
            caseInfo.setLastArchiveRestoreFlag("RESTORE");
            caseInfo.setRestoreStatus("SUCCESS");
            caseInfo.setLastRestoreTime(new Date());
            caseInfo.setUpdateTime(new Date());
            caseInfo.setRemark("手工恢复成功");
            caseInfo.setRestoreType("MANUAL");  // 设置为手工恢复

            HibernateTemplateEx.getInstance().saveOrUpdate(caseInfo);
            logger.info("更新案件恢复状态为成功 - 案件ID: " + caseInfo.getCaseId());

        } catch (Exception e) {
            logger.error("更新案件恢复状态失败", e);
            throw new RuntimeException("更新案件恢复状态失败", e);
        }
    }

    /**
     * 更新案件恢复状态为失败
     */
    private void updateCaseRestoreStatusFailed(SmArchiveCaseStatus caseInfo, String errorMsg) {
        try {
            caseInfo.setLastArchiveRestoreFlag("RESTORE");
            caseInfo.setRestoreStatus("FAILED");
            caseInfo.setLastRestoreTime(new Date());
            caseInfo.setUpdateTime(new Date());
            errorMsg = "手工恢复失败: " + errorMsg;
            if (errorMsg != null && errorMsg.length() > 500) {
                caseInfo.setRemark(errorMsg.substring(0, 500));
            } else {
                caseInfo.setRemark(errorMsg);
            }
            HibernateTemplateEx.getInstance().saveOrUpdate(caseInfo);
            logger.info("更新案件恢复状态为失败 - 案件ID: " + caseInfo.getCaseId());

        } catch (Exception e) {
            logger.error("更新案件恢复状态失败", e);
        }
    }


    /**
     * 构建BP表针对单个合同的过滤HQL
     * 基于批量同步的HQL构建逻辑，但针对单个合同
     */
    private String buildBpTableFilterHqlForContract(String tableName, String contractId) {
        StringBuilder hql = new StringBuilder();
        String entityClassName = getEntityClassName(tableName);

        if (entityClassName == null) {
            return null;
        }

        hql.append("FROM ").append(entityClassName).append(" e ");
        hql.append("WHERE ");

        // 根据不同表构建不同的过滤条件 - 使用if-else替代switch(String)
        if ("BP_EMAIL".equals(tableName)) {
            hql.append("e.businessPartnerId IN (SELECT BUSINESS_PARTNER_ID FROM PM_SYSNC_BP_TEMP)");
        } else if ("BP_BANK".equals(tableName)) {
            hql.append("e.businessPartnerId IN (SELECT BUSINESS_PARTNER_ID FROM PM_SYSNC_BP_TEMP)");
        } else if ("BP_EMPLOYMENT".equals(tableName)) {
            hql.append("e.id.bpSecondaryId IN (SELECT BUSINESS_PARTNER_ID FROM PM_SYSNC_BP_TEMP)");
        } else if ("BP_INDIVIDUAL".equals(tableName)) {
            hql.append("e.businessPartnerId IN (SELECT BUSINESS_PARTNER_ID FROM PM_SYSNC_BP_TEMP)");
        } else if ("BP_MAIN".equals(tableName)) {
            hql.append("e.businessPartnerId IN (SELECT BUSINESS_PARTNER_ID FROM PM_SYSNC_BP_TEMP)");
        } else if ("BP_PHONE".equals(tableName)) {
            hql.append("e.id.bpMain.businessPartnerId IN (SELECT BUSINESS_PARTNER_ID FROM PM_SYSNC_BP_TEMP)");
        } else if ("BP_OTHR_CNCT_PRSN".equals(tableName)) {
            hql.append("e.businessPartnerId IN (SELECT BUSINESS_PARTNER_ID FROM PM_SYSNC_BP_TEMP)");
        } else {
            logger.warn("未知的BP表: " + tableName);
            return null;
        }

        return hql.toString();
    }


    /**
     * 获取实体类名
     * 复用批量同步的映射逻辑
     */
    private String getEntityClassName(String tableName) {
        if ("BP_EMAIL".equals(tableName)) {
            return "GacBpEmail";
        } else if ("BP_BANK".equals(tableName)) {
            return "GacBpBank";
        } else if ("BP_EMPLOYMENT".equals(tableName)) {
            return "GacBpEmployment";
        } else if ("BP_INDIVIDUAL".equals(tableName)) {
            return "GacBpIndividual";
        } else if ("BP_MAIN".equals(tableName)) {
            return "GacBpMain";
        } else if ("BP_PHONE".equals(tableName)) {
            return "GacBpPhone";
        } else if ("BP_OTHR_CNCT_PRSN".equals(tableName)) {
            return "GacBpOthrCnctPrsn";
        } else {
            return null;
        }
    }


    /**
     * 执行BP数据同步
     */
    private BpSyncResult executeBpDataSync(List<String> bpIds) {
        BpSyncResult result = new BpSyncResult();

        try {
            // 定义需要同步的BP表
            String[] BP_TABLES = {"BP_EMAIL", "BP_EMPLOYMENT", "BP_INDIVIDUAL", "BP_MAIN", "BP_BANK", "BP_PHONE", "BP_OTHR_CNCT_PRSN"};

            int totalRecords = 0;
            StringBuilder errorMessages = new StringBuilder();

            // 对每张表执行同步
            for (int i = 0; i < BP_TABLES.length; i++) {
                String tableName = BP_TABLES[i];
                try {
                    logger.info("开始同步表: " + tableName);

                    // 从 WCSMD_OLF 流式读取，并通过 JDBC 批量写入 WCSMD。
                    int syncedCount = syncBpDataFromWcsmdOlf(tableName, bpIds);
                    logger.info(tableName + " 从WCSMD_OLF同步数据: " + syncedCount + " 条");

                    totalRecords += syncedCount;
                    result.getTableResults().put(tableName, syncedCount);

                } catch (Exception e) {
                    String errorMsg = tableName + " 同步失败: " + e.getMessage();
                    logger.error(errorMsg, e);
                    errorMessages.append(errorMsg).append("; ");
                    result.getTableResults().put(tableName, -1); // -1表示失败
                }
            }

            result.setTotalRecords(totalRecords);

            if (errorMessages.length() > 0) {
                result.setErrorMessage(errorMessages.toString());
                result.setAllSuccess(false);
            } else {
                result.setAllSuccess(true);
            }

            logger.info("BP数据同步完成 - 总同步记录数: " + totalRecords);
            return result;

        } catch (Exception e) {
            logger.error("执行BP数据同步异常", e);
            result.setAllSuccess(false);
            result.setErrorMessage("执行BP数据同步异常: " + e.getMessage());
            return result;
        }
    }


    /**
     * 从 WCSMD_OLF 库同步数据到 WCSMD 库。
     * 手工模式下按“先删目标端，再从源端批量插入”的方式对齐批量同步语义。
     */
    private int syncBpDataFromWcsmdOlf(final String tableName, List<String> bpIds) {
        try {
            final String deleteSql;
            final String filterSql;

            if ("BP_MAIN".equals(tableName)) {
                // BP_MAIN 的筛查依赖 BP_BANK 关联（通过 PRIMARY/SECONDARY 取得额外 BP），
                // 多线程并发下，目标库 BP_BANK 的内容可能与源库不一致，若 DELETE 的子查询
                // 基于目标库 BP_BANK 计算，可能少删 → 后续 INSERT 主键冲突。
                // 这里先在源端一次性固化完整 BP_ID 集合，DELETE 与 INSERT 都使用同一份列表。
                List<String> expandedBpIds = expandBpMainIdsFromSource(bpIds);
                logger.info("BP_MAIN 源端扩展后 BP_ID 数量: " + expandedBpIds.size());
                if (expandedBpIds.isEmpty()) {
                    logger.info("BP_MAIN 源端无匹配数据，跳过");
                    return 0;
                }
                final String inClause = buildBpIdInClause(expandedBpIds);
                deleteSql = "DELETE FROM BP_MAIN WHERE BUSINESS_PARTNER_ID IN (" + inClause + ")";
                filterSql = "SELECT t.* FROM BP_MAIN t WHERE t.BUSINESS_PARTNER_ID IN (" + inClause + ")";
            } else {
                deleteSql = buildBpDeleteSqlForManual(tableName, bpIds);
                filterSql = buildBpTableFilterSqlForManual(tableName, bpIds);
            }

            logger.info(tableName + " 手工同步先删除SQL: " + deleteSql);
            int deletedCount = JdbcTemplateEx.getInstanceWcsMd().update(deleteSql);
            logger.info(tableName + " 手工同步先删除数据: " + deletedCount + " 条");
            logger.info(tableName + " 手工同步筛查SQL: " + filterSql);

            final List<Object[]> buffer = new ArrayList<Object[]>(1000);
            final String[] insertSqlHolder = new String[]{null};
            final int[] columnCountHolder = new int[]{0};
            final int[] counter = new int[]{0};

            JdbcTemplateEx.getInstanceWcsMdBackup().query(
                    filterSql,
                    new PreparedStatementSetter() {
                        public void setValues(PreparedStatement ps) throws SQLException {
                            ps.setFetchSize(1000);
                        }
                    },
                    new RowCallbackHandler() {
                        public void processRow(ResultSet rs) throws SQLException {
                            if (insertSqlHolder[0] == null) {
                                ResultSetMetaData meta = rs.getMetaData();
                                columnCountHolder[0] = meta.getColumnCount();
                                insertSqlHolder[0] = buildInsertSqlForManual(meta, columnCountHolder[0], tableName);
                            }

                            Object[] row = new Object[columnCountHolder[0]];
                            for (int i = 1; i <= columnCountHolder[0]; i++) {
                                row[i - 1] = rs.getObject(i);
                            }
                            buffer.add(row);

                            if (buffer.size() >= 1000) {
                                batchInsertBpRows(insertSqlHolder[0], buffer, columnCountHolder[0]);
                                counter[0] += buffer.size();
                                logger.info(tableName + " 手工同步累计: " + counter[0] + " 条");
                                buffer.clear();
                            }
                        }
                    }
            );

            if (!buffer.isEmpty()) {
                batchInsertBpRows(insertSqlHolder[0], buffer, columnCountHolder[0]);
                counter[0] += buffer.size();
                buffer.clear();
            }

            logger.info(tableName + " 手工同步完成，总记录数: " + counter[0]);
            return counter[0];

        } catch (Exception e) {
            logger.error("从WCSMD_OLF同步 " + tableName + " 数据失败", e);
            // 提供更详细的错误信息
            String detailedError = "同步 " + tableName + " 数据失败";
            if (e.getCause() != null) {
                detailedError += " - 根本原因: " + e.getCause().getMessage();
            } else if (e.getMessage() != null) {
                detailedError += " - 错误详情: " + e.getMessage();
            }
            // 添加可能的解决建议
            if (e.getMessage() != null && e.getMessage().contains("ORA-")) {
                detailedError += " [数据库错误，请检查数据库连接和表结构]";
            } else if (e.getMessage() != null && e.getMessage().contains("Hibernate")) {
                detailedError += " [Hibernate映射错误，请检查实体类配置]";
            }
            throw new RuntimeException(detailedError, e);
        }
    }


    /**
     * 判断字符串是否为数字
     */
    private boolean isNumeric(String str) {
        if (StringUtils.isBlank(str)) {
            return false;
        }
        try {
            Long.parseLong(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * BP同步结果类
     */
    private static class BpSyncResult {
        private boolean allSuccess = false;
        private int totalRecords = 0;
        private String errorMessage = "";
        private Map<String, Integer> tableResults = new HashMap<String, Integer>();

        public boolean isAllSuccess() {
            return allSuccess;
        }

        public void setAllSuccess(boolean allSuccess) {
            this.allSuccess = allSuccess;
        }

        public int getTotalRecords() {
            return totalRecords;
        }

        public void setTotalRecords(int totalRecords) {
            this.totalRecords = totalRecords;
        }

        public String getErrorMessage() {
            return errorMessage;
        }

        public void setErrorMessage(String errorMessage) {
            this.errorMessage = errorMessage;
        }

        public Map<String, Integer> getTableResults() {
            return tableResults;
        }
    }

    /**
     * CMS客户信息同步结果（电话/地址/邮箱）
     */
    private static class CmsCustomerSyncResult {
        private boolean allSuccess = false;
        private int totalRecords = 0;
        private String errorMessage = "";
        private Map<String, Integer> tableResults = new HashMap<String, Integer>();

        public boolean isAllSuccess() {
            return allSuccess;
        }

        public void setAllSuccess(boolean allSuccess) {
            this.allSuccess = allSuccess;
        }

        public int getTotalRecords() {
            return totalRecords;
        }

        public void setTotalRecords(int totalRecords) {
            this.totalRecords = totalRecords;
        }

        public String getErrorMessage() {
            return errorMessage;
        }

        public void setErrorMessage(String errorMessage) {
            this.errorMessage = errorMessage;
        }

        public Map<String, Integer> getTableResults() {
            return tableResults;
        }
    }

    /**
     * 综合手工恢复结果
     */
    private static class RestoreResult {
        private final boolean success;
        private final String message;

        private RestoreResult(boolean success, String message) {
            this.success = success;
            this.message = message;
        }

        public static RestoreResult ok(String message) {
            return new RestoreResult(true, message);
        }

        public static RestoreResult fail(String message) {
            return new RestoreResult(false, message);
        }

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }
    }

    /**
     * 转义JSON字符串中的特殊字符，避免AJAX响应JSON格式错误
     */
    private String escapeJson(String text) {
        if (text == null) {
            return "";
        }
        String escaped = text;
        escaped = escaped.replace("\\", "\\\\");
        escaped = escaped.replace("\"", "\\\"");
        escaped = escaped.replace("\r", "\\r");
        escaped = escaped.replace("\n", "\\n");
        escaped = escaped.replace("\t", "\\t");
        return escaped;
    }

    /**
     * 构建手工 BP 表过滤 SQL。
     * 与批量任务不同，手工模式直接使用页面传入的 BP_ID 列表，而不是临时表。
     */
    private String buildBpTableFilterSqlForManual(String tableName, List<String> bpIds) {
        final String bpIdInClause = buildBpIdInClause(bpIds);
        if ("BP_MAIN".equals(tableName)) {
            return buildBpMainFilterSqlForManual(bpIdInClause);
        }
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT DISTINCT t.* FROM ").append(tableName).append(" t ");
        sql.append("WHERE ").append(buildBpTableFilterConditionForManual(tableName, bpIdInClause, "t."));
        return sql.toString();
    }

    private String buildBpDeleteSqlForManual(String tableName, List<String> bpIds) {
        final String bpIdInClause = buildBpIdInClause(bpIds);
        if ("BP_MAIN".equals(tableName)) {
            return "DELETE FROM BP_MAIN WHERE " + buildBpMainFilterConditionForManual(bpIdInClause, "");
        }
        StringBuilder sql = new StringBuilder();
        sql.append("DELETE FROM ").append(tableName).append(" WHERE ");
        sql.append(buildBpTableFilterConditionForManual(tableName, bpIdInClause, ""));
        return sql.toString();
    }


    /**
     * 手工模式下各表过滤条件（与批次 buildBpTableFilterCondition 口径保持一致）。
     */
    private String buildBpTableFilterConditionForManual(String tableName, String bpIdInClause, String aliasPrefix) {
        if ("BP_EMPLOYMENT".equals(tableName)) {
            return "(" + aliasPrefix + "BP_PRIMARY_ID IN (" + bpIdInClause + ") "
                    + "OR " + aliasPrefix + "BP_SECONDARY_ID IN (" + bpIdInClause + "))";
        } else if ("BP_BANK".equals(tableName)) {
            return "(" + aliasPrefix + "BUSINESS_PARTNER_ID IN (" + bpIdInClause + ") "
                    + "OR " + aliasPrefix + "BP_PRIMARY_ID IN (" + bpIdInClause + ") "
                    + "OR " + aliasPrefix + "BP_SECONDARY_ID IN (" + bpIdInClause + "))";
        } else if ("BP_PHONE".equals(tableName)
                || "BP_EMAIL".equals(tableName)
                || "BP_MAIN".equals(tableName)
                || "BP_INDIVIDUAL".equals(tableName)
                || "BP_OTHR_CNCT_PRSN".equals(tableName)) {
            return aliasPrefix + "BUSINESS_PARTNER_ID IN (" + bpIdInClause + ")";
        } else {
            throw new IllegalArgumentException("无法识别的表名: " + tableName);
        }
    }

    /**
     * 在源端（WCSMD_OLF）预先计算 BP_MAIN 需要同步的完整 BP_ID 集合。
     * 包括：
     *   - BP_MAIN 自身命中传入 BP_ID 列表的 BP；
     *   - 通过 BP_BANK 关联的 BP（其 PRIMARY/SECONDARY 与传入列表相关联）。
     *
     * 通过先在源端固化集合的方式，让目标库 DELETE 与后续 INSERT 严格使用相同的 BP 列表，
     * 避免多线程下因目标库 BP_BANK 内容变化而出现"DELETE 少删 → INSERT 主键冲突"。
     */
    private List<String> expandBpMainIdsFromSource(List<String> bpIds) {
        if (bpIds == null || bpIds.isEmpty()) {
            return Collections.emptyList();
        }
        final String inClause = buildBpIdInClause(bpIds);
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT BUSINESS_PARTNER_ID FROM BP_MAIN WHERE BUSINESS_PARTNER_ID IN (").append(inClause).append(") ");
        sql.append("UNION ");
        sql.append("SELECT bb.BP_PRIMARY_ID FROM BP_BANK bb ");
        sql.append("WHERE (bb.BUSINESS_PARTNER_ID IN (").append(inClause).append(") ");
        sql.append("OR bb.BP_PRIMARY_ID IN (").append(inClause).append(") ");
        sql.append("OR bb.BP_SECONDARY_ID IN (").append(inClause).append(")) ");
        sql.append("UNION ");
        sql.append("SELECT bb.BP_SECONDARY_ID FROM BP_BANK bb ");
        sql.append("WHERE (bb.BUSINESS_PARTNER_ID IN (").append(inClause).append(") ");
        sql.append("OR bb.BP_PRIMARY_ID IN (").append(inClause).append(") ");
        sql.append("OR bb.BP_SECONDARY_ID IN (").append(inClause).append("))");

        final List<String> expandedIds = new ArrayList<String>();
        JdbcTemplateEx.getInstanceWcsMdBackup().query(
                sql.toString(),
                new PreparedStatementSetter() {
                    public void setValues(PreparedStatement ps) throws SQLException {
                        ps.setFetchSize(1000);
                    }
                },
                new RowCallbackHandler() {
                    public void processRow(ResultSet rs) throws SQLException {
                        Object value = rs.getObject(1);
                        if (value != null) {
                            expandedIds.add(String.valueOf(value));
                        }
                    }
                }
        );
        return expandedIds;
    }

    /**
     * 手工模式 BP_MAIN 特殊过滤（与批次 buildBpMainFilterSql 语义一致）。
     */
    private String buildBpMainFilterSqlForManual(String bpIdInClause) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT DISTINCT t.* FROM BP_MAIN t ");
        sql.append("WHERE ").append(buildBpMainFilterConditionForManual(bpIdInClause, "t."));
        return sql.toString();
    }

    private String buildBpMainFilterConditionForManual(String bpIdInClause, String aliasPrefix) {
        StringBuilder condition = new StringBuilder();
        condition.append(aliasPrefix).append("BUSINESS_PARTNER_ID IN (");
        condition.append("SELECT BUSINESS_PARTNER_ID FROM BP_MAIN WHERE BUSINESS_PARTNER_ID IN (").append(bpIdInClause).append(") ");
        condition.append("UNION ");
        condition.append("SELECT bb.BP_PRIMARY_ID FROM BP_BANK bb ");
        condition.append("WHERE (bb.BUSINESS_PARTNER_ID IN (").append(bpIdInClause).append(") ");
        condition.append("OR bb.BP_PRIMARY_ID IN (").append(bpIdInClause).append(") ");
        condition.append("OR bb.BP_SECONDARY_ID IN (").append(bpIdInClause).append(")) ");
        condition.append("UNION ");
        condition.append("SELECT bb.BP_SECONDARY_ID FROM BP_BANK bb ");
        condition.append("WHERE (bb.BUSINESS_PARTNER_ID IN (").append(bpIdInClause).append(") ");
        condition.append("OR bb.BP_PRIMARY_ID IN (").append(bpIdInClause).append(") ");
        condition.append("OR bb.BP_SECONDARY_ID IN (").append(bpIdInClause).append("))");
        condition.append(")");
        return condition.toString();
    }

    private String buildInsertSqlForManual(ResultSetMetaData meta, int columnCount, String tableName) throws SQLException {
        StringBuilder cols = new StringBuilder();
        StringBuilder vals = new StringBuilder();
        for (int i = 1; i <= columnCount; i++) {
            if (i > 1) {
                cols.append(", ");
                vals.append(", ");
            }
            cols.append(meta.getColumnName(i));
            vals.append("?");
        }
        return "INSERT INTO " + tableName + " (" + cols + ") VALUES (" + vals + ")";
    }

    private void batchInsertBpRows(final String insertSql, final List<Object[]> rows, final int columnCount) {
        if (rows == null || rows.isEmpty() || insertSql == null) {
            return;
        }
        JdbcTemplateEx.getInstanceWcsMd().batchUpdate(insertSql, new BatchPreparedStatementSetter() {
            public void setValues(PreparedStatement ps, int i) throws SQLException {
                Object[] row = rows.get(i);
                for (int c = 0; c < columnCount; c++) {
                    ps.setObject(c + 1, row[c]);
                }
            }

            public int getBatchSize() {
                return rows.size();
            }
        });
    }


    /**
     * 同步CMS客户信息（电话/地址/邮箱）
     * 参考存储过程 HANDLE_CMS_CUSTOMER_INFO 的逻辑：
     * - BD_CMS_CUSTOMER_PHONE_INFO
     * - BD_CMS_CUSTOMER_ADDRESS_INFO
     * - BD_CMS_CUSTOMER_EMAIL_INFO
     * 与存储过程的差异：仅针对本次同步的BP_ID集合先删后插，避免影响其他BP的客户信息。
     */
    private CmsCustomerSyncResult syncCmsCustomerInfo(final List<String> bpIds) {
        final CmsCustomerSyncResult result = new CmsCustomerSyncResult();

        if (bpIds == null || bpIds.isEmpty()) {
            result.setAllSuccess(true);
            return result;
        }

        final String bpIdInClause = buildBpIdInClause(bpIds);
        int totalRecords = 0;

        try {
            JdbcTemplateEx jdbc = JdbcTemplateEx.getInstance();

            // 1) BD_CMS_CUSTOMER_PHONE_INFO
            int phoneInserted = refreshCmsPhoneInfo(jdbc, bpIdInClause);
            result.getTableResults().put("BD_CMS_CUSTOMER_PHONE_INFO", phoneInserted);
            totalRecords += phoneInserted;

            // 2) BD_CMS_CUSTOMER_ADDRESS_INFO
            int addressInserted = refreshCmsAddressInfo(jdbc, bpIdInClause);
            result.getTableResults().put("BD_CMS_CUSTOMER_ADDRESS_INFO", addressInserted);
            totalRecords += addressInserted;

            // 3) BD_CMS_CUSTOMER_EMAIL_INFO
            int emailInserted = refreshCmsEmailInfo(jdbc, bpIdInClause);
            result.getTableResults().put("BD_CMS_CUSTOMER_EMAIL_INFO", emailInserted);
            totalRecords += emailInserted;

            result.setTotalRecords(totalRecords);
            result.setAllSuccess(true);
            logger.info("CMS客户信息刷新完成，共写入: " + totalRecords + " 条，明细: " + result.getTableResults());
            return result;

        } catch (Exception e) {
            logger.error("CMS客户信息刷新失败", e);
            result.setAllSuccess(false);
            result.setErrorMessage("CMS客户信息刷新失败: " + e.getMessage());
            result.setTotalRecords(totalRecords);
            return result;
        }
    }

    /**
     * 构建 BP_ID 的 IN 子句（不带引号，BUSINESS_PARTNER_ID 为数值类型）
     */
    private String buildBpIdInClause(List<String> bpIds) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < bpIds.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(bpIds.get(i));
        }
        return sb.toString();
    }

    /**
     * 刷新 BD_CMS_CUSTOMER_PHONE_INFO（仅本次BP_ID范围内）
     */
    private int refreshCmsPhoneInfo(JdbcTemplateEx jdbc, String bpIdInClause) {
        String deleteSql = "delete from BD_CMS_CUSTOMER_PHONE_INFO where BUSINESS_PARTNER_ID in (" + bpIdInClause + ")";
        int deleted = jdbc.update(deleteSql);
        logger.info("BD_CMS_CUSTOMER_PHONE_INFO 删除既有记录: " + deleted + " 条");

        String insertSql = "insert into BD_CMS_CUSTOMER_PHONE_INFO("
                + "  CONTRACT_ID, BUSINESS_PARTNER_ID, BUSINESS_PARTNER_NAME,"
                + "  BUSINESS_PARTNER_ROLE_CDE, BUSINESS_PARTNER_ROLE,"
                + "  PHONE_TYPE, PHONE_TYPE_CDE, AREA_CODE, COUNTRY_CODE, PHONE_NBR, PHONE_SEQ, MSG_SOURCE)"
                + " select cbp.contract_id, bm.business_partner_id, bm.business_partner_nme,"
                + "        br.role_cde, brc.role_dsc,"
                + "        btc.phone_type_dsc, btc.phone_type_cde,"
                + "        bpp.area_cde, bpp.country_cde, bpp.phone_nbr, bpp.phone_seq,"
                + "        'CMS'"
                + "   from bp_main bm, bp_role br, bp_role_code brc, bp_phone bpp,"
                + "        phone_type_code btc, contract_bp cbp"
                + "  where br.business_partner_id = bm.business_partner_id"
                + "    and bpp.business_partner_id = bm.business_partner_id"
                + "    and cbp.business_partner_id = bm.business_partner_id"
                + "    and btc.phone_type_cde = bpp.phone_type_cde"
                + "    and cbp.role_cde = brc.role_cde"
                + "    and br.role_cde = brc.role_cde"
                + "    and br.role_cde in ('00003','00004','00005')"
                + "    and bm.business_partner_id in (" + bpIdInClause + ")";
        int inserted = jdbc.update(insertSql);
        logger.info("BD_CMS_CUSTOMER_PHONE_INFO 写入: " + inserted + " 条");
        return inserted;
    }

    /**
     * 刷新 BD_CMS_CUSTOMER_ADDRESS_INFO（仅本次BP_ID范围内）
     */
    private int refreshCmsAddressInfo(JdbcTemplateEx jdbc, String bpIdInClause) {
        String deleteSql = "delete from BD_CMS_CUSTOMER_ADDRESS_INFO where BUSINESS_PARTNER_ID in (" + bpIdInClause + ")";
        int deleted = jdbc.update(deleteSql);
        logger.info("BD_CMS_CUSTOMER_ADDRESS_INFO 删除既有记录: " + deleted + " 条");

        String insertSql = "insert into BD_CMS_CUSTOMER_ADDRESS_INFO("
                + "  CONTRACT_ID, BUSINESS_PARTNER_ID, BUSINESS_PARTNER_NAME,"
                + "  BUSINESS_PARTNER_ROLE, BUSINESS_PARTNER_ROLE_CDE,"
                + "  ADDRESS_TYPE, ADDRESS_DETAIL, MSG_SOURCE, POST_CDE, ADDRESS_TYPE_CDE,"
                + "  ADDRESS_SEQ, STATE_CDE, STATE_DSC, CITY_CDE, CITY_DSC)"
                + " select cbp.contract_id, bm.business_partner_id, bm.business_partner_nme,"
                + "        brc.role_dsc, cbp.role_cde,"
                + "        atc.address_type_dsc, ba.building_nme, 'CMS', ba.postal_cde, atc.address_type_cde,"
                + "        ba.address_seq, ba.state_cde,"
                + "        (select sc.state_nme from state_code sc where sc.state_cde = ba.state_cde),"
                + "        ba.city_cde,"
                + "        (select cc.city_nme from city_code cc where cc.city_cde = ba.city_cde)"
                + "   from bp_main bm, bp_role_code brc, bp_address ba,"
                + "        address_type_code atc, contract_bp cbp"
                + "  where ba.business_partner_id = bm.business_partner_id"
                + "    and cbp.business_partner_id = bm.business_partner_id"
                + "    and atc.address_type_cde = ba.address_type_cde"
                + "    and cbp.role_cde = brc.role_cde"
                + "    and cbp.role_cde in ('00003','00004','00005')"
                + "    and bm.business_partner_id in (" + bpIdInClause + ")";
        int inserted = jdbc.update(insertSql);
        logger.info("BD_CMS_CUSTOMER_ADDRESS_INFO 写入: " + inserted + " 条");
        return inserted;
    }

    /**
     * 刷新 BD_CMS_CUSTOMER_EMAIL_INFO（仅本次BP_ID范围内）
     */
    private int refreshCmsEmailInfo(JdbcTemplateEx jdbc, String bpIdInClause) {
        String deleteSql = "delete from BD_CMS_CUSTOMER_EMAIL_INFO where BUSINESS_PARTNER_ID in (" + bpIdInClause + ")";
        int deleted = jdbc.update(deleteSql);
        logger.info("BD_CMS_CUSTOMER_EMAIL_INFO 删除既有记录: " + deleted + " 条");

        String insertSql = "insert into BD_CMS_CUSTOMER_EMAIL_INFO("
                + "  CONTRACT_ID, BUSINESS_PARTNER_ID, BUSINESS_PARTNER_NAME,"
                + "  BUSINESS_PARTNER_ROLE_CDE, BUSINESS_PARTNER_ROLE,"
                + "  EMAIL_ADDRESS, EMAIL_SEQ, MSG_SOURCE)"
                + " select cbp.contract_id, bm.business_partner_id, bm.business_partner_nme,"
                + "        br.role_cde, brc.role_dsc,"
                + "        be.email_add, be.email_seq,"
                + "        'CMS'"
                + "   from bp_main bm, bp_role br, bp_role_code brc, bp_email be, contract_bp cbp"
                + "  where br.business_partner_id = bm.business_partner_id"
                + "    and be.business_partner_id = bm.business_partner_id"
                + "    and cbp.business_partner_id = bm.business_partner_id"
                + "    and cbp.role_cde = brc.role_cde"
                + "    and br.role_cde = brc.role_cde"
                + "    and br.role_cde in ('00003','00004','00005')"
                + "    and bm.business_partner_id in (" + bpIdInClause + ")";
        int inserted = jdbc.update(insertSql);
        logger.info("BD_CMS_CUSTOMER_EMAIL_INFO 写入: " + inserted + " 条");
        return inserted;
    }


    private void validateAuth_forWCS() {
        SQL validSql = SQL.begin().sql("SELECT model_id FROM SM_ROLE_MODEL srm ,SM_ROLE_POSITION srp WHERE srm.ROLE_ID = srp.ROLE_ID AND srp.POSITION_ID = ? and srm.model_id = '7000000002' ", this.getPositionId()).end();
        List validList = JdbcTemplateEx.getInstance().find(validSql);
        if (validList ==null || validList.size()==0) {
            try {
                this.getResponse().getWriter().print("<b><font color='#FF0000'>警告：禁止越权访问[手工恢复操作]</font></b>");
                throw Exceptions.code("越权访问-[手工恢复操作]！");
            } catch (IOException e) {
                e.printStackTrace();
                success();
            }
        }

    }

    private void validateAuth_forBP() {
        SQL validSql = SQL.begin().sql("SELECT model_id FROM SM_ROLE_MODEL srm ,SM_ROLE_POSITION srp WHERE srm.ROLE_ID = srp.ROLE_ID AND srp.POSITION_ID = ? and srm.model_id = '7000000003' ", this.getPositionId()).end();
        List validList = JdbcTemplateEx.getInstance().find(validSql);
        if (validList ==null || validList.size()==0) {
            try {
                this.getResponse().getWriter().print("<b><font color='#FF0000'>警告：禁止越权访问[手工BP数据同步]</font></b>");
                throw Exceptions.code("越权访问-[手工BP数据同步]！");
            } catch (IOException e) {
                e.printStackTrace();
                success();
            }
        }

    }
}
