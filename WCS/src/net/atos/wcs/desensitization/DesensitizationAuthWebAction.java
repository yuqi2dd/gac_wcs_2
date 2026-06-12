package net.atos.wcs.desensitization;

import net.atos.wcs.contract.web.service.ContractSumHander;
import net.atos.wcs.entity.cases.ContractSum;
import net.atos.wcs.entity.desensitization.DesensitizationApproval;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.util.CollectionUtils;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.web.DaoWebAction;
import workbench.entities.generated.User;
import workbench.functions.sys.SysParamHandler;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 脱敏权限控制WebAction
 */
public class DesensitizationAuthWebAction extends DaoWebAction {

    private static final Logger logger = Logger.getLogger(DesensitizationAuthWebAction.class);

    /**
     * 检查用户是否在白名单中
     */
    public Object actCheckWhiteList() {
        String userId = request("userId").stringValue();

        try {
            boolean isWhiteList = isUserInWhiteList(userId);
            setTransientVar("ajaxString", isWhiteList ? "Y" : "N");
            return success();
        } catch (Exception e) {
            logger.error("检查白名单失败", e);
            setTransientVar("ajaxString", "N");
            return success();
        }
    }

    /**
     * 检查脱敏功能开关
     */
    public Object actcheckDesensitizationOpen() {
        try {
            boolean isOpen = isOpen();
            setTransientVar("ajaxString", isOpen ? "Y" : "N");
            return success();
        } catch (Exception e) {
            logger.error("检查脱敏功能开关失败", e);
            setTransientVar("ajaxString", "N");
            return success();
        }
    }

    /**
     * 检查审批状态
     */
    public Object actCheckApprovalStatus() {
        String userId = request("userId").stringValue();
        String contractNo = request("contractNo").stringValue();

        try {
            String status = getApprovalStatus(userId, contractNo);
            setTransientVar("ajaxString", status);
            return success();
        } catch (Exception e) {
            logger.error("检查审批状态失败", e);
            setTransientVar("ajaxString", "NONE");
            return success();
        }
    }

    /**
     * 提交申请
     * 现在调用统一的单笔申请逻辑
     */
    public Object actSubmitApply() {
        String userId = request("userId").stringValue();
        String contractNo = request("contractNo").stringValue();

        try {
            // 调用统一的单笔申请逻辑
            String result = processSingleApplication(userId, contractNo);

            if ("SUCCESS".equals(result)) {
                setTransientVar("ajaxString", "SUCCESS");
            } else {
                setTransientVar("ajaxString", "APPLY_FAILED");
            }
            return success();
        } catch (Exception e) {
            logger.error("提交申请失败", e);
            setTransientVar("ajaxString", "APPLY_FAILED");
            return success();
        }
    }

    /**
     * 开始查看敏感信息（设置查看开始时间和结束时间）
     */
    public Object actStartViewing() {
        String userId = request("userId").stringValue();
        String contractNo = request("contractNo").stringValue();

        try {
            boolean success = startViewing(userId, contractNo);
            if (success) {
                setTransientVar("ajaxString", "SUCCESS");
            } else {
                setTransientVar("ajaxString", "FAILED");
            }
            return success();
        } catch (Exception e) {
            logger.error("开始查看失败", e);
            setTransientVar("ajaxString", "FAILED");
            return success();
        }
    }


