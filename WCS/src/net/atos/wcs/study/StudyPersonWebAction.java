package net.atos.wcs.study;

import net.atos.wcs.entity.study.StudyInfo;
import net.atos.wcs.entity.study.StudyPerson;
import net.atos.wcs.repossession.web.PageModel;
import net.atos.wcs.study.utils.FileTransferToPdfUtil;
import net.atos.wcs.study.utils.StudyWebAction;
import org.apache.commons.lang.StringUtils;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.springframework.context.i18n.LocaleContextHolder;
import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.EntityManager;
import workbench.entities.generated.User;
import workbench.utils.ExcelExportUtils;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.Charset;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 职责：学习情况处理类
 *
 * @author linjl
 */
public class StudyPersonWebAction extends StudyWebAction {
    private static final String MODEL_ID_VIEW = "2025080521";
    private static final String MODEL_NAME_VIEW = "文件查看及学习";
    private static final String MODEL_ID_EXPORT = "2025080522";
    private static final String MODEL_NAME_EXPORT = "学习记录导出";

    /**
     * 功能：列表查询ajax
     */
    public Object actQuery() {
        this.validateAuth(MODEL_ID_VIEW, MODEL_NAME_VIEW);
        SqlBuilder sqlBuilder2 = SQL.begin().sql("select * from (").sql(getSqlBuilder().end()).sql(") xxx where xxx.userId = ?",getUserId());
        sqlBuilder2.sql(" and (xxx.openStatus is null or xxx.openStatus in (0,1,3))");
        sqlBuilder2.sql(" order by CASE WHEN xxx.fileType in ('t2','t3') then 0 else 1 end,fileType asc,xxx.createTime desc ");
        List<?> lists2 = JdbcTemplateEx.getInstance().find(sqlBuilder2.end());
        this.setTransientVar("lists2", lists2);
        SqlBuilder sqlBuilder1 = SQL.begin().sql("select * from (").sql(getSqlBuilder().end()).sql(") xxx where xxx.userId = ?",getUserId());
        sqlBuilder1.sql(" and xxx.openStatus in (2,4,5)");
        sqlBuilder1.sql(" order by CASE WHEN xxx.fileType in ('t2','t3') then 0 else 1 end,fileType asc,xxx.createTime desc ");
        PageModel pageModel = new PageModel(JdbcTemplateEx.getInstance(), sqlBuilder1.end());
        int pageNo = request("moveToPage").intValue();
        List lists = pageModel.fetchPage(pageNo);
        fixData(lists);
        this.setTransientVar("lists", lists);
        this.setTransientVar("pageModel", pageModel);
        return success();
    }

