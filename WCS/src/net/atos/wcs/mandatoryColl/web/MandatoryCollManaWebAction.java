package net.atos.wcs.mandatoryColl.web;

import java.util.Arrays;
import java.util.List;

import net.atos.wcs.mandatoryColl.helper.MandatoryCollManaHandler;

import workbench.core.db.SQL;
import workbench.core.model.ds.EnumLoader;
import workbench.core.web.DaoWebAction;

public class MandatoryCollManaWebAction extends DaoWebAction {
	private MandatoryCollManaHandler mandatoryCollHander;

	/**
	 * 合同强制入催标识
	 */
	public Object actSetMandatoryTag() {
		String selectAll = request("selectAll").stringValue();
		String mcStageTag = request("mcStage").stringValue();
		String contractNos = this.request("sendData").stringValue();

		if ("_cancel".equals(selectAll)) {
			selectAll = null;
		}

		String currUserId = this.getUserId();
		List<String> contractList = null;
		if (selectAll == null || "_page".equals(selectAll)) {// Select part not
																// all
			contractNos = this.request("sendData").stringValue();
			if (contractNos != null) {
				contractList = Arrays.asList(contractNos.split(";"));
			}
		} else {
			//
		}

		mandatoryCollHander.batchContractMandatoryColl(contractList,
				currUserId, mcStageTag);
		return redirect("mandatoryContractList.jsp?objectName=MandatoryCollMana&objectEvent=Query");
		//return this.actQuery();
	}

	public MandatoryCollManaHandler getMandatoryCollHander() {
		return mandatoryCollHander;
	}

	public void setMandatoryCollHander(MandatoryCollManaHandler mandatoryCollHander) {
		this.mandatoryCollHander = mandatoryCollHander;
	}

	/**
	 * 已入催的合同查询
	 */
	public Object actQuery() {
		String contractNo =request("contractNo").stringValue();
		String stageTag=request("stageTag").stringValue();
		String isOut=request("isOut").stringValue();
		String inCase=request("inCase").stringValue();
		//查询条件
		String queryStr = "";
		if(contractNo != null && !contractNo.equals("")){
			queryStr += " AND BMC.CONTRACT_NO = '"+contractNo.trim() +"'";
		}
		if(stageTag != null && !stageTag.equals("")){
			queryStr += " AND BMC.STAGE_TAG = '"+stageTag.trim() +"'";
		}
		if(isOut != null && !isOut.equals("")){
			if(isOut.equals("Y")){
				queryStr += " AND BMC.OUT_TAG = '"+isOut.trim() +"'";
			}
			if(isOut.equals("N")){
				queryStr += " AND BMC.OUT_TAG  is null ";
			}
		}
		if(inCase != null && !inCase.equals("")){
			if(inCase.equals("Y")){
				queryStr += " AND BMC.IN_CASE = '"+inCase.trim() +"'";
			}
			if(inCase.equals("N")){
				queryStr += " AND BMC.IN_CASE  is null ";
			}
		}
		SQL sqlStr = SQL.begin().sql(" SELECT DISTINCT ct.EXTERNAL_CONTRACT_NBR,ct.CONTRACT_ID,bm.BUSINESS_PARTNER_NME,rsc.REQUEST_STATUS_DSC,")
				.sql("  fp.FINANCIAL_PRODUCT_NME,BMC.STAGE_TAG,BMC.OUT_TAG,BMC.IN_CASE,BMC.IN_TIME,BMC.UPDATE_TIME,BMC.UPDATE_USER  ")
				.sql(" FROM FINANCIAL_PRODUCT fp,REQUEST_STATUS_CODE rsc,BP_MAIN bm,")
				.sql(" CONTRACT_BP cb,CONTRACT ct,BD_MANDATORY_CONTRACT bmc   WHERE  cb.CONTRACT_ID = ct.CONTRACT_ID ")
				.sql(" AND bm.BUSINESS_PARTNER_ID = cb.BUSINESS_PARTNER_ID  AND cb.ROLE_CDE = '00003'")
				.sql(" AND fp.FINANCIAL_PRODUCT_ID = ct.FINANCIAL_PRODUCT_ID  AND rsc.REQUEST_STATUS_CDE = ct.REQUEST_STATUS_CDE ")
				.sql(queryStr+ "  AND BMC.CONTRACT_NO = CT.EXTERNAL_CONTRACT_NBR ORDER BY  bmc.UPDATE_TIME DESC").end();
				
			
		this.makePagerNew_SQL(sqlStr);
		this.setTransientVar("contractNo", contractNo);
		this.setTransientVar("stageTag", stageTag);
		this.setTransientVar("isOut", isOut);
		this.setTransientVar("inCase", inCase);
		List mandatoryStage = EnumLoader.getInstance().loadByName("List", "mandatoryStage").getData();
		
		//setTransientVar("mandatoryCtList", mandatoryCtList);
		setTransientVar("mandatoryStage", mandatoryStage);
		return success();
	}
	
