package net.atos.wcs.kcss;

import com.oreilly.servlet.MultipartRequest;
import net.atos.wcs.entity.kcss.KcssDealer;
import net.atos.wcs.entity.kcss.KcssLitigation;
import net.atos.wcs.entity.kcss.KcssUgarantorUser;
import net.atos.wcs.entity.kcss.KcssVin;
import net.atos.wcs.kcss.utils.KcssDateParserUtil;
import net.atos.wcs.kcss.utils.KcssExcelImportUtil;
import net.atos.wcs.kcss.utils.KcssExcelTemplateUtil;
import net.atos.wcs.kcss.utils.KcssCommonWebAction;
import net.atos.wcs.study.utils.FileButFixUtil;
import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.beanutils.PropertyUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang.StringUtils;
import workbench.apps.css.functions.attachment.service.AttachmentHandler;
import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.EntityManager;
import workbench.core.web.WBFileRenamePolicy;
import workbench.entities.generated.User;

import java.beans.PropertyDescriptor;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.nio.charset.Charset;
import java.util.*;

/**
 * 职责：诉讼案件处理类
 *
 * @author linjl
 */
public class KcssLitigationWebAction extends KcssCommonWebAction {
    private static final String MODEL_ID = "2025090511";
    private static final String MODEL_NAME = "库存诉讼管理";


    /**
     * 功能：跳转编辑
     *
     * @return
     */
    public Object actEdit() {
        this.validateAuth(MODEL_ID, MODEL_NAME);
        String dealerId = request("dealerId").stringValue();
        KcssLitigation entity = null;
        if (StringUtils.isNotBlank(dealerId)) {
            entity = (KcssLitigation) HibernateTemplateEx.getInstance().findOneByHql(SQL.begin().sql("from KcssLitigation where dealerId = ? ", dealerId).end());
        }
        boolean isNew = entity == null;
        if(entity == null) {
              entity = new KcssLitigation();
        }

        if(isNew) {
            KcssDealer kcssDealer = null;
            if (StringUtils.isNotBlank(dealerId)) {
                kcssDealer = (KcssDealer) HibernateTemplateEx.getInstance().get(KcssDealer.class, Long.valueOf(dealerId));
            }
            if(kcssDealer != null) {
                entity.setDealerId(kcssDealer.getDlrId());
                entity.setDistributorName(kcssDealer.getDistName());
                entity.setDealerNameInChinese(kcssDealer.getDlrName());
                entity.setDistributorDealerCode(kcssDealer.getDlrCode());
                entity.setPortfolioFlag("N");
                SqlBuilder  sqlBuilder  =  SQL.begin().sql("FROM KcssVin where dlrName = ?" , kcssDealer.getDlrName());
                List<KcssVin> vinLists = HibernateTemplateEx.getInstance().findByHQL(sqlBuilder.end());
                if(vinLists != null && vinLists.size() > 0) {
                    if(vinLists.stream().anyMatch(vin -> StringUtils.equals(vin.getJlFlag(),"Y"))) {
                        entity.setPortfolioFlag("Y");
                    }
                }
                HibernateTemplateEx.getInstance().save(entity);
            }
        }
        this.setTransientVar("entity", entity);
        return success();
    }

