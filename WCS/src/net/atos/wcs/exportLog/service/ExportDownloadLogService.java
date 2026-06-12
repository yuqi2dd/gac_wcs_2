package net.atos.wcs.exportLog.service;

import net.atos.wcs.entity.outAutoAssign.ExportDownloadLog;
import org.apache.log4j.Logger;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.utils.DateUtils;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;

/**
 * 导出/下载操作日志服务类
 * 用于记录各种功能的导出和下载操作日志
 */
public class ExportDownloadLogService {

    private static Logger logger = Logger.getLogger(ExportDownloadLogService.class);

    /**
     * 记录导出/下载操作日志
     *
     * @param functionName 功能名称
     * @param functionCode 功能代码
     * @param operatorId   操作用户ID
     * @param operatorName 操作用户姓名
     * @param positionId   岗位ID
     * @param request      HTTP请求对象（用于获取IP地址和User-Agent）
     */
    public static void logExportDownload(String functionName, String functionCode,
                                         String operatorId, String operatorName, String positionId,
                                         HttpServletRequest request) {
        try {
            ExportDownloadLog log = new ExportDownloadLog();

            // 设置基本信息
            log.setFunctionName(functionName);
            log.setFunctionCode(functionCode);
            log.setOperatorId(operatorId);
            log.setOperatorName(operatorName);
            log.setPositionId(positionId);

            // 设置时间
            Date currentTime = DateUtils.getSysDate();
            log.setOperationTime(currentTime);
            log.setCreateTime(currentTime);

            // 设置网络信息
            if (request != null) {
                log.setIpAddress(getClientIpAddress(request));
                log.setUserAgent(request.getHeader("User-Agent"));
            }

            // 保存日志
            HibernateTemplateEx.getInstance().save(log);

            logger.info("导出/下载操作日志记录成功 - 功能: " + functionName +
                    ", 用户: " + operatorName);

        } catch (Exception e) {
            logger.error("记录导出/下载操作日志失败 - 功能: " + functionName +
                    ", 用户: " + operatorName, e);
        }
    }

    /**
     * 获取客户端真实IP地址
     */
    private static String getClientIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }

        // 如果是多个IP，取第一个
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }

        return ip;
    }
}
