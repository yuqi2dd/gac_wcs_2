package net.atos.wcs.desensitization;

import net.atos.wcs.entity.desensitization.DesensitizationApproval;
import org.apache.log4j.Logger;
import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.web.DaoWebAction;
import workbench.functions.sys.SysParamHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 脱敏审批WebAction
 */
public class DesensitizationApprovalWebAction extends DaoWebAction {

    private static final Logger logger = Logger.getLogger(DesensitizationApprovalWebAction.class);

    /**
     * 查询待审批列表
     */
    public Object actQuery() {
        this.validateAuth("2000004057","敏感信息查看审批");
        String applyUserId = request("applyUserId").stringValue();
        String applyUserName = request("applyUserName").stringValue();
        String contractNo = request("contractNo").stringValue();

        try {
            // 构建查询SQL - 只查询待审批的记录
            SqlBuilder sql = SQL.begin()
                    .sql("SELECT ")
                    .sql("    a.ID, ")
                    .sql("    a.USER_ID, ")
                    .sql("    a.USER_NAME, ")
                    .sql("    a.CONTRACT_NO, ")
                    .sql("    a.CUSTOMER_NAME, ")
                    .sql("    a.APPROVAL_STATUS, ")
                    .sql("    a.APPROVER_ID, ")
                    .sql("    a.APPROVER_NAME, ")
                    .sql("    a.APPLY_TIME, ")
                    .sql("    a.APPROVAL_TIME, ")
                    .sql("    a.APPROVAL_REASON ")
                    .sql("FROM SM_DESENSITIZATION_APPROVAL a ")
                    .sql("WHERE a.APPROVAL_STATUS = 'PENDING' ");

            //GAC1040005-敏感信息审批专员，可以审批所有用户的申请单，其他岗位需要只能审批下级用户
            if(!"GAC1040005".equals(this.getPositionId())) {
                // 获取当前用户可以审批的用户列表（下级用户）
                List<String> subordinateUserIds = getSubordinateUserIds(this.getUserId());
                if (subordinateUserIds.isEmpty()) {
                    // 没有下级用户，返回空列表
                    this.makePagerNew_SQL(SQL.begin().sql("SELECT 1 FROM DUAL WHERE 1=0").end());
                    setQueryParams(applyUserId, applyUserName, contractNo);
                    return success();
                }

                // 添加权限过滤条件
                sql.sql("AND a.USER_ID IN (");
                for (int i = 0; i < subordinateUserIds.size(); i++) {
                    if (i > 0) sql.sql(", ");
                    sql.sql("?", subordinateUserIds.get(i));
                }
                sql.sql(") ");
            }

            // 添加其他查询条件
            if (applyUserId != null && !applyUserId.trim().isEmpty()) {
                sql.sql("AND a.USER_ID LIKE ? ", "%" + applyUserId + "%");
            }

            if (applyUserName != null && !applyUserName.trim().isEmpty()) {
                sql.sql("AND a.USER_NAME LIKE ? ", "%" + applyUserName + "%");
            }

            if (contractNo != null && !contractNo.trim().isEmpty()) {
                sql.sql("AND a.CONTRACT_NO LIKE ? ", "%" + contractNo + "%");
            }

            sql.sql("ORDER BY a.APPLY_TIME DESC");

            // 使用标准分页机制
            this.makePagerNew_SQL(sql.end());
            setQueryParams(applyUserId, applyUserName, contractNo);

            return success();
        } catch (Exception e) {
            logger.error("查询审批列表失败", e);
            return error("查询失败：" + e.getMessage());
        }
    }

