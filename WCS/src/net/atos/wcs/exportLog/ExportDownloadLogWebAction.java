package net.atos.wcs.exportLog;

import org.apache.log4j.Logger;
import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.web.DaoWebAction;

import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 导出/下载操作日志查询WebAction
 */
public class ExportDownloadLogWebAction extends DaoWebAction {
    Logger logger = Logger.getLogger(ExportDownloadLogWebAction.class);

    /**
     * 查询导出/下载操作日志列表
     */
    public Object actQuery() {
        String functionCode = request("functionCode").stringValue();
        String operatorId = request("operatorId").stringValue();
        String operationTimeStart = request("operationTimeStart").stringValue();
        String operationTimeEnd = request("operationTimeEnd").stringValue();

        // 设置默认时间范围为最近1个月
        if (operationTimeStart == null || operationTimeStart.trim().equals("")) {
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.MONTH, -1);
            operationTimeStart = new SimpleDateFormat("yyyy-MM-dd").format(cal.getTime());
        }

        if (operationTimeEnd == null || operationTimeEnd.trim().equals("")) {
            operationTimeEnd = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        }

        // 构建查询SQL
        SqlBuilder sql = SQL.begin()
                .sql("SELECT ")
                .sql("    l.ID, ")
                .sql("    l.FUNCTION_NAME, ")        // 功能名称
                .sql("    l.FUNCTION_CODE, ")        // 功能代码
                .sql("    l.FILE_NAME, ")            // 文件名
                .sql("    l.OPERATOR_NAME, ")        // 操作用户姓名
                .sql("    l.POSITION_NAME, ")        // 岗位名称
                .sql("    l.OPERATION_TIME, ")       // 操作时间
                .sql("    l.IP_ADDRESS, ")           // IP地址
                .sql("    l.USER_AGENT ")            // 用户代理
                .sql("FROM PM_EXPORT_DOWNLOAD_LOG l ")
                .sql("WHERE 1=1 ");

        // 添加查询条件
        if (functionCode != null && !functionCode.trim().equals("")) {
            sql.sql("AND l.FUNCTION_CODE = ? ", functionCode);
        }

        if (operatorId != null && !operatorId.trim().equals("")) {
            sql.sql("AND l.OPERATOR_ID = ? ", operatorId);
        }

        if (operationTimeStart != null && !operationTimeStart.trim().equals("")) {
            sql.sql("AND l.OPERATION_TIME >= to_date(?, 'yyyy-mm-dd') ", operationTimeStart);
        }

        if (operationTimeEnd != null && !operationTimeEnd.trim().equals("")) {
            sql.sql("AND l.OPERATION_TIME < to_date(?, 'yyyy-mm-dd') + 1 ", operationTimeEnd);
        }

        sql.sql("ORDER BY l.OPERATION_TIME DESC, l.ID DESC");

        // 使用标准分页机制
        this.makePagerNew_SQL(sql.end());
        this.setTransientVar("functionCode", functionCode);
        this.setTransientVar("operatorId", operatorId);
        this.setTransientVar("operationTimeStart", operationTimeStart);
        this.setTransientVar("operationTimeEnd", operationTimeEnd);

        return success();
    }

    /**
     * 获取功能代码列表（用于下拉选择）
     */
    public Object actGetFunctionCodes() {
        SQL sql = SQL.begin()
                .sql("SELECT DISTINCT FUNCTION_CODE, FUNCTION_NAME FROM PM_EXPORT_DOWNLOAD_LOG ")
                .sql("ORDER BY FUNCTION_NAME")
                .end();
        
        List<?> functionList = JdbcTemplateEx.getInstance().find(sql);
        this.setTransientVar("functionList", functionList);
        
        return success();
    }
}