    /**
     * 功能：保存
     */
    public Object actUpdate() {
        this.validateAuth(MODEL_ID, MODEL_NAME);
        long dealerId = request("dealerId").longValue();
        Date currentDate = new Date();
        KcssLitigation entity = null;
        if (dealerId > 0) {
            entity = (KcssLitigation) HibernateTemplateEx.getInstance().findOneByHql(SQL.begin().sql("from KcssLitigation where dealerId = ? ", dealerId).end());
        }else {
            return error("参数异常");
        }
        String userId = this.getUserId();
        User user = (User) EntityManager.get(User.class, userId);
        boolean isCreate = false;
        if (entity == null) {
            isCreate = true;
            entity = new KcssLitigation();
            entity.setDealerId(dealerId);
            entity.setCreateUser(userId);
            if (user != null) {
                entity.setCreateUser(userId);
                entity.setCreateUserName(user.getUserNameCn());
            }
            /*entity.setCreatePosition(this.getPositionId());*/
        } else {
            entity.setUpdateTime(currentDate);
        }
        entity.setCaseAcceptanceDate(request("caseAcceptanceDate").dateValue());
        entity.setCheck1HearingTime1(request("check1HearingTime1").dateValue());
        entity.setCheck1HearingTime2(request("check1HearingTime2").dateValue());
        entity.setCheck1JudgmentTime(request("check1JudgmentTime").dateValue());
        entity.setCheck1DocSignDate(request("check1DocSignDate").dateValue());
        entity.setMaterialSubmitDate(request("materialSubmitDate").dateValue());
        entity.setCheck1DocEffectiveDate(request("check1DocEffectiveDate").dateValue());
        entity.setPropPreservationApplyDate(request("propPreservationApplyDate").dateValue());
        entity.setAppealSubmitDate(request("appealSubmitDate").dateValue());
        entity.setCheck2HearingDate1(request("check2HearingDate1").dateValue());
        entity.setCheck2HearingDate2(request("check2HearingDate2").dateValue());
        entity.setCheck2JudgmentTime(request("check2JudgmentTime").dateValue());
        entity.setAppealReceiveDate(request("appealReceiveDate").dateValue());
        entity.setCheck2DocSignDate(request("check2DocSignDate").dateValue());
        entity.setRetrialApplicationDate(request("retrialApplicationDate").dateValue());
        entity.setRetrialFirstHearingDate(request("retrialFirstHearingDate").dateValue());
        entity.setRetrialJudgmentTime(request("retrialJudgmentTime").dateValue());
        entity.setRetrialSecondHearingDate(request("retrialSecondHearingDate").dateValue());
        entity.setRetrialDocSignDate(request("retrialDocSignDate").dateValue());
        entity.setEnforcementApplyDate(request("enforcementApplyDate").dateValue());
        entity.setEnforcementRulingDate(request("enforcementRulingDate").dateValue());
        entity.setEnforcementRulingSignDate(request("enforcementRulingSignDate").dateValue());
        entity.setDistributorName(request("distributorName").stringValue());
        entity.setDistributorDealerCode(request("distributorDealerCode").stringValue());
        entity.setDealerNameInChinese(request("dealerNameInChinese").stringValue());
        entity.setPortfolioFlag(request("portfolioFlag").stringValue());
        entity.setArbitrateOrNot(request("arbitrateOrNot").stringValue());
        entity.setCheck1CaseNo(request("check1CaseNo").stringValue());
        entity.setSubjectAmount(request("subjectAmount").stringValue());
        entity.setPropPreservationCaseNo(request("propPreservationCaseNo").stringValue());
        entity.setAppellant(request("appellant").stringValue());
        entity.setCheck2CaseNo(request("check2CaseNo").stringValue());
        entity.setRetrialApplicant(request("retrialApplicant").stringValue());
        entity.setRetrialCaseNo(request("retrialCaseNo").stringValue());
        entity.setEnforcementCaseNo(request("enforcementCaseNo").stringValue());
        entity.setMemo(request("memo").stringValue());
        entity.setContractCount(request("contractCount").stringValue());
        entity.setIsDelete("0");//默认有效
        entity.setDeleteTime(null);
        if (isCreate) {
            HibernateTemplateEx.getInstance().save(entity);
        } else {
            HibernateTemplateEx.getInstance().update(entity);
        }
        HibernateTemplateEx.getInstance().flush();
        HibernateTemplateEx.getInstance().clear();
        return success("保存成功");
    }

