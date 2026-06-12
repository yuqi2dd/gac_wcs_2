package net.atos.wcs.study.utils;

import com.oreilly.servlet.MultipartRequest;
import net.sf.json.JSONObject;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang.StringEscapeUtils;
import org.apache.commons.lang.StringUtils;
import workbench.core.db.SqlBuilder;
import workbench.core.web.DaoWebAction;
import workbench.exceptions.global.exceptions.Exceptions;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.nio.charset.Charset;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Map;

/**
 * @author linjl
 * @date 2025/8/19
 */
public class StudyWebAction extends DaoWebAction {

    public void paraseJson(Map result) {
        JSONObject json = JSONObject.fromObject(result);
        this.setTransientVar("ajaxString", json.toString());
    }

    public Object success(String msg) {
        return result(msg, true);
    }

    public Object error(String msg) {
        return result(msg, false);
    }

    public Object error(Exception e) {
        return result(e.getMessage(), false);
    }

    private Object result(String msg, boolean success) {
        getResponse().setCharacterEncoding("UTF-8");
        getResponse().setContentType("application/json;charset=UTF-8");
        JSONObject obj = new JSONObject();
        obj.put("success", success);
        obj.put("msg", msg);
        try {
            getResponse().getWriter().write(obj.toString());
            getResponse().getWriter().close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public <T> T requestMult(MultipartRequest multi, String key, T defaultValue) {
        String value = multi.getParameter(key);
        if (value != null) {
            try {
                if (defaultValue instanceof String) {
                    return (T) value;
                } else if (defaultValue instanceof Integer) {
                    return (T) new Integer(value);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            return null;
        } else {
            return defaultValue;
        }
    }

    /**
     * 功能：设置模糊查询条件
     *
     * @param sqlBuilder
     * @param requestKey
     * @param sqlKey
     */
    public void queryLike(SqlBuilder sqlBuilder, String requestKey, String sqlKey) {
        String requestValue = request(requestKey).stringValue();
        if (StringUtils.isNotBlank(requestValue)) {
            sqlBuilder.sql(" and " + sqlKey + " like ? ", "%" + StringEscapeUtils.escapeSql(requestValue) + "%");
            this.setTransientVar(requestKey, requestValue);
        }
    }

    /**
     * 功能：设置普通查询条件
     *
     * @param sqlBuilder
     * @param requestKey
     * @param sqlKey
     */
    public void query(SqlBuilder sqlBuilder, String requestKey, String sqlKey) {
        String requestValue = request(requestKey).stringValue();
        if (StringUtils.isNotBlank(requestValue)) {
            sqlBuilder.sql(" and " + sqlKey + " = ? ", requestValue);
            this.setTransientVar(requestKey, requestValue);
        }
    }

    /**
     * 功能：时间查询
     *
     * @param sqlBuilder
     * @param requestKey
     * @param sqlKey
     */
    public void queryDate(SqlBuilder sqlBuilder, String requestKey, String sqlKey) {
        String requestValue = request(requestKey).stringValue();
        if (StringUtils.isNotBlank(requestValue)) {
            DateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            try {
                sqlBuilder.sql(" and " + sqlKey + " >= ? ", df.parse(requestValue + " 00:00:00"));
                sqlBuilder.sql(" and " + sqlKey + " <= ? ", df.parse(requestValue + " 23:59:59"));
            } catch (Exception e) {
                e.printStackTrace();
            }
            this.setTransientVar(requestKey, requestValue);
        }

        requestValue = request("lt" + requestKey).stringValue();
        if (StringUtils.isNotBlank(requestValue)) {
            DateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            try {
                sqlBuilder.sql(" and " + sqlKey + " >= ? ", df.parse(requestValue + " 00:00:00"));
            } catch (Exception e) {
                e.printStackTrace();
            }
            this.setTransientVar("lt" + requestKey, requestValue);
        }

        requestValue = request("gt" + requestKey).stringValue();
        if (StringUtils.isNotBlank(requestValue)) {
            DateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            try {
                sqlBuilder.sql(" and " + sqlKey + " <= ? ", df.parse(requestValue + " 23:59:59"));
            } catch (Exception e) {
                e.printStackTrace();
            }
            this.setTransientVar("gt" + requestKey, requestValue);
        }
    }


    public void doDownload(File file, String filename,String fileExt,boolean ispreview) {
        BufferedOutputStream output = null;
        BufferedInputStream input = null;
        if(!file.exists()) {
            throw Exceptions.code("文件不存在");
        }
        try {
            if (file.exists() && file.canRead()) {
                if (file.exists() && file.canRead()) {
                    if (ispreview) {
                        String pdfname = file.getName() + ".pdf";
                        File pdfFile = new File(file.getParent() + "/" + pdfname);
                        if (!pdfFile.exists() || pdfFile.lastModified() < file.lastModified() || pdfFile.length() == 0) {
                            FileTransferToPdfUtil.toPdf(fileExt, file, pdfFile);
                        }
                        file = pdfFile;
                    }
                }
                String mimetype = null;
                mimetype = "application/octet-stream;charset=ISO8859-1";
                getResponse().setContentType(mimetype);
                String ua = getRequest().getHeader("User-Agent"); // 获取终端类型
                String downFileName = new String(filename.getBytes(Charset.forName("GBK")),
                        "ISO8859-1");
                String inlineType = ispreview ? "inline" : "attachment"; // 是否内联附件
                getResponse().setHeader("Content-Disposition",
                        inlineType + ";filename=" + downFileName);
                getResponse().setContentLength((int) file.length()); // 设置下载内容大小
                output = new BufferedOutputStream(getResponse()
                        .getOutputStream());
                input = new BufferedInputStream(new FileInputStream(file));
                IOUtils.copy(input, output);
                getResponse().flushBuffer();
            }
        } catch (Exception eee) {
            eee.printStackTrace();
            logger.error("Download log file error", eee);
        } finally {
            IOUtils.closeQuietly(input);
            IOUtils.closeQuietly(output);
        }
    }
}
