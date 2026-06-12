package net.atos.wcs.outAutoAssign.web;

import org.apache.commons.collections.CollectionUtils;
import org.apache.log4j.Logger;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.web.DaoWebAction;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.utils.DateUtils;
import workbench.utils.ExcelExportUtils;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.*;

import net.atos.wcs.exportLog.service.ExportDownloadLogService;

/**
 * 自动派案记录查询WebAction
 */
public class OutAutoAssignLogWebAction extends DaoWebAction {
    Logger logger = Logger.getLogger(OutAutoAssignLogWebAction.class);

    private static final String MODEL_ID = "2000007219";
    private static final String MODEL_NAME = "外包自动派案记录";

    /**
     * 查询派案记录列表
     */
    public Object actQuery() {
        this.validateAuth(MODEL_ID, MODEL_NAME);
        String assignDateStart = request("assignDateStart").stringValue();
        String assignDateEnd = request("assignDateEnd").stringValue();
        String isSuccess = request("isSuccess").stringValue();
        String positionId = request("positionId").stringValue();

        // 设置默认时间范围为最近1个月（使用业务日期）
        if (assignDateStart == null || assignDateStart.trim().equals("")) {
            Date businessDate = DateUtils.getBusinessDate("0001");
            Calendar cal = Calendar.getInstance();
            cal.setTime(businessDate);
            cal.add(Calendar.MONTH, -1);
            assignDateStart = new SimpleDateFormat("yyyy-MM-dd").format(cal.getTime());
        }

        if (assignDateEnd == null || assignDateEnd.trim().equals("")) {
            Date businessDate = DateUtils.getBusinessDate("0001");
            assignDateEnd = new SimpleDateFormat("yyyy-MM-dd").format(businessDate);
        }

        // 构建查询SQL
        SqlBuilder sql = SQL.begin()
                .sql("SELECT ")
                .sql("    l.ID, ")
                .sql("    l.ASSIGN_DATE, ")         // 委案日期
                .sql("    l.CONTRACT_NO, ")         // 合同号
                .sql("    l.OVERDUE_DD, ")          // 逾期天数
                .sql("    l.PROPOSAL_NBR, ")        // BR号
                .sql("    l.STATE_NME, ")           // 省份
                .sql("    l.PLAC_TYPE, ")           // 外包类型
                .sql("    l.PLAC_AMOUNT, ")         // 外包金额
                .sql("    l.TASK_CATEGORY_ID, ")    // 任务队列ID
                .sql("    l.AGENT_NAME, ")          // OCA公司名称
                .sql("    l.HAND, ")                // 手别
                .sql("    l.HIT_LEVEL, ")           // 命中层级
                .sql("    l.REMARK, ")              // 命中描述
                .sql("    l.IS_SUCCESS, ")          // 是否成功
                .sql("    l.FAIL_REASON, ")         // 失败原因
                .sql("    l.DUE_DATE, ")            // 退案日期
                .sql("    l.ASSIGN_PERSON ")        // 派案人
                .sql("FROM PM_OUT_AUTOASSIGN_LOG l ")
                .sql("WHERE 1=1 ");

        // 添加查询条件
        if (assignDateStart != null && !assignDateStart.trim().equals("")) {
            sql.sql("AND l.ASSIGN_DATE >= to_date(?, 'yyyy-mm-dd') ", assignDateStart);
        }

        if (assignDateEnd != null && !assignDateEnd.trim().equals("")) {
            sql.sql("AND l.ASSIGN_DATE < to_date(?, 'yyyy-mm-dd') + 1 ", assignDateEnd);
        }

        if (isSuccess != null && !isSuccess.trim().equals("")) {
            sql.sql("AND l.IS_SUCCESS = ? ", isSuccess);
        }

        if (positionId != null && !positionId.trim().equals("")) {
            sql.sql("AND l.POSITION_ID = ? ", positionId);
        }

        sql.sql("ORDER BY l.ASSIGN_DATE DESC, l.ID DESC");

        // 使用标准分页机制
        this.makePagerNew_SQL(sql.end());
        this.setTransientVar("assignDateStart", assignDateStart);
        this.setTransientVar("assignDateEnd", assignDateEnd);
        this.setTransientVar("isSuccess", isSuccess);
        this.setTransientVar("positionId", positionId);

        return success();
    }

