package net.atos.wcs.study;

import com.oreilly.servlet.MultipartRequest;
import net.atos.wcs.entity.study.StudyInfo;
import net.atos.wcs.repossession.web.PageModel;
import net.atos.wcs.study.utils.FileButFixUtil;
import net.atos.wcs.study.utils.StudyWebAction;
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
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * 职责：学习资料处理类
 *
 * @author linjl
 */
public class StudyInfoWebAction extends StudyWebAction {
    private static final String MODEL_ID = "2025080520";
    private static final String MODEL_NAME = "文件管理";

    /**
     * 功能：列表查询ajax
     */
    public Object actQuery() {
        this.validateAuth(MODEL_ID, MODEL_NAME);
        SqlBuilder sqlBuilder = SQL.begin().sql("SELECT " +
                "ID as id" +
                ",FILE_TITLE as fileTitle" +
                ",STUDY_TIME as studyTime" +
                ",IS_STUDY as isStudy" +
                ",FILE_TYPE as fileType" +
                ",FILE_PATH as filePath" +
                ",FILE_SIZE as fileSize" +
                ",FILE_TITLE || '.' || FILE_EXT as fullName" +
                ",FILE_EXT as fileExt" +
                ",UPDATE_USER_NAME as updateUserName" +
                ",UPDATE_USER as updateUser" +
                ",CREATE_USER_NAME as createUserName" +
                ",CREATE_USER as createUser" +
                ",CREATE_TIME as createTime" +
                ",UPDATE_TIME as updateTime" +
                ",DELETE_TIME as deleteTime" +
                ",CREATE_POSITION as createPosition" +
                ",IS_DELETE as isDelete" +
                ",FILE_AUTH as fileAuth" +
                " FROM STUDY_STUDY_INFO where IS_DELETE = '0'");
        this.queryLike(sqlBuilder, "fileTitle", "file_title");
        this.query(sqlBuilder, "fileType", "file_type");
        this.queryDate(sqlBuilder, "createTime", "create_time");
        sqlBuilder.sql(" order by CASE WHEN file_type in ('t2','t3') then 0 else 1 end,file_type asc,create_time desc");


        SQL sql = sqlBuilder.end();
        PageModel pageModel = new PageModel(JdbcTemplateEx.getInstance(), sqlBuilder.end());
        int pageNo = request("moveToPage").intValue();
        List lists = pageModel.fetchPage(pageNo);
        this.setTransientVar("lists", lists);
        this.setTransientVar("pageModel", pageModel);
        return success();
    }

    /**
     * 功能：删除
     */
    public Object actRemove() {
        this.validateAuth(MODEL_ID, MODEL_NAME);
        String userId = request("userId").stringValue();
        String id = request("id").stringValue();
        SqlBuilder sqlBuilder = SQL.begin().sql("UPDATE STUDY_STUDY_INFO SET IS_DELETE = '1' ,DELETE_TIME  = CURRENT_TIMESTAMP ");
        sqlBuilder.sql(",UPDATE_USER =?", userId);
        sqlBuilder.sql("WHERE ID =?", id);
        JdbcTemplateEx.getInstance().update(sqlBuilder.end());
        return success("删除成功");
    }

    /**
     * 功能：跳转编辑
     *
     * @return
     */
    public Object actEdit() {
        this.validateAuth(MODEL_ID, MODEL_NAME);
        String id = request("id").stringValue();
        StudyInfo entity;
        if (StringUtils.isNotBlank(id)) {
            entity = (StudyInfo) HibernateTemplateEx.getInstance().get(StudyInfo.class, id);
        } else {
            entity = new StudyInfo();
        }

        if (StringUtils.isBlank(entity.getIsFeedback())) {
            entity.setIsFeedback("1");
        }
        if (StringUtils.isBlank(entity.getIsStudy())) {
            entity.setIsStudy("1");
            entity.setStudyTime(60);
        }

        if (entity.getFileAuth() == null) {
            entity.setFileAuth(1);
        }
        this.setTransientVar("entity", entity);
        return success();
    }

