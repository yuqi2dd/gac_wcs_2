package net.atos.wcs.kcss;

import com.oreilly.servlet.MultipartRequest;
import net.atos.wcs.entity.kcss.KcssFiles;
import net.atos.wcs.kcss.utils.KcssCommonWebAction;
import net.atos.wcs.study.utils.FileButFixUtil;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang.StringUtils;
import workbench.apps.css.functions.attachment.service.AttachmentHandler;
import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.EntityManager;
import workbench.core.web.WBFileRenamePolicy;
import workbench.entities.generated.User;
import workbench.exceptions.global.exceptions.Exceptions;

import java.io.File;
import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * 职责：经销商附件处理类
 *
 * @author linjl
 */
public class KcssFilesWebAction extends KcssCommonWebAction {

    /**
     * 功能：列表查询ajax
     */
    public Object actQuery() {
        SqlBuilder sqlBuilder =  SQL.begin().sql("SELECT " +
        	"ID as id" +
			",DEALER_ID as dealerId" +
			",CREATE_TIME as createTime" +
			",UPDATE_TIME as updateTime" +
			",DELETE_TIME as deleteTime" +
			",IS_DELETE as isDelete" +
			",CREATE_USER_NAME as createUserName" +
			",CREATE_USER as createUser" +
			",CREATE_POSITION as createPosition" +
			",FILE_TITLE as fileTitle" +
			",FILE_TYPE as fileType" +
			",FILE_PATH as filePath" +
			",FILE_SIZE as fileSize" +
			",FILE_EXT as fileExt" +
                " FROM KCSS_FILES where IS_DELETE = '0'");
        List<?> lists = JdbcTemplateEx.getInstance().find(sqlBuilder.end());
        this.setTransientVar("lists", lists);
        return success();
    }
    /**
     * 功能：删除
     */
    public Object actRemove() {
        String userId = getUserId();
        String id = request("id").stringValue();
        SqlBuilder sqlBuilder =  SQL.begin().sql("UPDATE KCSS_FILES SET IS_DELETE = '1' ,DELETE_TIME  = CURRENT_TIMESTAMP ");
        sqlBuilder.sql("WHERE ID =?", id);
        JdbcTemplateEx.getInstance().update(sqlBuilder.end());
        return success("删除成功");
    }

    /**
     * 功能：跳转编辑
     * @return
     */
    public Object actEdit() {
    	String id = request("id").stringValue();
		KcssFiles entity;
		if (StringUtils.isNotBlank(id)) {
			entity = (KcssFiles) HibernateTemplateEx.getInstance().get(KcssFiles.class,id);
		} else {
			entity = new KcssFiles();
		}
		this.setTransientVar("entity",entity);
		return success();
    }


    /**
     * 功能：保存
     */
    public Object actUpdate(){
        int maxPostSize = 50 * 1024 * 1024;//80M
        MultipartRequest multi = null;
        File file = null;
        String fullname = "";
        String fileTitle = "";
        String fileExt = "";
        try {
            String path = AttachmentHandler.getInstance().getAttachmentPath("kcss");
            multi = new MultipartRequest(getRequest(), path,
                    maxPostSize, "GBK", new WBFileRenamePolicy(true));
            file = multi.getFile("file");
            if (file != null && file.exists() && file.isFile()) {
                FileButFixUtil.checkFileSecurity(file);
                fullname = file.getName();
                fileTitle = FilenameUtils.removeExtension(fullname);
                fileExt = (FilenameUtils.getExtension(fullname)).toLowerCase();
                fullname = fileTitle + "." + fileExt;
                File newFile = new File(file.getParent() + "/" + UUID.randomUUID());
                file.renameTo(newFile);
                file = newFile;
            }
        } catch (Exception e) {
            if (e.getMessage().contains("limit of") || e.getMessage().contains("" + maxPostSize)) {
                return error("文件禁止超过50m");
            }
            e.printStackTrace();
            return error(e);
        }
        Date currentDate = new Date();
        KcssFiles entity = new KcssFiles();;
        String userId = this.getUserId();
        User user = (User) EntityManager.get(User.class, userId);
        entity.setCreateUser(userId);
        if (user != null) {
            entity.setCreateUser(userId);
            entity.setCreateUserName(user.getUserNameCn());
        }
        entity.setCreatePosition(this.getPositionId());


        try {
            if (file != null && file.exists() && file.isFile()) {
                String path = file.getAbsolutePath().replaceAll("\\\\", "/");
                entity.setFilePath(path);
                entity.setFileSize((int) file.length());
                entity.setFileExt(fileExt);
                entity.setFileTitle(fileTitle);
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw Exceptions.code("duplicated_upload_file_name");
        }

        entity.setIsDelete("0");//默认有效
        entity.setDeleteTime(null);
        entity.setCreateTime(new Date());
        entity.setDealerId(requestMult(multi, "dealerId",""));
        entity.setFileType(requestMult(multi, "fileType","dealer"));
        HibernateTemplateEx.getInstance().saveOrUpdate(entity);
        HibernateTemplateEx.getInstance().flush();
        HibernateTemplateEx.getInstance().clear();
        return success("上传成功");
    }

    /**
     * 功能：下载
     * @return
     * @throws IOException
     */
    public Object actDownload() throws IOException {
        String id = request("id").stringValue();
        KcssFiles entity = (KcssFiles) HibernateTemplateEx.getInstance().get(KcssFiles.class, id);
        boolean ispreview = request("preview").intValue(0) == 1; // 是否允许直接在浏览器内打开(如果浏览器能够预览此文件内容,
        String filename = entity.getFileTitle() + "." + (ispreview ? "pdf" : entity.getFileExt());
        File file = new File(entity.getFilePath());
        doDownload(file, filename, entity.getFileExt(), ispreview);
        return success();
    }
}