    /**
     * 功能：诉讼标记
     */
    public Object actAddTag() {
        this.validateAuth(MODEL_ID, MODEL_NAME);
        try {
            String dealerIds = this.request("dealerIds").stringValue();
            String tagCode = this.request("tagCode").stringValue("Y");
            if (StringUtils.isNotBlank(dealerIds)) {
                String[] dealerIdArray = dealerIds.split(",");
                SqlBuilder sqlBuilder = SQL.begin().sql("from KcssLitigation where ");
                boolean hasCondistion = false;
                for (String dealerId : dealerIdArray) {
                    if (StringUtils.isNotBlank(dealerId)) {
                        if (hasCondistion) {
                            sqlBuilder.sql(" and ");
                        }
                        sqlBuilder.sql(" dealerId = ?", dealerId);
                        hasCondistion = true;
                    }
                }
                List<KcssLitigation> kcssLitigations = (List<KcssLitigation>) HibernateTemplateEx.getInstance().findByHQL(sqlBuilder.end());
                Map<String, KcssLitigation> kcssLitigationMap = new HashMap<String, KcssLitigation>();
                for (KcssLitigation kcssLitigation : kcssLitigations) {
                    kcssLitigationMap.put(kcssLitigation.getDealerId().toString(), kcssLitigation);
                }
                List<KcssLitigation> createOrUpdateKcssLitigations = new ArrayList<KcssLitigation>();
                String userId = this.getUserId();
                User user = (User) EntityManager.get(User.class, userId);
                Date currentDate = new Date();
                for (String dealerId : dealerIdArray) {
                    KcssLitigation entity = kcssLitigationMap.get(dealerId);
                    if (entity == null) {
                        entity = new KcssLitigation();
                        entity.setCreateUser(userId);
                        if (user != null) {
                            entity.setCreateUser(userId);
                            entity.setCreateUserName(user.getUserNameCn());
                        }
                        entity.setDealerId(Long.parseLong(dealerId));
                    }

                    if(StringUtils.equals(tagCode,"Y")) {
                        entity.setTagCode(tagCode);
                        entity.setTagTime(currentDate);
                    }else {
                        entity.setTagCode(tagCode);
                        entity.setTagTime(null);
                    }
                    entity.setUpdateTime(currentDate);
                    entity.setUpdateUser(getUserId());
                    if (user != null) {
                        entity.setUpdateUserName(user.getUserNameCn());
                    }
                    createOrUpdateKcssLitigations.add(entity);
                }
                HibernateTemplateEx.getInstance().saveOrUpdateAll(createOrUpdateKcssLitigations);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return error(e);
        }
        return success("操作成功");
    }

    /**
     * 功能：下载模版
     */
    public Object actDownloadTemplate() {
        this.validateAuth(MODEL_ID, MODEL_NAME);
        BufferedOutputStream output = null;
        BufferedInputStream input = null;
        try {
                String mimetype = null;
                mimetype = "application/octet-stream;charset=ISO8859-1";
                getResponse().setContentType(mimetype);
                String ua = getRequest().getHeader("User-Agent"); // 获取终端类型
                String downFileName = new String("库存诉讼进度表.xlsx".getBytes(Charset.forName("GBK")),
                        "ISO8859-1");
                String inlineType = "attachment"; // 是否内联附件
                getResponse().setHeader("Content-Disposition",
                        inlineType + ";filename=" + downFileName);
                output = new BufferedOutputStream(getResponse()
                        .getOutputStream());
                input = new BufferedInputStream(KcssExcelTemplateUtil.class.getClassLoader().getResourceAsStream("resource/docTemplate/kcss/jdb.xlsx"));
                IOUtils.copy(input, output);
                getResponse().flushBuffer();
        } catch (Exception eee) {
            eee.printStackTrace();
            logger.error("Download log file error", eee);
        } finally {
            IOUtils.closeQuietly(input);
            IOUtils.closeQuietly(output);
        }
        return success();
    }


    /**
     * 功能：导入
     */
    public Object actImportTemplate() {
        this.validateAuth(MODEL_ID, MODEL_NAME);
        int maxPostSize = 50 * 1024 * 1024;//80M
        MultipartRequest multi = null;
        File file = null;
        String fullname = "";
        String fileTitle = "";
        String fileExt = "";
        try {
            String path = AttachmentHandler.getInstance().getAttachmentPath("kcss/litigation/import");
            multi = new MultipartRequest(getRequest(), path,
                    maxPostSize, "GBK", new WBFileRenamePolicy(true));
            file = multi.getFile("file");
            if (file != null && file.exists() && file.isFile()) {
                FileButFixUtil.checkFileSecurity(file,new String[]{"xlsx","xls"});
                fullname = file.getName();
                fileTitle = FilenameUtils.removeExtension(fullname);
                fileExt = (FilenameUtils.getExtension(fullname)).toLowerCase();
                fullname = fileTitle + "." + fileExt;
                File newFile = new File(file.getParent() + "/" + UUID.randomUUID());
                file.renameTo(newFile);
                file = newFile;
            }
            List<List<String>> dataLists = KcssExcelImportUtil.readExcelFirstSheet(file.getAbsolutePath());
            if(dataLists.size() < 2) {
                throw new Exception("模版文件异常，行数不够，请先下载模版，再编辑导入");
            }

            String dealerId = requestMult(multi, "dealerId", "");
            Date currentDate = new Date();
            KcssLitigation entity = null;
            if (StringUtils.isNotBlank(dealerId)) {
                entity = (KcssLitigation) HibernateTemplateEx.getInstance().findOneByHql(SQL.begin().sql("from KcssLitigation where dealerId = ? ", dealerId).end());
            }else {
                return error("参数异常");
            }
            if(entity == null) {
                entity = new KcssLitigation();
                entity.setDealerId(Long.parseLong(dealerId));
            }
            int startI = 6 - 1;
            for(int i=0;i<dataLists.size();i++) {
                List<String> datas = dataLists.get(i);
                if(datas != null && datas.size() >= 1 && StringUtils.equals("基本信息",datas.get(0))) {
                    startI = i;
                    break;
                }
            }

            //主机厂名称
            setVOData(dataLists,entity,"distributorName",new int[]{1,0},new int[]{startI+1,1});
            //经销商代码
            setVOData(dataLists,entity,"distributorDealerCode",new int[]{1,1},new int[]{startI+1,3});
            //经销商名称
            setVOData(dataLists,entity,"dealerNameInChinese",new int[]{1,2},new int[]{startI+1,5});
            //联合贷标识
            setVOData(dataLists,entity,"portfolioFlag",new int[]{1,3},new int[]{startI+2,1});
            //合同数
            setVOData(dataLists,entity,"contractCount",new int[]{1,4},new int[]{startI+2,3});
            //合同是否约定仲裁
            setVOData(dataLists,entity,"arbitrateOrNot",new int[]{1,5},new int[]{startI+4,1});
            //诉讼/仲裁材料提交法院/仲裁委员会日期
            setVOData(dataLists,entity,"materialSubmitDate",new int[]{1,6},new int[]{startI+4,3});
            //诉讼/仲裁标的额
            setVOData(dataLists,entity,"subjectAmount",new int[]{1,7},new int[]{startI+4,5});
            //案件受理日期
            setVOData(dataLists,entity,"caseAcceptanceDate",new int[]{1,8},new int[]{startI+5,1});
            //一审案号
            setVOData(dataLists,entity,"check1CaseNo",new int[]{1,9},new int[]{startI+5,3});
            //一审第一次开庭时间
            setVOData(dataLists,entity,"check1HearingTime1",new int[]{1,10},new int[]{startI+6,1});
            //一审第二次开庭时间
            setVOData(dataLists,entity,"check1HearingTime2",new int[]{1,11},new int[]{startI+6,3});
            //一审判决/裁决时间
            setVOData(dataLists,entity,"check1JudgmentTime",new int[]{1,12},new int[]{startI+7,1});
            //签收一审裁判文书日期
            setVOData(dataLists,entity,"check1DocSignDate",new int[]{1,13},new int[]{startI+7,3});
            //一审裁判文书生效日期
            setVOData(dataLists,entity,"check1DocEffectiveDate",new int[]{1,14},new int[]{startI+7,5});
            //申请财产保全日期
            setVOData(dataLists,entity,"propPreservationApplyDate",new int[]{1,15},new int[]{startI+9,1});
            //财产保全案号
            setVOData(dataLists,entity,"propPreservationCaseNo",new int[]{1,16},new int[]{startI+9,3});
            //上诉人
            setVOData(dataLists,entity,"appellant",new int[]{1,17},new int[]{startI+11,1});
            //二审案号
            setVOData(dataLists,entity,"check2CaseNo",new int[]{1,18},new int[]{startI+12,1});
            //提交上诉状日期
            setVOData(dataLists,entity,"appealSubmitDate",new int[]{1,19},new int[]{startI+11,3});
            //收到上诉状日期
            setVOData(dataLists,entity,"appealReceiveDate",new int[]{1,20},new int[]{startI+11,5});
            //二审第一次开庭日期
            setVOData(dataLists,entity,"check2HearingDate1",new int[]{1,21},new int[]{startI+13,1});
            //二审第二次开庭日期
            setVOData(dataLists,entity,"check2HearingDate2",new int[]{1,22},new int[]{startI+13,3});
            //二审判决/裁决时间
            setVOData(dataLists,entity,"check2JudgmentTime",new int[]{1,23},new int[]{startI+14,1});
            //签收二审裁判文书日期
            setVOData(dataLists,entity,"check2DocSignDate",new int[]{1,24},new int[]{startI+14,3});
            //再审申请人
            setVOData(dataLists,entity,"retrialApplicant",new int[]{1,25},new int[]{startI+16,1});
            //再审案号
            setVOData(dataLists,entity,"retrialCaseNo",new int[]{1,26},new int[]{startI+16,5});
            //提交/收到再审申请书日期
            setVOData(dataLists,entity,"retrialApplicationDate",new int[]{1,27},new int[]{startI+16,3});
            //再审第一次开庭日期
            setVOData(dataLists,entity,"retrialFirstHearingDate",new int[]{1,28},new int[]{startI+17,1});
            //再审第二次开庭日期
            setVOData(dataLists,entity,"retrialSecondHearingDate",new int[]{1,29},new int[]{startI+17,3});
            //再审判决/裁决时间
            setVOData(dataLists,entity,"retrialJudgmentTime",new int[]{1,30},new int[]{startI+18,1});
            //签收再审裁判文书日期
            setVOData(dataLists,entity,"retrialDocSignDate",new int[]{1,31},new int[]{startI+18,3});
            //申请强制执行日期
            setVOData(dataLists,entity,"enforcementApplyDate",new int[]{1,32},new int[]{startI+20,1});
            //执行案号
            setVOData(dataLists,entity,"enforcementCaseNo",new int[]{1,33},new int[]{startI+20,3});
            //执行裁定书日期
            setVOData(dataLists,entity,"enforcementRulingDate",new int[]{1,34},new int[]{startI+21,1});
            //执行裁定书签收日期
            setVOData(dataLists,entity,"enforcementRulingSignDate",new int[]{1,35},new int[]{startI+21,3});
            //备注
            setVOData(dataLists,entity,"memo",new int[]{1,36},new int[]{startI+23,0});
            HibernateTemplateEx.getInstance().saveOrUpdate(entity);
            FileUtils.forceDelete(file);
        } catch (Exception e) {
            if (e.getMessage().contains("limit of") || e.getMessage().contains("" + maxPostSize)) {
                return error("文件禁止超过50m");
            }
            e.printStackTrace();
            return error(e);
        }
        FileUtils.deleteQuietly(file);
        return success("导入成功");
    }

    private void setVOData( List<List<String>> dataLists ,KcssLitigation entity, String propertyName, int[] ints1, int[] ints2) {
        try {
            String value = getExcelListData(dataLists,ints1);
            if(StringUtils.isBlank(value)) {
                value = getExcelListData(dataLists,ints2);
            }
            if(StringUtils.isBlank(value)) {
                return;
            }
            PropertyDescriptor pd = PropertyUtils.getPropertyDescriptor(entity,propertyName);
            if(pd != null) {
                if(pd.getPropertyType().getName().endsWith("String")) {
                    BeanUtils.setProperty(entity,propertyName,value);
                }else if(pd.getPropertyType().getName().endsWith("Date")) {
                    logger.info(value);
                    Date date = KcssDateParserUtil.parseDate(value);
                    if(date != null) {
                        BeanUtils.setProperty(entity,propertyName,date);
                    }
                }else if(pd.getPropertyType().getName().endsWith("Integer")) {
                     BeanUtils.setProperty(entity,propertyName, new Integer(value));
                }
            }
        }catch(Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 功能：获取数组中的值，没有，或者数组不够长返回空
     * @param dataLists
     * @param ints1
     * @return
     */
    private String getExcelListData(List<List<String>> dataLists, int[] ints1) {
        try {
            return dataLists.get(ints1[0]).get(ints1[1]);
        }catch (Exception e) {};
        return null;
    }


    /**
     * 功能：根据表头名称和行数据批量导入（通过经销商名称关联，支持多行）
     * Excel格式：第一行是表头，后续行是数据
     */
    public Object actBatchImport() {
        this.validateAuth(MODEL_ID, MODEL_NAME);
        int maxPostSize = 50 * 1024 * 1024;
        MultipartRequest multi = null;
        File file = null;
        try {
            String path = AttachmentHandler.getInstance().getAttachmentPath("kcss/litigation/import");
            multi = new MultipartRequest(getRequest(), path,
                    maxPostSize, "GBK", new WBFileRenamePolicy(true));
            file = multi.getFile("file");
            if (file != null && file.exists() && file.isFile()) {
                FileButFixUtil.checkFileSecurity(file,new String[]{"xlsx","xls"});
                File newFile = new File(file.getParent() + "/" + UUID.randomUUID());
                file.renameTo(newFile);
                file = newFile;
            }
            List<List<String>> dataLists = KcssExcelImportUtil.readExcelFirstSheet(file.getAbsolutePath());
            if(dataLists.size() < 2) {
                throw new Exception("模版文件异常，行数不够，请先下载模版，再编辑导入");
            }

            // 定义表头名称与实体字段的映射关系（按顺序定义以保持一致性）
            Map<String, String> headerFieldMap = new LinkedHashMap<String, String>();
            headerFieldMap.put("主机厂名称", "distributorName");
            headerFieldMap.put("经销商代码", "distributorDealerCode");
            headerFieldMap.put("经销商名称", "dealerNameInChinese");
            headerFieldMap.put("联合贷标识", "portfolioFlag");
            headerFieldMap.put("合同数", "contractCount");
            headerFieldMap.put("合同是否约定仲裁", "arbitrateOrNot");
            headerFieldMap.put("诉讼/仲裁材料提交法院/仲裁委员会日期", "materialSubmitDate");
            headerFieldMap.put("诉讼/仲裁标的额", "subjectAmount");
            headerFieldMap.put("案件受理日期", "caseAcceptanceDate");
            headerFieldMap.put("一审案号", "check1CaseNo");
            headerFieldMap.put("一审第一次开庭时间", "check1HearingTime1");
            headerFieldMap.put("一审第二次开庭时间", "check1HearingTime2");
            headerFieldMap.put("一审判决/裁决时间", "check1JudgmentTime");
            headerFieldMap.put("签收一审裁判文书日期", "check1DocSignDate");
            headerFieldMap.put("一审裁判文书生效日期", "check1DocEffectiveDate");
            headerFieldMap.put("申请财产保全日期", "propPreservationApplyDate");
            headerFieldMap.put("财产保全案号", "propPreservationCaseNo");
            headerFieldMap.put("上诉人", "appellant");
            headerFieldMap.put("二审案号", "check2CaseNo");
            headerFieldMap.put("提交上诉状日期", "appealSubmitDate");
            headerFieldMap.put("收到上诉状日期", "appealReceiveDate");
            headerFieldMap.put("二审第一次开庭日期", "check2HearingDate1");
            headerFieldMap.put("二审第二次开庭日期", "check2HearingDate2");
            headerFieldMap.put("二审判决/裁决时间", "check2JudgmentTime");
            headerFieldMap.put("签收二审裁判文书日期", "check2DocSignDate");
            headerFieldMap.put("再审申请人", "retrialApplicant");
            headerFieldMap.put("再审案号", "retrialCaseNo");
            headerFieldMap.put("提交/收到再审申请书日期", "retrialApplicationDate");
            headerFieldMap.put("再审第一次开庭日期", "retrialFirstHearingDate");
            headerFieldMap.put("再审第二次开庭日期", "retrialSecondHearingDate");
            headerFieldMap.put("再审判决/裁决时间", "retrialJudgmentTime");
            headerFieldMap.put("签收再审裁判文书日期", "retrialDocSignDate");
            headerFieldMap.put("申请强制执行日期", "enforcementApplyDate");
            headerFieldMap.put("执行案号", "enforcementCaseNo");
            headerFieldMap.put("执行裁定书日期", "enforcementRulingDate");
            headerFieldMap.put("执行裁定书签收日期", "enforcementRulingSignDate");
            headerFieldMap.put("备注", "memo");

            // 经销商名称列的表头名称（用于定位dealerId）
            String dealerNameHeader = "经销商名称";
            int dealerNameColIndex = -1;

            // 读取表头行，建立列索引映射
            List<String> headerRow = dataLists.get(0);
            Map<String, Integer> colIndexMap = new HashMap<String, Integer>();
            for (int i = 0; i < headerRow.size(); i++) {
                String header = headerRow.get(i);
                if (StringUtils.isNotBlank(header)) {
                    colIndexMap.put(header.trim(), i);
                }
                if (StringUtils.equals(header.trim(), dealerNameHeader)) {
                    dealerNameColIndex = i;
                }
            }

            if (dealerNameColIndex < 0) {
                throw new Exception("未找到【" + dealerNameHeader + "】列，请检查Excel表头是否正确");
            }

            String userId = this.getUserId();
            User user = (User) EntityManager.get(User.class, userId);
            Date currentDate = new Date();
            int successCount = 0;
            int failCount = 0;
            StringBuilder failMessages = new StringBuilder();

            // 从第二行开始遍历数据行（支持多行导入）
            for (int rowIndex = 1; rowIndex < dataLists.size(); rowIndex++) {
                List<String> dataRow = dataLists.get(rowIndex);
                if (dataRow == null || dataRow.isEmpty()) {
                    continue;
                }

                // 获取经销商名称
                String dealerNameInChinese = getValueFromRow(dataRow, dealerNameColIndex);
                if (StringUtils.isBlank(dealerNameInChinese)) {
                    continue; // 跳过空行
                }

                // 通过经销商名称查询dealerId
                Long dealerId = getDealerIdByName(dealerNameInChinese);
                if (dealerId == null) {
                    failCount++;
                    failMessages.append("第").append(rowIndex + 1).append("行：未找到经销商【").append(dealerNameInChinese).append("】").append("\n");
                    continue;
                }

                // 查询或创建诉讼实体
                KcssLitigation entity = (KcssLitigation) HibernateTemplateEx.getInstance()
                        .findOneByHql(SQL.begin().sql("from KcssLitigation where dealerId = ? ", dealerId).end());
                if (entity == null) {
                    entity = new KcssLitigation();
                    entity.setDealerId(dealerId);
                    entity.setCreateUser(userId);
                    if (user != null) {
                        entity.setCreateUserName(user.getUserNameCn());
                    }
                }

                // 根据表头映射设置实体属性
                for (Map.Entry<String, String> entry : headerFieldMap.entrySet()) {
                    String headerName = entry.getKey();
                    String fieldName = entry.getValue();
                    Integer colIndex = colIndexMap.get(headerName);
                    if (colIndex != null) {
                        String value = getValueFromRow(dataRow, colIndex);
                        if (StringUtils.isNotBlank(value)) {
                            setEntityFieldValue(entity, fieldName, value);
                        }
                    }
                }

                entity.setUpdateTime(currentDate);
                entity.setUpdateUser(userId);
                if (user != null) {
                    entity.setUpdateUserName(user.getUserNameCn());
                }

                HibernateTemplateEx.getInstance().saveOrUpdate(entity);
                successCount++;
            }

            FileUtils.forceDelete(file);

            // 返回导入结果
            String resultMsg = "导入完成：成功 " + successCount + " 条";
            if (failCount > 0) {
                resultMsg += "，失败 " + failCount + " 条\n" + failMessages.toString();
            }
            return success(resultMsg);

        } catch (Exception e) {
            if (e.getMessage() != null && (e.getMessage().contains("limit of") || e.getMessage().contains("" + maxPostSize))) {
                return error("文件禁止超过50m");
            }
            e.printStackTrace();
            FileUtils.deleteQuietly(file);
            return error(e);
        }
    }

    /**
     * 功能：从行数据中获取指定列的值
     * @param row 行数据
     * @param colIndex 列索引
     * @return 列值
     */
    private String getValueFromRow(List<String> row, int colIndex) {
        try {
            if (colIndex >= 0 && colIndex < row.size()) {
                String value = row.get(colIndex);
                return StringUtils.trimToEmpty(value);
            }
        } catch (Exception e) {}
        return "";
    }

    /**
     * 功能：根据字段名设置实体属性值
     * @param entity 实体对象
     * @param fieldName 字段名
     * @param value 值
     */
    private void setEntityFieldValue(KcssLitigation entity, String fieldName, String value) {
        try {
            PropertyDescriptor pd = PropertyUtils.getPropertyDescriptor(entity, fieldName);
            if (pd != null) {
                String typeName = pd.getPropertyType().getName();
                if (typeName.endsWith("String")) {
                    BeanUtils.setProperty(entity, fieldName, value);
                } else if (typeName.endsWith("Date")) {
                    Date date = KcssDateParserUtil.parseDate(value);
                    if (date != null) {
                        BeanUtils.setProperty(entity, fieldName, date);
                    }
                } else if (typeName.endsWith("Integer")) {
                    BeanUtils.setProperty(entity, fieldName, Integer.parseInt(value));
                } else if (typeName.endsWith("Long")) {
                    BeanUtils.setProperty(entity, fieldName, Long.parseLong(value));
                } else if (typeName.endsWith("Double")) {
                    BeanUtils.setProperty(entity, fieldName, Double.parseDouble(value));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 功能：通过经销商名称查询dealerId
     * @param dealerName 经销商名称
     * @return dealerId
     */
    private Long getDealerIdByName(String dealerName) {
        try {

            SqlBuilder sqlBuilder =  SQL.begin().sql("FROM KcssDealer where dlrName = ?" , dealerName);
            List<KcssDealer> result = HibernateTemplateEx.getInstance().findByHQL(sqlBuilder.end());
            if(result != null && result.size() > 0) {
                return result.get(0).getDlrId();
            }
        } catch(Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