    /**
     * 功能：保存
     */
    public Object actUpdate() {
        this.validateAuth(MODEL_ID, MODEL_NAME);
        int maxPostSize = 50 * 1024 * 1024;//80M
        MultipartRequest multi = null;
        File file = null;
        String fullname = "";
        String fileTitle = "";
        String fileExt = "";
        try {
            String path = AttachmentHandler.getInstance().getAttachmentPath("study");
            multi = new MultipartRequest(getRequest(), path,
                    maxPostSize, "GBK", new WBFileRenamePolicy(true));
            file = multi.getFile("file");

            //判断文件是不是以

            if (file != null && file.exists() && file.isFile()) {
                FileButFixUtil.checkFileSecurity(file,new String[]{"doc","docx","ppt","pdf","txt","xlsx","xls","pptx"});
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
        String id = multi.getParameter("id");
        Date currentDate = new Date();
        StudyInfo entity = null;
        if (StringUtils.isNotBlank(id)) {
            entity = (StudyInfo) HibernateTemplateEx.getInstance().get(StudyInfo.class, id);
        } else {
            if (file == null || !file.exists()) {
                return error("文件不能为空");
            }
        }
        String userId = this.getUserId();
        User user = (User) EntityManager.get(User.class, userId);
        if (entity == null) {
            entity = new StudyInfo();
            entity.setIsStudy("1");
            entity.setCreateTime(currentDate);
            entity.setCreateUser(userId);
            if (user != null) {
                entity.setCreateUser(userId);
                entity.setCreateUserName(user.getUserNameCn());
            }
            entity.setCreatePosition(this.getPositionId());
        } else {
            entity.setUpdateTime(currentDate);
            entity.setUpdateUser(userId);
            if (user != null) {
                entity.setUpdateUser(userId);
                entity.setUpdateUserName(user.getUserNameCn());
            }
        }
        entity.setIsStudy(requestMult(multi, "isStudy", "0"));
        entity.setFileType(requestMult(multi, "fileType", "t1"));
        entity.setFileAuth(requestMult(multi, "fileAuth", 1));
        entity.setStudyTime(requestMult(multi, "studyTime", entity.getIsStudy().equals("1") ? 60 : 0));

        if (StringUtils.equals(entity.getIsStudy(), "1") && entity.getStudyTime() == null) {
            entity.setStudyTime(60);
        }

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

        if (StringUtils.isBlank(entity.getIsFeedback())) {
            entity.setIsFeedback("1");
        }
        if (StringUtils.isBlank(entity.getIsStudy())) {
            entity.setIsStudy("1");
        }

        if (entity.getFileAuth() == null) {
            entity.setFileAuth(1);
        }

        HibernateTemplateEx.getInstance().saveOrUpdate(entity);

        HibernateTemplateEx.getInstance().flush();
        HibernateTemplateEx.getInstance().clear();
        return success("保存成功");
    }

    public Object actDownload() throws IOException {
        // 校验权限 - 下载相关权限
        this.validateAuth(MODEL_ID, MODEL_NAME);
        this.downLoad();
        return success();
    }


    public Object actDownload2() throws IOException {
        // 校验权限 - 下载相关权限
        this.validateAuth("2025080521", "文件查看及学习");
        this.downLoad();
        return success();
    }

    private void downLoad(){
        String id = request("id").stringValue();
        StudyInfo entity =
                (StudyInfo) HibernateTemplateEx.getInstance().get(StudyInfo.class, id);
        boolean ispreview = request("preview").intValue(0) == 1; // 是否允许直接在浏览器内打开(如果浏览器能够预览此文件内容,
        String filename = entity.getFileTitle() + "." + (ispreview ? "pdf" : entity.getFileExt());
        File file = new File(entity.getFilePath());
        doDownload(file, filename, entity.getFileExt(), ispreview);
    }

}