    /**
     * 批量审批
     */
    public Object actBatchApprove() {
        this.validateAuth("2000004057","敏感信息查看审批");
        String approvalIds = request("approvalIds").stringValue();
        String approvalAction = request("approvalAction").stringValue(); // APPROVE 或 REJECT
        String approvalReason = request("approvalReason").stringValue();

        try {
            if (approvalIds == null || approvalIds.trim().isEmpty()) {
                return error("请选择要审批的记录");
            }

            if (!"APPROVED".equals(approvalAction) && !"REJECTED".equals(approvalAction)) {
                return error("审批操作无效");
            }

            String[] idArray = approvalIds.split(",");
            int successCount = 0;
            int failCount = 0;

            // 获取查看时效配置
            int validMinutes = getValidMinutes();

            for (String approvalId : idArray) {
                try {
                    boolean success = processApproval(approvalId.trim(), approvalAction,
                            this.getUserId(), this.getUserName(),
                            approvalReason, validMinutes);
                    if (success) {
                        successCount++;
                    } else {
                        failCount++;
                    }
                } catch (Exception e) {
                    logger.error("处理审批记录失败: " + approvalId, e);
                    failCount++;
                }
            }

            String message;
            if (idArray.length == 1) {
                // 单笔审批
                if (successCount > 0) {
                    message = "审批成功";
                } else {
                    message = "审批失败";
                }
            } else {
                // 批量审批
                message = String.format("批量审批完成：成功 %d 条，失败 %d 条", successCount, failCount);
            }
            setTransientVar("ajaxString", message);

            return success();
        } catch (Exception e) {
            logger.error("批量审批失败", e);
            String message = "批量审批失败：" + e.getMessage();
            setTransientVar("ajaxString", message);
            return error(message);
        }
    }

    /**
     * 单个审批
     */
    public Object actSingleApprove() {
        this.validateAuth("2000004057","敏感信息查看审批");
        String approvalId = request("approvalId").stringValue();
        String approvalAction = request("approvalAction").stringValue();
        String approvalReason = request("approvalReason").stringValue();

        try {

            int validMinutes = getValidMinutes();
            boolean success = processApproval(approvalId, approvalAction,
                    this.getUserId(), this.getUserName(),
                    approvalReason, validMinutes);

            if (success) {
                setTransientVar("message", "审批成功");
            } else {
                setTransientVar("message", "审批失败");
            }

            return success();
        } catch (Exception e) {
            logger.error("单个审批失败", e);
            return error("审批失败：" + e.getMessage());
        }
    }


    /**
     * 审批历史记录查询
     */
    public Object actApprovalHistory() {
        this.validateAuth("2000004057","敏感信息查看审批");
        try {
            // 获取查询参数
            String applyUserName = request("applyUserName").stringValue();
            String contractNo = request("contractNo").stringValue();
            String approvalStatus = request("approvalStatus").stringValue();

            // 构建SQL查询
            SqlBuilder sql = SQL.begin();
            sql.sql("SELECT * FROM SM_DESENSITIZATION_APPROVAL WHERE 1=1");

            //GAC1040005-敏感信息审批专员，可以查看所有审批记录
            if(!"GAC1040005".equals(this.getPositionId())) {
                // 只查询当前用户审批过的记录
                sql.sql(" AND APPROVER_ID = ?", this.getUserId());
            }

            // 只查询已审批的记录（审批通过或拒绝）
            sql.sql(" AND APPROVAL_STATUS IN ('APPROVED', 'REJECTED')");

            // 添加查询条件
            if (applyUserName != null && !applyUserName.trim().isEmpty()) {
                sql.sql(" AND USER_NAME LIKE ?", "%" + applyUserName.trim() + "%");
            }

            if (contractNo != null && !contractNo.trim().isEmpty()) {
                sql.sql(" AND CONTRACT_NO LIKE ?", "%" + contractNo.trim() + "%");
            }

            if (approvalStatus != null && !approvalStatus.trim().isEmpty()) {
                sql.sql(" AND APPROVAL_STATUS = ?", approvalStatus);
            }

            sql.sql(" ORDER BY APPROVAL_TIME DESC");

            // 设置查询参数到页面
            setTransientVar("applyUserName", applyUserName);
            setTransientVar("contractNo", contractNo);
            setTransientVar("approvalStatus", approvalStatus);

            // 使用标准分页机制
            this.makePagerNew_SQL(sql.end());
            return success();
        } catch (Exception e) {
            logger.error("查询审批历史失败", e);
            return error("查询审批历史失败：" + e.getMessage());
        }
    }