    /**
     * 导出派案记录(消息内容入口)
     */
    public Object actExportFromMessage() {
        return export(false);
    }
    /**
     * 导出派案记录
     */
    public Object actExport() {
        this.validateAuth(MODEL_ID, MODEL_NAME);
        return export(true);
    }

    private Object export(boolean includeHitInfo) {

        // 重用查询逻辑，但不分页
        String assignDateStart = request("assignDateStart").stringValue();
        String assignDateEnd = request("assignDateEnd").stringValue();
        String isSuccess = request("isSuccess").stringValue();
        String positionId = request("positionId").stringValue();

        // 构建查询SQL（获取原始数据）
        SqlBuilder sql = SQL.begin()
                .sql("SELECT ")
                .sql("    l.ID, ")
                .sql("    l.ASSIGN_DATE, ")         // 委案日期
                .sql("    l.CONTRACT_NO, ")         // 合同号
                .sql("    l.OVERDUE_DD, ")          // 逾期天数
                .sql("    l.PROPOSAL_NBR, ")        // BR号
                .sql("    l.STATE_NME, ")           // 省份
                .sql("    l.PLAC_TYPE, ")           // 外包类型
                .sql("    l.PLAC_AMOUNT, ")         // 外包金额
                .sql("    l.POSITION_ID, ")         // 岗位ID
                .sql("    l.AGENT_NAME, ")          // OCA公司名称
                .sql("    l.HAND, ");               // 手别
        if (includeHitInfo) {
            sql.sql("    l.HIT_LEVEL, ")            // 命中层级
                    .sql("    l.REMARK, ");         // 命中描述
        }
        sql.sql("    l.IS_SUCCESS, ")               // 是否成功
                .sql("    l.FAIL_REASON, ")         // 失败原因
                .sql("    l.DUE_DATE, ")            // 退案日期
                .sql("    l.ASSIGN_PERSON ")        // 派案人
                .sql("FROM PM_OUT_AUTOASSIGN_LOG l ")
                .sql("WHERE 1=1 ");

        // 添加相同的查询条件
        if (assignDateStart != null && !assignDateStart.trim().equals("")) {
            sql.sql("AND l.ASSIGN_DATE >= to_date(?, 'yyyy-mm-dd') ", assignDateStart);
        }

        if (assignDateEnd != null && !assignDateEnd.trim().equals("")) {
            sql.sql("AND l.ASSIGN_DATE < to_date(?, 'yyyy-mm-dd') + 1 ", assignDateEnd);
        }

        if (isSuccess != null && !isSuccess.trim().equals("")) {
            sql.sql("AND l.IS_SUCCESS = ? ", isSuccess);
        }

        if (positionId != null && !positionId.trim().equals("")) {
            sql.sql("AND l.POSITION_ID = ? ", positionId);
        }

        sql.sql("ORDER BY l.ASSIGN_DATE DESC, l.ID DESC");

        List<?> list = JdbcTemplateEx.getInstance().find(sql.end());

        // 记录导出操作日志
        try {
            ExportDownloadLogService.logExportDownload(
                    "自动派案记录导出",           // 功能名称
                    "AUTO_ASSIGN_LOG_EXPORT",   // 功能代码
                    this.getUserId(),           // 操作用户ID
                    this.getUserName(),         // 操作用户姓名
                    this.getPositionId(),       // 岗位ID
                    this.getRequest()           // HTTP请求对象
            );
        } catch (Exception e) {
            logger.warn("记录导出操作日志失败", e);
        }

        // 直接下载到PC
        downToPc(list, includeHitInfo);

        return null;
    }

