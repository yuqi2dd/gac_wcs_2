package net.atos.wcs.writeoff.service;

import net.atos.wcs.entity.writeoff.Writeoffs;
import net.atos.wcs.entity.writeoffAmt.WriteoffAmt;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;

public class WriteoffDetailHandelr {
	
	/**还款入账，冲减打包利息明细
	 * @author yuqi
	 * @param Writeoffs  核销表
	 * @param remainNew 冲减金额
	 * 
	 * */
	public static void saveinterestDetail(Double remainNew,Writeoffs wo){
		
		//细分冲账利息
		//获取核销后金额记录
		//WriteoffAmt writeOffAmt = (WriteoffAmt) HibernateTemplateEx.getInstance().get(WriteoffAmt.class, wo.getCaseId());
		WriteoffAmt writeOffAmt = BatchWrireoffHandler.getInstance().getWriteoffAmtByContractNo(wo.getCaseId(), wo.getContractno());
		//打包利息减免分成减免到期利息、应收利息、逾期罚息
		Double moneyNew = 0D;			//冲减金额
		//先减免逾期利息
		if(remainNew>=writeOffAmt.getOdInterestAmt().doubleValue()){
			moneyNew=writeOffAmt.getOdInterestAmt().doubleValue();
			writeOffAmt.setOdInterestAmt(new java.math.BigDecimal(0));
		}
		else{
			moneyNew = remainNew;
			writeOffAmt.setOdInterestAmt(writeOffAmt.getOdInterestAmt().subtract(new java.math.BigDecimal(moneyNew.toString())));
		}
		remainNew = remainNew - moneyNew;
		//再减免应收利息
		if(remainNew>=writeOffAmt.getUndueInterestAmt().doubleValue()){
			moneyNew=writeOffAmt.getUndueInterestAmt().doubleValue();
			writeOffAmt.setUndueInterestAmt(new java.math.BigDecimal(0));
		}
		else{
			moneyNew = remainNew;
			writeOffAmt.setUndueInterestAmt(writeOffAmt.getUndueInterestAmt().subtract(new java.math.BigDecimal(moneyNew.toString())));
		}
		remainNew = remainNew - moneyNew;
		//最后减免逾期罚息
		if(remainNew>=writeOffAmt.getOdPenaltyAmt().doubleValue()){
			moneyNew=writeOffAmt.getOdPenaltyAmt().doubleValue();
			writeOffAmt.setOdPenaltyAmt(new java.math.BigDecimal(0));
		}
		else{
			moneyNew = remainNew;
			writeOffAmt.setOdPenaltyAmt(writeOffAmt.getOdPenaltyAmt().subtract(new java.math.BigDecimal(moneyNew.toString())));
		}
		HibernateTemplateEx.getInstance().saveOrUpdate(writeOffAmt);
		
	}
	
	
	/**还款入账，冲减打包费用明细
	 * @author yuqi
	 * @param Writeoffs  核销表
	 * @param remainNew 冲减金额
	 * 
	 * */
	public static void saveFeeDetail(Double remainNew,Writeoffs wo){
		//细分冲账费用
		//获取核销后金额记录
		//WriteoffAmt writeOffAmt = (WriteoffAmt) HibernateTemplateEx.getInstance().get(WriteoffAmt.class, wo.getCaseId());
		WriteoffAmt writeOffAmt = BatchWrireoffHandler.getInstance().getWriteoffAmtByContractNo(wo.getCaseId(), wo.getContractno());
		Double moneyNew = 0D;			//冲减金额
		if(remainNew>=writeOffAmt.getEtCharge().doubleValue()){
			moneyNew=writeOffAmt.getEtCharge().doubleValue();
			writeOffAmt.setEtCharge(new java.math.BigDecimal(0));
		}
		else{
			moneyNew = remainNew;
			writeOffAmt.setEtCharge(writeOffAmt.getEtCharge().subtract(new java.math.BigDecimal(moneyNew.toString())));
		}
		remainNew = remainNew - moneyNew;
		//再减免催收工本费用
		if(remainNew>=writeOffAmt.getOdCollFeeAmt().doubleValue()){
			moneyNew=writeOffAmt.getOdCollFeeAmt().doubleValue();
			writeOffAmt.setOdCollFeeAmt(new java.math.BigDecimal(0));
		}
		else{
			moneyNew = remainNew;
			writeOffAmt.setOdCollFeeAmt(writeOffAmt.getOdCollFeeAmt().subtract(new java.math.BigDecimal(moneyNew.toString())));
		}
		remainNew = remainNew - moneyNew;
		//最后减免收车费
		if(remainNew>=writeOffAmt.getParkingFee().doubleValue()){
			moneyNew=writeOffAmt.getParkingFee().doubleValue();
			writeOffAmt.setParkingFee(new java.math.BigDecimal(0));
		}
		else{
			moneyNew = remainNew;
			writeOffAmt.setParkingFee(writeOffAmt.getParkingFee().subtract(new java.math.BigDecimal(moneyNew.toString())));
		}
		remainNew = remainNew - moneyNew;
		//最后减免诉讼费
		if(remainNew>=writeOffAmt.getLitiFee().doubleValue()){
			moneyNew=writeOffAmt.getLitiFee().doubleValue();
			writeOffAmt.setLitiFee(new java.math.BigDecimal(0));
		}
		else{
			moneyNew = remainNew;
			writeOffAmt.setLitiFee(writeOffAmt.getLitiFee().subtract(new java.math.BigDecimal(moneyNew.toString())));
		}
		//最后减免诉讼费其他费用
		if(remainNew>=writeOffAmt.getOtherFee().doubleValue()){
			moneyNew=writeOffAmt.getOtherFee().doubleValue();
			writeOffAmt.setOtherFee(new java.math.BigDecimal(0));
		}
		else{
			moneyNew = remainNew;
			writeOffAmt.setOtherFee(writeOffAmt.getOtherFee().subtract(new java.math.BigDecimal(moneyNew.toString())));
		}
		HibernateTemplateEx.getInstance().saveOrUpdate(writeOffAmt);
	}
	
	
	/**撤销打包利息明细
	 * @author yuqi
	 * @param remainNew 
	 * @param 
	 * @param
	 * */
	
	/*public static void backInterestDetail(Double remainNew,String ,Writeoffs wo){
		
	}
	*/
}