	/**
	 * 取消强制入催
	 * @return
	 */
	public Object actCancelColl(){
		String selectAll = request("selectAll").stringValue();
		String contractNos = this.request("sendData").stringValue();

		if ("_cancel".equals(selectAll)) {
			selectAll = null;
		}

		String currUserId = this.getUserId();
		List<String> contractList = null;
		if (selectAll == null || "_page".equals(selectAll)) {// Select part not
																// all
			contractNos = this.request("sendData").stringValue();
			if (contractNos != null) {
				contractList = Arrays.asList(contractNos.split(";"));
			}
		} else {
			//
		}

		mandatoryCollHander.cancelColl(contractList,currUserId);
		//return redirect("base/mandatoryColl/mandatoryContractList.jsp?objectName=MandatoryCollMana&objectEvent=Query");
		return actQuery();
	}
	
	/**
	 * 获取合同操作历史
	 * @return
	 */
	public Object actQueryContractOp(){
		
		String contractNo = this.request("contractNo").stringValue();
		List contractOpList = mandatoryCollHander.getMCContractOp(contractNo);
		
		List mandatoryStage = EnumLoader.getInstance().loadByName("List", "mandatoryStage").getData();
		
		setTransientVar("mandatoryStage", mandatoryStage);
		
		setTransientVar("mandatoryOPList", contractOpList);
		return success();
	}
	
	/**
	 * 跳转到编辑
	 * @return
	 */
	public Object actToEdit(){
		String contractNo = this.request("contractNo").stringValue();
		String stageTag = this.request("stageTag").stringValue();
		setTransientVar("contractNo", contractNo);
		setTransientVar("stageTag", stageTag);
		List meta1 = EnumLoader.getInstance().loadByName("mandatoryStage").getData();
		setTransientVar("mandatoryStage", meta1);
		return success();
	}
	
	/**
	 * 更新入催标识
	 * @return
	 */
	public Object actEditStageTag(){
		String contractNo = this.request("contractNo").stringValue();
		String stageTag = this.request("stageTag").stringValue();
		String currUserId = this.getUserId();
		//mandatoryCollHander.updateStageTag(contractNo, stageTag, currUserId);
		this.setTransientVar("type", "saved");
		return success();
	}
	
	/**
	 * 
	 * @return
	 */
	public Object actUpdateStageTag(){
		String selectAll = request("selectAll").stringValue();
		String contractNos = this.request("sendData").stringValue();

		if ("_cancel".equals(selectAll)) {
			selectAll = null;
		}

		List<String> contractList = null;
		if (selectAll == null || "_page".equals(selectAll)) {// Select part not
																// all
			contractNos = this.request("sendData").stringValue();
			if (contractNos != null) {
				contractList = Arrays.asList(contractNos.split(";"));
			}
		} else {
			//
		}
		
		
		String stageTag = this.request("updateStageTag").stringValue();
		String currUserId = this.getUserId();
		mandatoryCollHander.updateStageTag(contractList, stageTag, currUserId);
		List mandatoryStage = EnumLoader.getInstance().loadByName("List", "mandatoryStage").getData();
		
		return actQuery();
	}
}
