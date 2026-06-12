package net.atos.wcs.waiveOff.service;

import net.atos.wcs.webservice.callFeeWaiveWebService.FeeWaive;
import org.apache.log4j.Logger;
import org.json.JSONObject;
import workbench.utils.DateUtils;
import workbench.utils.HttpUtils;
import workbench.utils.PropertiesFileUtil;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class FeeWaiveOffSynService {

    static Logger logger = Logger.getLogger(FeeWaiveOffSynService.class);
    public FeeWaive callInterface(FeeWaive feeWaive) throws Exception{
        JSONObject infoJson = new JSONObject();
        infoJson.put("requestNo",feeWaive.getRequestNo());
        infoJson.put("contractNo",feeWaive.getContractNo());
        infoJson.put("feeType",feeWaive.getFeeType());
        infoJson.put("waiveType",feeWaive.getWaiveType());
        infoJson.put("chargeCode",feeWaive.getChargeCode());
        infoJson.put("chargeSeq",feeWaive.getChargeSeq());
        infoJson.put("waiveRental",feeWaive.getWaiveRental());
        infoJson.put("ODIFromdte",feeWaive.getODIFromdte());
        infoJson.put("ODITodte",feeWaive.getODITodte());
        infoJson.put("waiveAmount",feeWaive.getWaiveAmount());
        infoJson.put("waivePercent",feeWaive.getWaivePercent());
        infoJson.put("requestUserID",feeWaive.getRequestUserID());
        infoJson.put("requestUser",feeWaive.getRequestUser());
        infoJson.put("requestDate",feeWaive.getRequestDate());
        infoJson.put("requestTime",feeWaive.getRequestTime());
        infoJson.put("comment",feeWaive.getComment());

        JSONObject wcsJson = new JSONObject();
        wcsJson.put("UpdateWaiverInfo",infoJson);

        JSONObject dataJson = new JSONObject();
        dataJson.put("CompanyCode","08611");
        dataJson.put("BranchCode","1");
        dataJson.put("FeeWaiveOffthroughWCS",wcsJson);

        JSONObject requestJson = new JSONObject();
        requestJson.put("SubTenantId","1");
        requestJson.put("Data",dataJson);

        String requestStr = requestJson.toString();
        List requestParams= new ArrayList();
        requestParams.add(requestStr);

        //打印请求参数
        System.out.println("1-request---"+requestStr);
        logger.info("2-request---"+requestStr);


        //生成报文文件
        Properties intefaceProperties = new Properties();
        intefaceProperties = PropertiesFileUtil.loadProperties("Interface.properties", 5);
        String filePath = intefaceProperties.getProperty("WAIVE_LOG_PATH");
        String sendUrl = intefaceProperties.getProperty("WAIVE_SYN_URL");
        String seqNO=feeWaive.getChargeSeq();
        if(feeWaive.getWaiveRental()!=null&&!("".equals(feeWaive.getWaiveRental()))){
            seqNO=feeWaive.getWaiveRental();
        }
        String curMonth= DateUtils.getBusinessDate("yyyy-MM", "0001");
        String  requestFileName=filePath+"\\"+curMonth+"\\"+feeWaive.getContractNo()+"_"+feeWaive.getFeeType()+"_"+seqNO+"_request.txt";
        String  responseFileName=filePath+"\\"+curMonth+"\\"+feeWaive.getContractNo()+"_"+feeWaive.getFeeType()+"_"+seqNO+"_response.txt";
        File requestFile=new File(requestFileName);
        File responseFile=new File(responseFileName);
        this.saveFile(requestFile, requestStr);
        String results = "";

        try {
            results = HttpUtils.getInstance().postJSONString(sendUrl, requestParams);
            //打印返回结果
            System.out.println("response---"+results);
            logger.info("response---"+results);
            this.saveFile(responseFile, results);

            JSONObject responseJson = new JSONObject(results);
            feeWaive.setResult(responseJson.getString("Status"));
            feeWaive.setMessage(responseJson.getString("Message"));
            if("1".equals(responseJson.getString("Status"))){
                JSONObject responseDataJson = responseJson.getJSONObject("Data");
                feeWaive.setContractNo(responseDataJson.getString("contractNumber"));
                feeWaive.setRequestNo(responseDataJson.getString("requestNo"));
            }

        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }

        return feeWaive;
    }

    public static void saveFile(File file,String content)throws Exception{
        FileWriter fw = null;
        BufferedWriter bw = null;
        if(!file.getParentFile().exists()){
            file.getParentFile().mkdirs();
        }
        if(!file.exists()){		//文件不存在
            file.createNewFile();
            fw = new FileWriter(file.getAbsoluteFile());
            bw = new BufferedWriter(fw);
            bw.write(content);
            bw.close();

        }
        else{
            fw = new FileWriter(file.getAbsoluteFile(),true);
            bw = new BufferedWriter(fw);
            bw.write("\r\n"+"\r\n"+content);
            bw.close();
            fw.close();
        }
			/*bw.close();
		    fw.close();*/
    }
}