    private SqlBuilder getSqlBuilder() {
        String openTime = request("openTime").stringValue();
        String ltopenTime = request("ltopenTime").stringValue();
        String gtopenTime = request("gtopenTime").stringValue();
        SqlBuilder sqlBuilder = SQL.begin().sql("SELECT " +
                "INFO.ID as id" +
                ",INFO.FILE_TITLE as fileTitle" +
                ",INFO.STUDY_TIME as studyTime" +
                ",INFO.IS_STUDY as isStudy" +
                ",INFO.FILE_TYPE as fileType" +
                ",INFO.FILE_PATH as filePath" +
                ",INFO.FILE_SIZE as fileSize" +
                ",INFO.FILE_EXT as fileExt" +
                ",INFO.FILE_TITLE || '.' || INFO.FILE_EXT as fullName" +
                ",INFO.UPDATE_USER_NAME as updateUserName" +
                ",INFO.UPDATE_USER as updateUser" +
                ",INFO.CREATE_USER_NAME as createUserName" +
                ",INFO.CREATE_USER as createUser" +
                ",INFO.CREATE_TIME as createTime" +
                ",INFO.UPDATE_TIME as updateTime" +
                ",INFO.DELETE_TIME as deleteTime" +
                ",INFO.CREATE_POSITION as createPosition" +
                ",INFO.IS_DELETE as isDelete" +
                ",INFO.FILE_AUTH as fileAuth" +
                ",uuu.user_name_cn as userName" +
                ",uuu.org_name as orgName" +
                ",bb.user_ip as userIp" +
                ",uuu.user_id as userId" +
                ",bb.open_status as openStatus" +
                ",bb.open_time as openTime" +
                " from study_study_info info CROSS JOIN (" +
                " SELECT " +
                "    u.user_id," +
                "    u.user_name_cn," +
                "    CASE " +
                "        WHEN r.user_id IS NOT NULL THEN r.org_name" +
                "        ELSE '资产管理组'" +
                "    END AS org_name" +
                "    ," +
                "     CASE " +
                "        WHEN r.user_id IS NOT NULL THEN 1" +
                "        ELSE 2" +
                "     END AS user_type" +
                " FROM " +
                "    sm_user u" +
                " LEFT JOIN (" +
                "    select P.user_Id as user_id, I.AGENT_NAME as org_name from  SM_USER_POSITION  P inner join BD_AGENT_INFOMATION I ON P.POSITION_ID = I.POSITION_ID " +
                " ) r ON u.user_id = r.user_id  ) uuu  " );

        if (StringUtils.isNotBlank(openTime) || StringUtils.isNotBlank(gtopenTime) || StringUtils.isNotBlank(ltopenTime)) {
            sqlBuilder.sql(" inner join ");
        } else {
            sqlBuilder.sql(" left join ");
        }
        sqlBuilder.sql(" study_study_person bb on info.id = bb.si_id and uuu.user_id = bb.user_id  " +
                " where info.is_delete='0'");

        this.queryLike(sqlBuilder, "userName", "uuu.user_name_cn");
        this.queryLike(sqlBuilder, "fileTitle", "info.file_title");
        this.queryDate(sqlBuilder, "openTime", "bb.open_time");

        sqlBuilder.sql(" and ( ( info.file_type in ('t2','t3') and  uuu.user_type = 2) or info.file_type not in ('t2','t3')) ");
        return sqlBuilder;
    }

    /**
     * 功能：列表查询ajax
     */
    public Object actAll() {
        this.validateAuth(MODEL_ID_EXPORT, MODEL_NAME_EXPORT);
        SqlBuilder sqlBuilder = getSqlBuilder();
        sqlBuilder.sql(" order by CASE WHEN info.file_type in ('t2','t3') then 0 else 1 end,info.file_type asc,info.create_time desc ");
        SQL sql = sqlBuilder.end();
        if (StringUtils.equals(request("download").stringValue(), "true")) {
            return doExportData(sql);
        } else {
            PageModel pageModel = new PageModel(JdbcTemplateEx.getInstance(), sql);
            int pageNo = request("moveToPage").intValue();
            List lists = pageModel.fetchPage(pageNo);
            fixData(lists);
            this.setTransientVar("lists", lists);
            this.setTransientVar("pageModel", pageModel);
            return success();
        }

    }

