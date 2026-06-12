package net.atos.wcs.archive;

import org.apache.log4j.Logger;
import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.web.DaoWebAction;
import workbench.exceptions.global.exceptions.Exceptions;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;


/**
 * 归档日志查询WebAction
 * 提供归档和恢复操作的日志查询功能
 */
public class ArchiveLogWebAction extends DaoWebAction {
    Logger logger = Logger.getLogger(ArchiveLogWebAction.class);

    /**
     * 查询归档日志列表
     * 查询条件：合同号、归档时间、恢复时间
     * 列表字段：合同号、案件号、合同ID、归档或恢复状态、归档时间、恢复时间、恢复方式（手工、自动）
     */
    public Object actQuery() {
        this.validateAuth();
        String contractNo = request("contractNo").stringValue();
        String archiveTimeStart = request("archiveTimeStart").stringValue();
        String archiveTimeEnd = request("archiveTimeEnd").stringValue();
        String restoreTimeStart = request("restoreTimeStart").stringValue();
        String restoreTimeEnd = request("restoreTimeEnd").stringValue();
        String operationType = request("operationType").stringValue(); // ARCHIVE/RESTORE/ALL

        logger.info("归档日志查询参数 - 合同号: " + contractNo +
                ", 归档时间: " + archiveTimeStart + " ~ " + archiveTimeEnd +
                ", 恢复时间: " + restoreTimeStart + " ~ " + restoreTimeEnd +
                ", 操作类型: " + operationType);

        // 设置默认时间范围为最近3个月
        if (archiveTimeStart == null || archiveTimeStart.trim().equals("")) {
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.MONTH, -3);
            archiveTimeStart = new SimpleDateFormat("yyyy-MM-dd").format(cal.getTime());
        }

        if (archiveTimeEnd == null || archiveTimeEnd.trim().equals("")) {
            archiveTimeEnd = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        }

        // 构建查询SQL - 联合查询归档状态表
        SqlBuilder sql = SQL.begin()
                .sql("SELECT DISTINCT ")
                .sql("    s.CONTRACT_NO, ")                    // 合同号
                .sql("    s.CASE_ID, ")                        // 案件号
                .sql("    s.CONTRACT_ID, ")                    // 合同ID
                .sql("    s.LAST_ARCHIVE_RESTORE_FLAG, ")      // 最后操作类型(ARCHIVE/RESTORE)
                .sql("    s.ARCHIVE_STATUS, ")                 // 归档状态
                .sql("    s.RESTORE_STATUS, ")                 // 恢复状态
                .sql("    s.LAST_ARCHIVE_TIME, ")              // 最后归档时间
                .sql("    s.LAST_RESTORE_TIME, ")              // 最后恢复时间
                .sql("    s.RESTORE_TYPE, ")                   // 恢复方式
                .sql("    s.REMARK, ")                         // 备注
                .sql("    s.CREATE_TIME, ")                    // 创建时间
                .sql("    s.UPDATE_TIME ")                     // 更新时间
                .sql("FROM SM_ARCHIVE_CASE_STATUS s ")
                .sql("WHERE 1=1 ");

        // 添加查询条件
        if (contractNo != null && !contractNo.trim().equals("")) {
            sql.sql("AND s.CONTRACT_NO LIKE ? ", "%" + contractNo.trim() + "%");
        }

        // 操作类型过滤
        if (operationType != null && !operationType.trim().equals("") && !"ALL".equals(operationType)) {
            if ("ARCHIVE".equals(operationType)) {
                sql.sql("AND s.LAST_ARCHIVE_RESTORE_FLAG ='ARCHIVE' ");
            } else if ("RESTORE".equals(operationType)) {
                sql.sql("AND s.LAST_ARCHIVE_RESTORE_FLAG ='RESTORE' ");
            }
        }

        // 归档时间范围
        if (archiveTimeStart != null && !archiveTimeStart.trim().equals("")) {
            sql.sql("AND (s.LAST_ARCHIVE_TIME IS NULL OR s.LAST_ARCHIVE_TIME >= to_date(?, 'yyyy-mm-dd')) ", archiveTimeStart);
        }

        if (archiveTimeEnd != null && !archiveTimeEnd.trim().equals("")) {
            sql.sql("AND (s.LAST_ARCHIVE_TIME IS NULL OR s.LAST_ARCHIVE_TIME < to_date(?, 'yyyy-mm-dd') + 1) ", archiveTimeEnd);
        }

        // 恢复时间范围
        if (restoreTimeStart != null && !restoreTimeStart.trim().equals("")) {
            sql.sql("AND (s.LAST_RESTORE_TIME IS NULL OR s.LAST_RESTORE_TIME >= to_date(?, 'yyyy-mm-dd')) ", restoreTimeStart);
        }

        if (restoreTimeEnd != null && !restoreTimeEnd.trim().equals("")) {
            sql.sql("AND (s.LAST_RESTORE_TIME IS NULL OR s.LAST_RESTORE_TIME < to_date(?, 'yyyy-mm-dd') + 1) ", restoreTimeEnd);
        }

        sql.sql("ORDER BY UPDATE_TIME DESC");

        // 使用标准分页机制
        this.makePagerNew_SQL(sql.end());

        // 设置查询条件到页面
        this.setTransientVar("contractNo", contractNo);
        this.setTransientVar("archiveTimeStart", archiveTimeStart);
        this.setTransientVar("archiveTimeEnd", archiveTimeEnd);
        this.setTransientVar("restoreTimeStart", restoreTimeStart);
        this.setTransientVar("restoreTimeEnd", restoreTimeEnd);
        this.setTransientVar("operationType", operationType);