    /**
     * 批量申请脱敏
     * 用于任务列表页面的批量申请功能
     * 复用单笔申请逻辑确保一致性
     */
    public Object actBatchApply() {
        try {
            String contractNosStr = getRequest().getParameter("contractNos");

            if (StringUtils.isBlank(contractNosStr)) {
                setTransientVar("ajaxString", "{\"success\":false,\"message\":\"合同号列表不能为空\"}");
                return success();
            }

            // 解析合同号列表
            String[] contractNos = contractNosStr.split(",");
            if (contractNos.length == 0) {
                setTransientVar("ajaxString", "{\"success\":false,\"message\":\"合同号列表不能为空\"}");
                return success();
            }

            // 批量处理申请
            int successCount = 0;
            int failCount = 0;
            StringBuilder failMessages = new StringBuilder();

            String userId = this.getUserId();

            for (String contractNo : contractNos) {
                contractNo = contractNo.trim();
                if (StringUtils.isBlank(contractNo)) {
                    continue;
                }

                try {
                    // 调用单笔申请的核心逻辑
                    String result = processSingleApplication(userId, contractNo);

                    if ("SUCCESS".equals(result)) {
                        successCount++;
                    } else {
                        failCount++;
                        if (failMessages.length() > 0) failMessages.append(",");
                        failMessages.append(contractNo).append(":").append(result);
                    }

                } catch (Exception e) {
                    logger.error("批量申请脱敏失败，合同号: " + contractNo, e);
                    failCount++;
                    if (failMessages.length() > 0) failMessages.append(",");
                    failMessages.append(contractNo).append(":申请异常");
                }
            }

            // 构建响应
            StringBuilder response = new StringBuilder();
            response.append("{\"success\":true,");
            response.append("\"successCount\":").append(successCount).append(",");
            response.append("\"failCount\":").append(failCount);

            if (failMessages.length() > 0) {
                response.append(",\"failMessages\":[\"").append(failMessages.toString()).append("\"]");
            }

            response.append("}");

            setTransientVar("ajaxString", response.toString());
            return success();

        } catch (Exception e) {
            logger.error("批量申请脱敏异常", e);
            setTransientVar("ajaxString", "{\"success\":false,\"message\":\"系统异常：" + e.getMessage() + "\"}");
            return success();
        }
    }

    // ==================== 私有方法 ====================