    private Object doExportData(SQL sql) {

        try {
            getResponse().setContentType("application/octet-stream;charset=ISO8859-1");
            String filename = "学习记录.xls";
            String downFileName = new String(filename.getBytes(Charset.forName("GBK")),
                    "ISO8859-1");
            String inlineType = "attachment"; // 是否内联附件
            getResponse().setHeader("Content-Disposition",
                    inlineType + ";filename=" + downFileName);
            getResponse().flushBuffer();
        }catch (Exception e) {
            e.printStackTrace();
        }


        // 准备测试数据
        List<Map<String, Object>> dataList = JdbcTemplateEx.getInstance().find(sql);
        fixData(dataList);
        // 定义表头
        ResourceBundle bundle = ResourceBundle.getBundle("workbench_strings", LocaleContextHolder.getLocale());
        String[] headers = {bundle.getString("study.studyInfo.fileType")
                , bundle.getString("study.studyInfo.fileTitle")
                , bundle.getString("study.studyInfo.createTime")
                , bundle.getString("study.studyInfo.isStudy")
                , bundle.getString("study.studyPerson.userOrg")
                , bundle.getString("study.studyPerson.userName")
                , bundle.getString("study.studyPerson.openStatus")
                , bundle.getString("study.studyPerson.openTime")};

        // 定义列映射
        String[] columnMappings = {"fileType", "fullName", "createTime", "isStudy", "orgName", "userName", "openStatus", "openTime"};

        // 创建数据转换器
        ExcelExportUtils.SimpleDataConverter converter = new ExcelExportUtils.SimpleDataConverter();

        // 设置日期格式映射
        Map<String, String> dateFormatMap = new HashMap<String, String>();
        dateFormatMap.put("createTime", "yyyy-MM-dd");  // 出生日期只显示日期
        dateFormatMap.put("openTime", "yyyy-MM-dd HH:mm:ss");  // 入职时间显示完整时间
        converter.setDateFormatMap(dateFormatMap);

        // 设置枚举映射
        Map<String, Map<String, String>> enumMappings = new HashMap<String, Map<String, String>>();

        Map<String, String> isStudyMap = new HashMap<String, String>();
        isStudyMap.put("1", bundle.getString("study.studyInfo.yes"));
        isStudyMap.put("0", bundle.getString("study.studyInfo.no"));
        enumMappings.put("isStudy", isStudyMap);

        Map<String, String> fileTypeMap = new HashMap<String, String>();
        for (int i = 1; i <= 7; i++) {
            fileTypeMap.put("t" + i, bundle.getString("study.studyInfo.fileType.t" + i));
        }
        enumMappings.put("fileType", fileTypeMap);


        Map<String, String> openStatusMap = new HashMap<String, String>();
        for (int i = 0; i <= 5; i++) {
            openStatusMap.put("" + i, bundle.getString("study.studyInfo.openStatus" + i));
        }
        enumMappings.put("openStatus", openStatusMap);
        converter.setEnumMappings(enumMappings);

        // 创建带转换器的工作簿
        HSSFWorkbook wb = ExcelExportUtils.createWorkbook("学习记录", headers, dataList, columnMappings, converter);


        try {
            wb.write(getResponse().getOutputStream());
            getResponse().flushBuffer();
        } catch (IOException e) {
            System.err.println("导出失败：" + e.getMessage());
        }
        return success();
    }


    private void fixData(List<Map<String, Object>> dataList) {
        if (dataList != null) {
            for (Map<String, Object> data : dataList) {
                String isStudy = (String) data.get("isStudy");
                if (StringUtils.isBlank(isStudy)) {
                    isStudy = "0";
                    data.put("isStudy", isStudy);
                }

                BigDecimal openStatus = (BigDecimal) data.get("openStatus");
                if (StringUtils.equals("1", isStudy)) {
                    if (openStatus == null || openStatus.intValue() == 0) {
                        data.put("openStatus", 0);
                    }
                } else {
                    if (openStatus == null || openStatus.intValue() == 0) {
                        data.put("openStatus", 3);
                    }
                }

            }
        }
    }