        return success();
    }

    /**
     * 查询指定案件的详细归档/恢复记录
     */
    public Object actQueryDetail() {
        this.validateAuth();
        String caseId = request("caseId").stringValue();
        String tableName = request("tableName").stringValue();
        String batchId = request("batchId").stringValue();

        if (caseId == null || caseId.trim().equals("")) {
            this.setTransientVar("errorMsg", "案件ID不能为空");
            return success();
        }

        logger.info("查询案件详细归档记录 - 案件ID: " + caseId);

        // 构建详细记录查询SQL
        SqlBuilder sql = SQL.begin()
                .sql("SELECT ")
                .sql("    d.ID, ")
                .sql("    d.CASE_ID, ")
                .sql("    d.CONTRACT_ID, ")
                .sql("    d.CONTRACT_NO, ")
                .sql("    d.ARCHIVE_RESTORE_FLAG, ")          // 操作类型
                .sql("    d.ARCHIVE_RESTORE_DATE, ")          // 操作时间
                .sql("    d.TABLE_NAME, ")                    // 表名
                .sql("    d.DATABASE_NAME, ")                 // 数据库名
                .sql("    d.RESTORE_TYPE, ")                  // 恢复类型
                .sql("    d.ARCHIVE_RESTORE_RECORD_COUNT, ")          // 记录数量
                .sql("    d.BATCH_ID, ")                      // 批次ID
                .sql("    d.REMARK, ")                        // 备注
                .sql("    d.CREATE_TIME ")                    // 创建时间
                .sql("FROM SM_ARCHIVE_CASE_DETAIL d ")
                .sql("WHERE d.CASE_ID = ? ", caseId);

        if (tableName != null && !tableName.trim().equals("")) {
            sql.sql("AND d.TABLE_NAME = ? ", tableName);
        }

        if (batchId != null && !batchId.trim().equals("")) {
            sql.sql("AND d.BATCH_ID = ? ", batchId);
        }

        sql.sql("ORDER BY d.CREATE_TIME DESC");

        // 使用标准分页机制
        this.makePagerNew_SQL(sql.end());
        this.setTransientVar("caseId", caseId);
        this.setTransientVar("tableName", tableName);
        this.setTransientVar("batchId", batchId);

        return success();
    }

    /**
     * 获取归档统计信息
     */
    public Object actStatistics() {
        this.validateAuth();
        logger.info("查询归档统计信息");

        try {
            // 统计总体情况
            String statisticsSql = "SELECT " +
                    "    COUNT(*) AS TOTAL_CASES, " +
                    "    SUM(CASE WHEN LAST_ARCHIVE_TIME IS NOT NULL THEN 1 ELSE 0 END) AS ARCHIVED_CASES, " +
                    "    SUM(CASE WHEN LAST_RESTORE_TIME IS NOT NULL THEN 1 ELSE 0 END) AS RESTORED_CASES, " +
                    "    SUM(CASE WHEN ARCHIVE_STATUS = 'SUCCESS' THEN 1 ELSE 0 END) AS SUCCESS_ARCHIVE_CASES, " +
                    "    SUM(CASE WHEN RESTORE_STATUS = 'SUCCESS' THEN 1 ELSE 0 END) AS SUCCESS_RESTORE_CASES " +
                    "FROM SM_ARCHIVE_CASE_STATUS";

            List<Map<String, Object>> statisticsResult = JdbcTemplateEx.getInstance().queryForList(statisticsSql);

            // 最近7天的操作统计
            String recentSql = "SELECT " +
                    "    TO_CHAR(d.ARCHIVE_RESTORE_DATE, 'YYYY-MM-DD') AS OPERATION_DATE, " +
                    "    d.ARCHIVE_RESTORE_FLAG, " +
                    "    COUNT(*) AS OPERATION_COUNT " +
                    "FROM SM_ARCHIVE_CASE_DETAIL d " +
                    "WHERE d.ARCHIVE_RESTORE_DATE >= SYSDATE - 7 " +
                    "GROUP BY TO_CHAR(d.ARCHIVE_RESTORE_DATE, 'YYYY-MM-DD'), d.ARCHIVE_RESTORE_FLAG " +
                    "ORDER BY OPERATION_DATE DESC, d.ARCHIVE_RESTORE_FLAG";

            List<Map<String, Object>> recentResult = JdbcTemplateEx.getInstance().queryForList(recentSql);

            this.setTransientVar("statistics", statisticsResult.get(0));
            this.setTransientVar("recentOperations", recentResult);

            return success();
        } catch (Exception e) {
            logger.error("查询归档统计信息失败", e);
            this.setTransientVar("errorMsg", "查询归档统计信息失败");
            return success();
        }
    }


    private void validateAuth() {
        SQL validSql = SQL.begin().sql("SELECT model_id FROM SM_ROLE_MODEL srm ,SM_ROLE_POSITION srp WHERE srm.ROLE_ID = srp.ROLE_ID AND srp.POSITION_ID = ? and srm.model_id = '7000000001' ", this.getPositionId()).end();
        List validList = JdbcTemplateEx.getInstance().find(validSql);
        if (validList ==null || validList.size()==0) {
            try {
                this.getResponse().getWriter().print("<b><font color='#FF0000'>警告：禁止越权访问[归档日志记录查询]</font></b>");
                throw Exceptions.code("越权访问-[归档日志记录查询]！");
            } catch (IOException e) {
                e.printStackTrace();
                success();
            }
        }

    }
}