    /**
     * 检查用户是否在白名单中
     */
    private boolean isUserInWhiteList(String userId) {
        try {
            // 从系统参数中获取白名单
            String whiteListStr = SysParamHandler.getInstance().getParamValue(DesensitizationConstants.ParamNames.DESENSITIZATION_WHITELIST);
            if (whiteListStr == null || whiteListStr.trim().isEmpty()) {
                return false;
            }

            String[] whiteListUsers = whiteListStr.split(",");
            for (String whiteUser : whiteListUsers) {
                if (userId.equals(whiteUser.trim())) {
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            logger.error("检查白名单异常", e);
            return false;
        }
    }

    /**
     * 检查脱敏开关
     */
    private boolean isOpen() {
        try {
            // 从系统参数中获取脱敏开关
            String switch_str = SysParamHandler.getInstance().getParamValueDbWithDefault(DesensitizationConstants.ParamNames.DESENSITIZATION_ENABLED,"Y");
            if ("Y".equals(switch_str) ) {
                return true;
            }else{
                return false;
            }
        } catch (Exception e) {
            logger.error("检查脱敏开关异常", e);
            return false;
        }
    }

    /**
     * 获取审批状态
     */
    private String getApprovalStatus(String userId, String contractNo) {
        try {
            // 查询当天的审批记录，包含有效期信息
            Date todayStart = getTodayStart();
            Date todayEnd = getTodayEnd();

            SQL sql = SQL.begin()
                    .sql("SELECT APPROVAL_STATUS, VALID_START_TIME, VALID_END_TIME, ID ")
                    .sql("FROM SM_DESENSITIZATION_APPROVAL ")
                    .sql("WHERE USER_ID = ? AND CONTRACT_NO = ? ", userId, contractNo)
                    .sql("AND APPLY_TIME >= ? AND APPLY_TIME <= ? ", todayStart, todayEnd)
                    .sql("ORDER BY APPLY_TIME DESC ")
                    .end();

            List list = JdbcTemplateEx.getInstance().find(sql);

            if (CollectionUtils.isEmpty(list)) {
                return "NONE"; // 无申请记录
            }

            Map result = (Map) list.get(0);
            if (result == null) {
                return "NONE";
            }

            String status = (String) result.get("APPROVAL_STATUS");
            if (DesensitizationConstants.ApprovalStatus.APPROVED.is(status)) {
                Date validStartTime = (Date) result.get("VALID_START_TIME");
                Date validEndTime = (Date) result.get("VALID_END_TIME");
                Date currentTime = new Date();

                if (validStartTime == null) {
                    // 审批通过但还未开始查看
                    return "APPROVED_NOT_STARTED";
                } else if (validEndTime != null && currentTime.after(validEndTime)) {
                    // 查看时间已过期
                    return "APPROVED_EXPIRED";
                } else if (validEndTime != null) {
                    // 在有效查看时间内，返回剩余时间（秒）
                    long remainingSeconds = (validEndTime.getTime() - currentTime.getTime()) / 1000;
                    return "APPROVED_VIEWING:" + remainingSeconds;
                } else {
                    // 有开始时间但没有结束时间（不正常情况）
                    return DesensitizationConstants.ApprovalStatus.APPROVED.getCode();
                }
            }

            return status; // PENDING 或 REJECTED
        } catch (Exception e) {
            logger.error("获取审批状态异常", e);
            return "APPLY_FAILED"; // 返回申请失败状态
        }
    }


    /**
     * 创建审批申请
     */
    private String createApprovalRequest(String userId, String contractNo) {
        try {
            // 获取用户信息
            User user = (User) HibernateTemplateEx.getInstance().get(User.class, userId);
            String userName = user != null ? user.getUserNameCn() : "";

            // 获取客户姓名（从合同表中查询，这里需要根据实际业务调整）
            ContractSum contractSum = ContractSumHander.getInstance().getContractSumByNo(contractNo);
            // 使用Hibernate实体方式插入
            DesensitizationApproval approval = new DesensitizationApproval();

            Date date = new Date();
            approval.setUserId(userId);
            approval.setUserName(userName);
            approval.setContractNo(contractNo);
            approval.setCustomerName(contractSum.getBusinessPartnerName());
            approval.setApprovalStatus(DesensitizationConstants.ApprovalStatus.PENDING.getCode());
            approval.setApplyTime(date);
            approval.setCreateTime(date);
            approval.setUpdateTime(date);

            //检查是否白名单用户
            boolean isWhiteList = isUserInWhiteList(userId);

            // 检查审批功能是否开启
            String approvalEnabled = SysParamHandler.getInstance().getParamValue(DesensitizationConstants.ParamNames.DESENSITIZATION_APPROVAL_ENABLED);
            // 如果是白名单用户 或者 审批功能配置为关闭，则自动创建SYSTEM审批记录并返回无需审批
            if (isWhiteList || (StringUtils.isNotBlank(approvalEnabled) && "N".equals(approvalEnabled.trim().toUpperCase()))) {
                approval.setApprovalStatus(DesensitizationConstants.ApprovalStatus.APPROVED.getCode());
                approval.setApproverId("GAC1040005"); // 系统自动审批
                approval.setApproverName("敏感信息审批专员");
                approval.setApprovalTime(date);
                approval.setApprovalReason("敏感信息审批专员审批");
            }

            HibernateTemplateEx.getInstance().save(approval);
            return "SUCCESS";
        } catch (Exception e) {
            logger.error("创建审批申请异常", e);
            return null;
        }
    }

    /**
     * 开始查看（设置查看开始时间和结束时间）
     */
    private boolean startViewing(String userId, String contractNo) {
        try {
            // 查询当天已审批的记录
            Date todayStart = getTodayStart();
            Date todayEnd = getTodayEnd();

            SQL sql = SQL.begin()
                    .sql("SELECT ID, APPROVAL_STATUS, VALID_START_TIME ")
                    .sql("FROM SM_DESENSITIZATION_APPROVAL ")
                    .sql("WHERE USER_ID = ? AND CONTRACT_NO = ? ", userId, contractNo)
                    .sql("AND APPLY_TIME >= ? AND APPLY_TIME <= ? ", todayStart, todayEnd)
                    .sql("AND APPROVAL_STATUS = 'APPROVED' ")
                    .sql("ORDER BY APPLY_TIME DESC ")
                    .end();

            List list = JdbcTemplateEx.getInstance().find(sql);

            if (CollectionUtils.isEmpty(list)) {
                logger.warn("未找到已审批的记录: userId=" + userId + ", contractNo=" + contractNo);
                return false;
            }

            Map result = (Map) list.get(0);
            String approvalId = (String) result.get("ID");
            Date validStartTime = (Date) result.get("VALID_START_TIME");

            // 如果已经开始查看过，则不重复设置
            if (validStartTime != null) {
                logger.info("已经开始查看过，不重复设置: " + approvalId);
                return true;
            }

            String viewDurationStr = SysParamHandler.getInstance().getParamValue(DesensitizationConstants.ParamNames.DESENSITIZATION_VIEW_DURATION);
            int viewDurationMinutes = 5; // 默认5分钟
            try {
                if (viewDurationStr != null && !viewDurationStr.trim().isEmpty()) {
                    viewDurationMinutes = Integer.parseInt(viewDurationStr.trim());
                }
            } catch (NumberFormatException e) {
                logger.warn("解析查看时长配置失败，使用默认值: " + e.getMessage());
            }

            // 设置查看开始时间和结束时间
            Date currentTime = new Date();
            Calendar cal = Calendar.getInstance();
            cal.setTime(currentTime);
            cal.add(Calendar.MINUTE, viewDurationMinutes);
            Date endTime = cal.getTime();

            // 更新记录
            DesensitizationApproval approval = (DesensitizationApproval) HibernateTemplateEx.getInstance().get(DesensitizationApproval.class, approvalId);
            if (approval != null) {
                approval.setValidStartTime(currentTime);
                approval.setValidEndTime(endTime);
                approval.setUpdateTime(new Date());
                HibernateTemplateEx.getInstance().update(approval);

                logger.info("设置查看时间成功: " + approvalId + ", start=" + currentTime + ", end=" + endTime);
                return true;
            } else {
                logger.error("未找到审批记录: " + approvalId);
                return false;
            }
        } catch (Exception e) {
            logger.error("开始查看异常", e);
            return false;
        }
    }

    /**
     * 获取今天的开始时间（00:00:00）
     */
    private Date getTodayStart() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTime();
    }

    /**
     * 获取今天的结束时间（23:59:59）
     */
    private Date getTodayEnd() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        return cal.getTime();
    }


    /**
     * 单笔申请核心逻辑
     * 从actSubmitApply中提取出来，供批量申请复用
     */
    private String processSingleApplication(String userId, String contractNo) {
        try {
            // 检查是否有待审批的申请，复用单笔申请的验证逻辑
            String currentStatus = getApprovalStatus(userId, contractNo);
            if (DesensitizationConstants.ApprovalStatus.PENDING.is(currentStatus)) {
                return "已存在待审批申请";
            }
            if (DesensitizationConstants.ApprovalStatus.APPROVED.is(currentStatus)) {
                return "已存在已通过申请";
            }
            if ("APPLY_FAILED".equals(currentStatus)) {
                return "申请失败";
            }

            // 调用单笔申请的核心方法
            String approvalRequest = createApprovalRequest(userId, contractNo);
            if ("SUCCESS".equals(approvalRequest)) {
                return "SUCCESS";
            } else {
                return "申请失败";
            }
        } catch (Exception e) {
            logger.error("处理单笔申请异常，合同号: " + contractNo, e);
            return "申请异常";
        }
    }

    /**
     * 错误处理便利方法
     */
    protected Object error(String errorMessage) {
        setTransientVar("errorMsg", errorMessage);
        return success();
    }
}
