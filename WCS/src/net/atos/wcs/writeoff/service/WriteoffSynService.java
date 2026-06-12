package net.atos.wcs.writeoff.service;

import net.atos.wcs.entity.repayentrywriteoff.RepayEntryWriteOff;
import net.atos.wcs.task.TaskConstant;
import net.atos.wcs.waiveOff.service.FeeWaiveOffSynService;
import org.apache.log4j.Logger;
import org.json.JSONObject;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.utils.DateUtils;
import workbench.utils.HttpUtils;

import java.io.File;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.*;

public class WriteoffSynService {

    Logger logger = Logger.getLogger(WriteoffSynService.class);
    public void synToRJL(RepayEntryWriteOff rwo){
        SQL sqlwriteoffAmt = SQL.begin().sql("select c.JL_FLAG ,b.cmswriteoffdate from bd_writeoffs b,CM_CASE_SUM c where b.CASE_ID = c.CASE_ID AND b.CASE_ID =?",rwo.getCaseId()).end();
        Map writeoffMap= JdbcTemplateEx.getInstance().findFirst(sqlwriteoffAmt);
        String jlFlag = (String)writeoffMap.get("JL_FLAG");
        String filePath = TaskConstant.props.getProperty("WRITEOFF_SYN_PATH");
        String curMonth= DateUtils.getBusinessDate("yyyy-MM", "0001");
        String curTime= DateUtils.getBusinessDate("yyyyMMdd_HHmmss", "0001");
        File requestFile=new File(filePath+"\\"+curMonth+"\\"+rwo.getContractNo()+"_"+curTime+"_token_request.txt");
        File responseFile=new File(filePath+"\\"+curMonth+"\\"+rwo.getContractNo()+"_"+curTime+"_token_response.txt");

        if("Y".equals(jlFlag)){//联合贷合同才需要进行同步
            try {
                JSONObject tokenRequestJson = new JSONObject();
                tokenRequestJson.put("uid", TaskConstant.props.getProperty("WRITEOFF_TOKEN_NAME"));
                tokenRequestJson.put("pwd",TaskConstant.props.getProperty("WRITEOFF_TOKEN_KEY"));

                List tokenRequestParams= new ArrayList();
                tokenRequestParams.add(tokenRequestJson.toString());

                //打印token请求参数
                FeeWaiveOffSynService.saveFile(requestFile, tokenRequestJson.toString());
                System.out.println("writeoff-token-request---"+tokenRequestJson.toString());
                logger.info("writeoff-token-request---"+tokenRequestJson.toString());

                String tokenResults = HttpUtils.getInstance().postJSONString(TaskConstant.props.getProperty("WRITEOFF_TOKEN_URL"), tokenRequestParams);
                //打印token返回结果
                FeeWaiveOffSynService.saveFile(responseFile, tokenResults);
                System.out.println("writeoff-token-response---"+tokenResults);
                logger.info("writeoff-token-response---"+tokenResults);
                JSONObject tokenResponseJson = new JSONObject(tokenResults);
                if("1".equals(tokenResponseJson.getString("success"))){
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    DecimalFormat df = new DecimalFormat("0.00");
                    Date cmswriteoffDate=(Date) writeoffMap.get("cmswriteoffdate");

                    JSONObject responseDataJson = tokenResponseJson.getJSONObject("data");
                    JSONObject synRequestJson = new JSONObject();
                    synRequestJson.put("contNum",rwo.getContractNo());
                    synRequestJson.put("actualPostingDateTime",sdf.format(rwo.getCheckTime()));
                    synRequestJson.put("actualPostingAmt",df.format(rwo.getRepaymentAmt()));
                    synRequestJson.put("writeOffDate",sdf.format(cmswriteoffDate));
                    List synRequestParams= new ArrayList();
                    synRequestParams.add(synRequestJson.toString());
                    synRequestParams.add(responseDataJson.getString("token"));
                    //打印syn请求参数
                    requestFile=new File(filePath+"\\"+curMonth+"\\"+rwo.getContractNo()+"_"+curTime+"_syn_request.txt");
                    FeeWaiveOffSynService.saveFile(requestFile, synRequestJson.toString());
                    System.out.println("writeoff-syn-request---"+synRequestJson.toString());
                    logger.info("writeoff-syn-request---"+synRequestJson.toString());

                    String synResults = HttpUtils.getInstance().postJSONString(TaskConstant.props.getProperty("WRITEOFF_SYN_URL"), synRequestParams);
                    //打印syn返回结果
                    responseFile=new File(filePath+"\\"+curMonth+"\\"+rwo.getContractNo()+"_"+curTime+"_syn_response.txt");
                    FeeWaiveOffSynService.saveFile(responseFile, synResults);
                    System.out.println("writeoff-token-response---"+synResults);
                    logger.info("writeoff-token-response---"+synResults);
                    JSONObject synResponseJson = new JSONObject(synResults);
                    if("1".equals(synResponseJson.getString("success"))){
                        rwo.setIsSyn("Y");
                    }else{
                        rwo.setIsSyn("N");
                    }
                    rwo.setSynMsg(synResponseJson.getString("message"));

                }else{
                    rwo.setIsSyn("N");
                    rwo.setSynMsg(tokenResponseJson.getString("message"));
                }

            } catch (Exception e) {
                e.printStackTrace();
                rwo.setIsSyn("N");
                rwo.setSynMsg("同步RJL失败: " + e.toString());
            }

            HibernateTemplateEx.getInstance().update(rwo);
        }

    }

}
