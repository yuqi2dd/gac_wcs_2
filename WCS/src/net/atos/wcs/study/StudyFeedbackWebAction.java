package net.atos.wcs.study;

import com.oreilly.servlet.MultipartRequest;
import net.atos.wcs.entity.study.StudyFeedback;
import net.atos.wcs.entity.study.StudyInfo;
import net.atos.wcs.entity.study.StudyPerson;
import net.atos.wcs.study.utils.FileButFixUtil;
import net.atos.wcs.study.utils.StudyWebAction;
import net.atos.wcs.study.utils.ZipUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang.StringUtils;
import workbench.apps.css.functions.attachment.service.AttachmentHandler;
import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.java.util.WorkbenchConfig;
import workbench.core.services.EntityManager;
import workbench.core.web.WBFileRenamePolicy;
import workbench.entities.generated.User;
import workbench.exceptions.global.exceptions.Exceptions;

import java.io.File;
import java.io.IOException;
import java.util.*;

/**
 * 职责：学习反馈处理类
 *
 * @author linjl
 */
public class StudyFeedbackWebAction extends StudyWebAction {
    private static final String MODEL_ID_VIEW = "2025080521";
    private static final String MODEL_NAME_VIEW = "文件查看及学习";


    /**
     * 功能：删除
     */
    public Object actRemove() {
        this.validateAuth(MODEL_ID_VIEW, MODEL_NAME_VIEW);
        String userId =  getUserId();
        String id = request("id").stringValue();
        SqlBuilder sqlBuilder = SQL.begin().sql("UPDATE STUDY_STUDY_FEEDBACK SET IS_DELETE = '1' ,DELETE_TIME  = CURRENT_TIMESTAMP ");
        sqlBuilder.sql("WHERE ID =?", id);
        JdbcTemplateEx.getInstance().update(sqlBuilder.end());
        StudyFeedback feedback = (StudyFeedback) HibernateTemplateEx.getInstance().get(StudyFeedback.class, id);
        if (feedback != null) {
            if (StringUtils.isNotBlank(feedback.getSiId())) {
                sqlBuilder = SQL.begin().sql("SELECT " +
                        "ID as id" +
                        " FROM STUDY_STUDY_FEEDBACK where IS_DELETE = '0'");
                sqlBuilder.sql(" and si_Id = ?", feedback.getSiId());
                sqlBuilder.sql(" and create_user = ?", getUserId());
                List<?> lists = JdbcTemplateEx.getInstance().find(sqlBuilder.end());
                if (lists.size() == 0) {
                    StudyInfo info = (StudyInfo) HibernateTemplateEx.getInstance().get(StudyInfo.class, feedback.getSiId());
                    if (info != null && StringUtils.isNotBlank(feedback.getSpId())) {
                        StudyPerson person = (StudyPerson) HibernateTemplateEx.getInstance().get(StudyPerson.class, feedback.getSpId());
                        if (person != null) {
                            if (StringUtils.equals(info.getIsStudy(), "1")) {
                                person.setOpenStatus(2);
                            } else {
                                person.setOpenStatus(4);
                            }
                            HibernateTemplateEx.getInstance().update(person);
                        }
                    }
                }
            }
        }

        return success("删除成功");
    }

    /**
     * 功能：跳转编辑
     *
     * @return
     */
    public Object actEdit() {
        this.validateAuth(MODEL_ID_VIEW, MODEL_NAME_VIEW);
        StudyFeedback entity = new StudyFeedback();
        String siId = request("siId").stringValue();
        entity.setSiId(siId);
        SQL sql = SQL.begin().sql("from StudyPerson sp where sp.siId=? and sp.userId =?", siId, getUserId()).end();
        StudyPerson person = (StudyPerson) HibernateTemplateEx.getInstance().findOneByHql(sql);
        if (person != null) {
            entity.setSpId(person.getId());
        }
        this.setTransientVar("entity", entity);


        SqlBuilder sqlBuilder = SQL.begin().sql("SELECT " +
                "ID as id" +
                ",SI_ID as siId" +
                ",SP_ID as spId" +
                ",CREATE_TIME as createTime" +
                ",UPDATE_TIME as updateTime" +
                ",DELETE_TIME as deleteTime" +
                ",FILE_TITLE as fileTitle" +
                ",FILE_TITLE || '.' || FILE_EXT as fullName" +
                ",FILE_EXT as fileExt" +
                ",CREATE_USER_NAME as createUserName" +
                ",CREATE_USER as createUser" +
                ",CREATE_POSITION as createPosition" +
                " FROM STUDY_STUDY_FEEDBACK where IS_DELETE = '0'");

        sqlBuilder.sql(" and si_Id = ?", siId);
        sqlBuilder.sql(" and create_user = ?", getUserId());
        sqlBuilder.sql(" order by CREATE_TIME asc ");

        List<?> lists = JdbcTemplateEx.getInstance().find(sqlBuilder.end());
        this.setTransientVar("lists", lists);

        return success();
    }