    public Object  actView() throws Exception{
        this.validateAuth(MODEL_ID_VIEW, MODEL_NAME_VIEW);
        String id = request("id").stringValue();
        if(StringUtils.isBlank(id)) {
            throw new Exception("参数异常，不能缺少id");
        }

        SQL sql= SQL.begin().sql("from StudyPerson sp where sp.siId=? and sp.userId =?",id,getUserId()).end();
        StudyPerson person = (StudyPerson) HibernateTemplateEx.getInstance().findOneByHql(sql);
        StudyInfo info = (StudyInfo) HibernateTemplateEx.getInstance().get(StudyInfo.class,id);
        if(info == null || StringUtils.equals("1",info.getIsDelete())) {
            throw new Exception("文件记录不存在无法查看");
        }
        Date now  = new Date();
        String userId = this.getUserId();
        User user = (User) EntityManager.get(User.class, userId);
        if(person == null) {
            person = new StudyPerson();
            person.setUserId(getUserId());
            person.setSiId(id);
            person.setCreatePosition(getPositionId());
            person.setCreateTime(now);
            person.setIsDelete("0");


            if (user != null) {
                person.setUserId(userId);
                person.setUserName(user.getUserNameCn());
            }
        }

        if( StringUtils.equals("1",info.getIsStudy())) {
            if(person.getOpenStatus() == null || person.getOpenStatus() == 0 || person.getOpenStatus() == 3 || person.getOpenStatus() == 4) {
                person.setOpenStatus(1);
            }
        }else {//不需要学习
            if(person.getOpenStatus() == null || person.getOpenStatus() != 5) {
                person.setOpenStatus(4);
            }
        }
        person.setOpenTime(now);
        HibernateTemplateEx.getInstance().saveOrUpdate(person);
        if(StringUtils.isBlank( person.getUserIp())) {
            person.setUserIp(getRequest().getRemoteAddr());
        }

        File file = new File(info.getFilePath());
        if (file.exists() && file.canRead()) {
            String pdfname = file.getName() + ".pdf";
            File pdfFile = new File(file.getParent() + "/" + pdfname);
            if (!pdfFile.exists() || pdfFile.lastModified() < file.lastModified() || pdfFile.length() == 0) {
                FileTransferToPdfUtil.toPdf(info.getFileExt(),file, pdfFile);
            }
            file = pdfFile;
        }

        //window.parent.contentFrame.location = "<%=basePath%>collection/cases/actions/pdf/viewAttachmentPdf.jsp?objectName=Attachment&objectEvent=ShowImsPdfPage&pdfFileName="
        //					+ fileName + "&pdfFilePath=" + filePath + "&userName=" + userName + "&viewTime=" + getCurrTime();
        this.setTransientVar("pdfFileName", file.getName());
        this.setTransientVar("pdfFilePath", file.getParent().replaceAll("\\\\","/"));
        this.setTransientVar("userName", URLEncoder.encode( user.getUserNameCn()));
        this.setTransientVar("studyInfo", info);
        this.setTransientVar("studyPerson", person);

        if(StringUtils.equals(info.getIsStudy(),"1") && (person.getOpenStatus() == null || person.getOpenStatus() == 0 || person.getOpenStatus() == 1 || person.getOpenStatus() == 3)) {
            this.setTransientVar("needStudy",  true);
        }else {
            this.setTransientVar("needStudy",  false);
        }
        this.setTransientVar("id",  id);
        DateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        this.setTransientVar("viewTime", df.format(new Date()) );
        return finish();
    }

    /**
     * 功能：完成学习/查看
     * @return
     * @throws Exception
     */
    public Object  actStudyFinish() throws Exception{
        String id = request("id").stringValue();
        if(StringUtils.isBlank(id)) {
            throw new Exception("参数异常，不能缺少id");
        }

        SQL sql= SQL.begin().sql("from StudyPerson sp where sp.siId=? and sp.userId =?",id,getUserId()).end();
        StudyPerson person = (StudyPerson) HibernateTemplateEx.getInstance().findOneByHql(sql);
        StudyInfo info = (StudyInfo) HibernateTemplateEx.getInstance().get(StudyInfo.class,id);
        if(info == null || StringUtils.equals("1",info.getIsDelete())) {
            throw new Exception("文件记录不存在无法查看");
        }
        Date now  = new Date();
        String userId = this.getUserId();
        User user = (User) EntityManager.get(User.class, userId);
        if(person == null) {
            person = new StudyPerson();
            person.setUserId(getUserId());
            person.setSiId(id);
            person.setCreatePosition(getPositionId());
            person.setCreateTime(now);
            person.setIsDelete("0");


            if (user != null) {
                person.setUserId(userId);
                person.setUserName(user.getUserNameCn());
            }
        }

        if( StringUtils.equals("1",info.getIsStudy())) {
            if(person.getOpenStatus() == null || person.getOpenStatus() != 5) {
                person.setOpenStatus(2);
            }
        }else {//不需要学习
            if(person.getOpenStatus() == null || person.getOpenStatus() != 5) {
                person.setOpenStatus(4);
            }
        }
        if(StringUtils.isBlank( person.getUserIp())) {
            person.setUserIp(getRequest().getRemoteAddr());
        }
        person.setUpdateTime(now);
        HibernateTemplateEx.getInstance().saveOrUpdate(person);
        return success("学习完成");
    }
}