    /**
     * 下载Excel文件到PC
     *
     * @param dataList 数据列表
     */
    private void downToPc(List<?> dataList, boolean includeHitInfo) {
        try {
            // 创建工作簿并添加工作表
            HSSFWorkbook wb = addAssignmentLogSheet(new HSSFWorkbook(), dataList, includeHitInfo);

            // 下载到客户端
            ExcelExportUtils.downloadToClient(getResponse(), wb, null, "派案记录");

            logger.info("Excel文件下载成功，数据行数：" + dataList.size());

        } catch (Exception e) {
            logger.error("导出Excel异常：" + e.getMessage(), e);
        }
    }

    /**
     * 添加派案记录工作表到现有工作簿
     * 支持多工作表功能：可以循环调用此方法向同一个工作簿添加多个工作表
     *
     * @param wb       现有的Excel工作簿（支持多工作表）
     * @param dataList 数据列表
     * @return HSSFWorkbook 返回传入的工作簿（便于链式调用）
     */
    private HSSFWorkbook addAssignmentLogSheet(HSSFWorkbook wb, List<?> dataList, boolean includeHitInfo) {
        String[] headers;
        String[] columnMappings;
        if (includeHitInfo) {
            // 定义表头
            headers = new String[]{
                    "委案日期", "合同号", "逾期天数", "BR号", "省份",
                    "外包类型", "外包金额", "岗位ID", "OCA公司名称", "手别", "命中层级", "命中描述",
                    "是否成功", "失败原因", "退案日期", "派案人"
            };

            // 定义列映射（数据库字段名 -> 显示顺序）
            columnMappings = new String[]{
                    "ASSIGN_DATE", "CONTRACT_NO", "OVERDUE_DD", "PROPOSAL_NBR", "STATE_NME",
                    "PLAC_TYPE", "PLAC_AMOUNT", "POSITION_ID", "AGENT_NAME", "HAND", "HIT_LEVEL", "REMARK",
                    "IS_SUCCESS", "FAIL_REASON", "DUE_DATE", "ASSIGN_PERSON"
            };
        } else {
            // 消息内容入口导出不包含命中层级、命中描述
            headers = new String[]{
                    "委案日期", "合同号", "逾期天数", "BR号", "省份",
                    "外包类型", "外包金额", "岗位ID", "OCA公司名称", "手别",
                    "是否成功", "失败原因", "退案日期", "派案人"
            };

            columnMappings = new String[]{
                    "ASSIGN_DATE", "CONTRACT_NO", "OVERDUE_DD", "PROPOSAL_NBR", "STATE_NME",
                    "PLAC_TYPE", "PLAC_AMOUNT", "POSITION_ID", "AGENT_NAME", "HAND",
                    "IS_SUCCESS", "FAIL_REASON", "DUE_DATE", "ASSIGN_PERSON"
            };
        }

        // 创建数据转换器
        ExcelExportUtils.SimpleDataConverter converter = new ExcelExportUtils.SimpleDataConverter();

        // 设置日期格式映射
        Map<String, String> dateFormatMap = new HashMap<String, String>();
        dateFormatMap.put("ASSIGN_DATE", ExcelExportUtils.DEFAULT_DATETIME_FORMAT);
        dateFormatMap.put("DUE_DATE", ExcelExportUtils.DEFAULT_DATE_FORMAT);
        converter.setDateFormatMap(dateFormatMap);

        // 设置枚举映射
        Map<String, Map<String, String>> enumMappings = new HashMap<String, Map<String, String>>();

        // 外包类型映射
        Map<String, String> placTypeMap = new HashMap<String, String>();
        placTypeMap.put("O", "外包收逾期款");
        placTypeMap.put("A", "外包收全款");
        placTypeMap.put("C", "外包收车");
        enumMappings.put("PLAC_TYPE", placTypeMap);

        // 是否成功映射
        Map<String, String> successMap = new HashMap<String, String>();
        successMap.put("1", "成功");
        successMap.put("0", "失败");
        enumMappings.put("IS_SUCCESS", successMap);

        converter.setEnumMappings(enumMappings);

        // 使用工具类向工作簿添加工作表
        return ExcelExportUtils.addSheetToWorkbook(wb, "派案记录", headers, dataList, columnMappings, converter);
    }

}