    /**
     * 功能：保存
     */
    public Object actUpdate() {
        this.validateAuth(MODEL_ID_VIEW, MODEL_NAME_VIEW);
        int maxPostSize = 50 * 1024 * 1024;//80M
        MultipartRequest multi = null;
        File file = null;
        String fullname = "";
        String fileTitle = "";
        String fileExt = "";
        try {
            String path = AttachmentHandler.getInstance().getAttachmentPath("study/feedback");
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
        String id = request("id").stringValue();
        Date currentDate = new Date();
        StudyFeedback entity = null;
        if (StringUtils.isNotBlank(id)) {
            entity = (StudyFeedback) HibernateTemplateEx.getInstance().get(StudyFeedback.class, id);
        }
        String userId = this.getUserId();
        User user = (User) EntityManager.get(User.class, userId);
        boolean isCreate = false;
        if (entity == null) {
            isCreate = true;
            entity = new StudyFeedback();
            entity.setCreateUser(userId);
            if (user != null) {
                entity.setCreateUser(userId);
                entity.setCreateUserName(user.getUserNameCn());
            }
            entity.setCreatePosition(this.getPositionId());
        } else {
            entity.setUpdateTime(currentDate);
        }
        entity.setSiId(requestMult(multi, "siId", ""));
        entity.setSpId(requestMult(multi, "spId", ""));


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

        if (StringUtils.isNotBlank(entity.getSpId())) {
            StudyPerson person = (StudyPerson) HibernateTemplateEx.getInstance().get(StudyPerson.class, entity.getSpId());
            if (person != null) {
                person.setOpenStatus(5);
                HibernateTemplateEx.getInstance().update(person);
            }
        }

        HibernateTemplateEx.getInstance().saveOrUpdate(entity);
        HibernateTemplateEx.getInstance().flush();
        HibernateTemplateEx.getInstance().clear();
        return success("反馈成功");
    }


    public Object actDownload() throws IOException {
        this.validateAuth(MODEL_ID_VIEW, MODEL_NAME_VIEW);
        String id = request("id").stringValue();
        StudyFeedback entity = (StudyFeedback) HibernateTemplateEx.getInstance().get(StudyFeedback.class, id);
        boolean ispreview = request("preview").intValue(0) == 1; // 是否允许直接在浏览器内打开(如果浏览器能够预览此文件内容,
        String filename = entity.getFileTitle() + "." + (ispreview ? "pdf" : entity.getFileExt());
        File file = new File(entity.getFilePath());
        doDownload(file, filename, entity.getFileExt(), ispreview);
        return success();
    }


    public Object actZip() throws IOException {
        this.validateAuth("2025080520", "文件管理");
        String siId = request("siId").stringValue();
        StudyInfo info = (StudyInfo) HibernateTemplateEx.getInstance().get(StudyInfo.class, siId);
        SQL sql = SQL.begin().sql("from StudyFeedback sf where sf.siId=? and sf.isDelete != '1'", siId).end();
        List<StudyFeedback> feedbacks = (List<StudyFeedback>) HibernateTemplateEx.getInstance().findByHQL(sql);
        String basePath = WorkbenchConfig.getWCSATMTPath();
        long fileName = System.currentTimeMillis();
        String zipDir = basePath + "/study/feedbacks" + fileName;
        String zipFile = basePath + "/study/feedbacks" + fileName + ".zip";
        Map<String,Integer> fileNameMap = new HashMap() ;
        for(StudyFeedback feedback : feedbacks) {
            try {
                String filename = "反馈-" + feedback.getCreateUserName();
                File srcFile = new File(feedback.getFilePath());
                if(srcFile.exists()) {
                    if(fileNameMap.containsKey(filename)) {
                        fileNameMap.put(filename , fileNameMap.get(filename) + 1);
                        filename += fileNameMap.get(filename);
                    }else {
                        fileNameMap.put(filename ,  1);
                    }
                    filename += "." + feedback.getFileExt();
                    FileUtils.copyFile(srcFile,new File(zipDir + "/" + filename));
                }
            }catch (Exception e) {
                e.printStackTrace();
            }
        }
        String fileTitle = "";
        if(info != null) {
            fileTitle += "《" + info.getFileTitle() + "." + info.getFileExt() +"》反馈结果";
        }
        String comment = fileTitle + "\r\n" + "下载用户：" + getUserId();

        File zipDirFile = new File(zipDir);
        if(!zipDirFile.exists() || zipDirFile.listFiles().length == 0) {
            FileUtils.touch(new File(zipDir + "/无人反馈"));
        }
        ZipUtils.zipDirectory(zipDir,zipFile, comment);
        doDownload(new File(zipFile),fileTitle + ".zip" , "zip" , false);
        FileUtils.deleteQuietly(new File(zipFile));
        FileUtils.deleteQuietly(new File(zipDir));
        return success();
    }
}