    // ==================== 私有方法 ====================

    /**
     * 设置查询参数
     */
    private void setQueryParams(String applyUserId, String applyUserName, String contractNo) {
        this.setTransientVar("applyUserId", applyUserId);
        this.setTransientVar("applyUserName", applyUserName);
        this.setTransientVar("contractNo", contractNo);
    }

    /**
     * 获取下级用户ID列表
     */
    private List<String> getSubordinateUserIds(String managerId) {
        List<String> subordinateIds = new ArrayList<String>();

        try {
            // 查询当前用户的岗位
            SQL sql = SQL.begin()
                    .sql("SELECT DISTINCT up.POSITION_ID ")
                    .sql("FROM SM_USER_POSITION up ")
                    .sql("WHERE up.USER_ID = ? ", managerId).end();

            List<Map<String, Object>> positions = JdbcTemplateEx.getInstance().find(sql);

            for (Map<String, Object> positionMap : positions) {
                String positionId = (String) positionMap.get("POSITION_ID");

                // 查询该岗位的下级岗位
                List<String> childPositions = getChildPositions(positionId);

                // 查询下级岗位的用户
                for (String childPositionId : childPositions) {
                    SQL from_sm_user_position = SQL.begin()
                            .sql("SELECT DISTINCT up.USER_ID ")
                            .sql("FROM SM_USER_POSITION up ")
                            .sql("WHERE up.POSITION_ID = ? ", childPositionId).end();

                    List<Map<String, Object>> users = JdbcTemplateEx.getInstance().find(from_sm_user_position);
                    for (Map<String, Object> userMap : users) {
                        String userId = (String) userMap.get("USER_ID");
                        if (!subordinateIds.contains(userId)) {
                            subordinateIds.add(userId);
                        }
                    }
                }
            }
        } catch (Exception e) {
            logger.error("获取下级用户失败", e);
        }

        return subordinateIds;
    }

    /**
     * 获取子岗位列表
     */
    private List<String> getChildPositions(String parentPositionId) {
        List<String> childPositions = new ArrayList<String>();

        try {
            SQL sql = SQL.begin()
                    .sql("SELECT POSITION_ID ")
                    .sql("FROM SM_POSITION ")
                    .sql("WHERE PARENT_POSITION_ID = ? ", parentPositionId)
                    .sql("AND POSITION_ID != PARENT_POSITION_ID ").end(); // 避免自循环

            List<Map<String, Object>> positions = JdbcTemplateEx.getInstance().find(sql);
            for (Map<String, Object> positionMap : positions) {
                String positionId = (String) positionMap.get("POSITION_ID");
                childPositions.add(positionId);

                // 递归查询子岗位的子岗位
                childPositions.addAll(getChildPositions(positionId));
            }
        } catch (Exception e) {
            logger.error("获取子岗位失败", e);
        }

        return childPositions;
    }

    /**
     * 处理审批
     */
    private boolean processApproval(String approvalId, String approvalAction,
                                    String approverId, String approverName,
                                    String approvalReason, int validMinutes) {
        try {
            // 使用Hibernate方式更新
            DesensitizationApproval approval = (DesensitizationApproval) HibernateTemplateEx.getInstance().get(DesensitizationApproval.class, approvalId);
            if (approval != null && approval.isPending()) {
                approval.approve(approverId, approvalAction, approverName, approvalReason);
                HibernateTemplateEx.getInstance().update(approval);
                return true;
            }
            return false;
        } catch (Exception e) {
            logger.error("处理审批失败", e);
            return false;
        }
    }

    /**
     * 获取查看时效配置
     */
    private int getValidMinutes() {
        try {
            String validMinutesStr = SysParamHandler.getInstance().getParamValue(DesensitizationConstants.ParamNames.DESENSITIZATION_VIEW_DURATION);
            return Integer.parseInt(validMinutesStr);
        } catch (Exception e) {
            logger.warn("获取查看时效配置失败，使用默认值5分钟");
            return DesensitizationConstants.DefaultValues.DEFAULT_VIEW_DURATION;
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
