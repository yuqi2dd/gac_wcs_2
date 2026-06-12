package net.atos.wcs.mandatoryColl.web;

import java.util.Arrays;
import java.util.List;

import net.atos.wcs.mandatoryColl.helper.MandatoryCollManaHandler;

import workbench.core.db.SQL;
import workbench.core.model.ds.EnumLoader;
import workbench.core.web.DaoWebAction;

public class SMEMandatoryCollManaWebAction extends DaoWebAction {
	private MandatoryCollManaHandler mandatoryCollHander;

	/**
	 * 合同强制入催标识
	 */
	public Object actSetMandatoryTag() {
		String selectAll = request("selectAll").stringValue();
		String mcStageTag = request("mcStage").stringValue();
		String unionCertificates = this.request("sendData").stringValue();

		if ("_cancel".equals(selectAll)) {
			selectAll = null;
		}

		String currUserId = this.getUserId();
		List<String> unionCertificateList = null;
		if (selectAll == null || "_page".equals(selectAll)) {// Select part not
																// all
			unionCertificates = this.request("sendData").stringValue();
			if (unionCertificates != null) {
				unionCertificateList = Arrays.asList(unionCertificates.split(";"));
			}
		} else {
			//
		}

		mandatoryCollHander.SMEbatchContractMandatoryColl(unionCertificateList,
				currUserId, mcStageTag);
		return redirect("SMEmandatoryContractList.jsp?objectName=SMEMandatoryCollMana&objectEvent=Query");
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
		String unionCertificate =request("unionCertificate").stringValue();
		String stageTag=request("stageTag").stringValue();
		String isOut=request("isOut").stringValue();
		String inCase=request("inCase").stringValue();
		//查询条件
		String queryStr = "";
		if(unionCertificate != null && !unionCertificate.equals("")){
			queryStr += " AND BMC.UNION_CERTIFICATE = '"+unionCertificate.trim() +"'";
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
		SQL sqlStr = SQL.begin().sql(" SELECT DISTINCT bmc.UNION_CERTIFICATE, vw.company_name_chinese,")
				.sql("  BMC.STAGE_TAG,BMC.OUT_TAG,BMC.IN_CASE,BMC.IN_TIME,BMC.UPDATE_TIME,BMC.UPDATE_USER  ")
				.sql(" FROM  BD_MANDATORY_CONTRACT bmc left join gac_contract_compay c on c.union_certificate = bmc.union_certificate")
				.sql("  left join app_b_company_vw vw on vw.application_number = c.application_number ")
				.sql("  WHERE bmc.union_certificate is not null ")
				.sql(queryStr+ "   ORDER BY  bmc.UPDATE_TIME DESC").end();
				
			
		this.makePagerNew_SQL(sqlStr);
		this.setTransientVar("unionCertificate", unionCertificate);
		this.setTransientVar("stageTag", stageTag);
		this.setTransientVar("isOut", isOut);
		this.setTransientVar("inCase", inCase);
		List mandatoryStage = EnumLoader.getInstance().loadByName("List", "mandatoryStage").getData();
		
		setTransientVar("mandatoryStage", mandatoryStage);
		return success();
	}
	
	/**
	 * 取消强制入催
	 * @return
	 */
	public Object actCancelColl(){
		String selectAll = request("selectAll").stringValue();
		String unionCertificates = this.request("sendData").stringValue();

		if ("_cancel".equals(selectAll)) {
			selectAll = null;
		}

		String currUserId = this.getUserId();
		List<String> unionCertificateList = null;
		if (selectAll == null || "_page".equals(selectAll)) {// Select part not
																// all
			unionCertificates = this.request("sendData").stringValue();
			if (unionCertificates != null) {
				unionCertificateList = Arrays.asList(unionCertificates.split(";"));
			}
		} else {
			//
		}

		mandatoryCollHander.SMEcancelColl(unionCertificateList,currUserId);
		//return redirect("base/mandatoryColl/mandatoryContractList.jsp?objectName=MandatoryCollMana&objectEvent=Query");
		return actQuery();
	}
	
	/**
	 * 获取合同操作历史
	 * @return
	 */
	public Object actQueryContractOp(){
		
		String unionCertificate = this.request("unionCertificate").stringValue();
		List contractOpList = mandatoryCollHander.getSMEMCContractOp(unionCertificate);
		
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
		String unionCertificates = this.request("sendData").stringValue();

		if ("_cancel".equals(selectAll)) {
			selectAll = null;
		}

		List<String> unionCertificateList = null;
		if (selectAll == null || "_page".equals(selectAll)) {// Select part not
																// all
			unionCertificates = this.request("sendData").stringValue();
			if (unionCertificates != null) {
				unionCertificateList = Arrays.asList(unionCertificates.split(";"));
			}
		} else {
			//
		}
		
		
		String stageTag = this.request("updateStageTag").stringValue();
		String currUserId = this.getUserId();
		mandatoryCollHander.SMEupdateStageTag(unionCertificateList, stageTag, currUserId);
		List mandatoryStage = EnumLoader.getInstance().loadByName("List", "mandatoryStage").getData();
		
		return actQuery();
	}
}
