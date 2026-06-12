package net.atos.wcs.app.reposs.web;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.hibernate.HibernateException;
import org.hibernate.Session;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.utils.DateUtils;
import net.atos.wcs.app.common.web.AppWebAction;
import net.atos.wcs.contract.web.service.ContractSumHander;
import net.atos.wcs.entity.carInfo.CarInfoMain;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.cases.ContractSum;
import net.atos.wcs.entity.repossessionentry.RepossEntry;
import net.atos.wcs.entity.writeoff.Writeoffs;
import net.atos.wcs.repossession.service.RepossHelper;

public class RepossWebAction  extends AppWebAction{
	
	public Object actPreAdd(){
		Map<String, Object> result = new HashMap<String, Object>();
		try{
			String caseId = request("caseId").stringValue();
	
			CaseSumNew caseSum = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
			
			String contractId=caseSum.getContractId().toString();
			//car brand 车品牌
			SQL sqlBrand = SQL.begin().sql("select t3.asset_brand_dsc,t2.engine_nbr from contract_asset t1 ")
					.sql("left join vehicle_information t2 on t1.asset_id=t2.asset_id ")
					.sql("left join ASSET_BRAND_CODE t3 on t2.asset_brand_cde=t3.asset_brand_cde  ")
					.sql("where t1.CONTRACT_ID=?",contractId).end();
			List brand = JdbcTemplateEx.getInstance().find(sqlBrand);
			String carbrand="";
			if (brand==null || brand.size()==0){
				carbrand="";
		    }else{
		    	Map map =(Map) brand.get(0);
		    	
		    	carbrand=map.get("asset_brand_dsc")+"";
		    		
		    }
			RepossEntry reEntry =RepossHelper.getInstance().getRepossByContractNo(caseId, null);
					//(RepossEntry)HibernateTemplateEx.getInstance().get(RepossEntry.class, caseId);
			String Status="";
			if (reEntry!=null){
				Status="Y";
			}
			result.put("status", Status);
			result.put("carbrand", carbrand);
			result.put("caseId", caseId);
			result.put("vehicleRegNbr", caseSum.getVehicleRegNbr());
			result.put("assetModelDsc", caseSum.getAssetModelDsc());
			result.put("vinNbr", caseSum.getVinNbr());
			result.put("repossDate", caseSum.getRepossDate());
			result.put("contractNo", caseSum.getContractNo());
			result.put("state", "001");
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "查询异常："+e.getMessage());
			logger.error("查询异常：+"+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
		return success();
	}
	public Object actAdd(){
		Map<String, Object> result = new HashMap<String, Object>();
		try{
			final String caseId = request("caseId").stringValue();
			final String vehicleRegNbr = request("vehicleRegNbr").stringValue();
			final String vinNbr = request("vinNbr").stringValue();
			final String carStyle = request("carStyle").stringValue();
			final String carEngineNbr= request("carEngineNbr").stringValue();
			
			String collectionPart = request("collectionPart").stringValue();
			String carSource = request("carSource").stringValue();
			String parkingLocation = request("parkingLocation").stringValue();
			Integer quantityKey = request("quantityKey").intValue();
			if(quantityKey==0x80000000){
				quantityKey=null;
			}
			String keyManager = request("keyManager").stringValue();
			final String color = request("color").stringValue();
			String keyManagerPhone = request("keyManagerPhone").stringValue();
			Long kilometer = request("kilometer").longValue();
			if(kilometer==0x8000000000000000L){
				kilometer=null;
			}
			String linkMan = request("linkMan").stringValue();
			String carSubmitterNme = request("carSubmitterNme").stringValue();
			String carSubmitterPhone = request("carSubmitterPhone").stringValue();
			String licenceType = request("licenceType").stringValue();
			String handoverWish = request("handoverWish").stringValue();
			Double parkingFee = request("parkingFee").doubleValue();
			if(parkingFee==0x0.0000000000001P-1022){
				parkingFee= null;
			}
			final Date repossDate = request("repossDate").dateValue();
			String memo = request("memo").stringValue();
			String isSeal = request("isSeal").stringValue();
			String sealMemo = request("sealMemo").stringValue();
			String isBuyback = request("isBuyback").stringValue();
			
			Date entryDate = new java.util.Date(); //让oracle中date型的数据精确到秒，同时修改xml文件映射为timestamp
			entryDate =DateUtils.getBusinessDate("0001");
			
			final String userId=this.getUserId();
			final	String repossStatus="Y";
			final	RepossEntry reEntry =new RepossEntry();
	     	reEntry.setCollectionPart(collectionPart);
			reEntry.setCarSource(carSource);
			
			reEntry.setCarSubmitterNme(carSubmitterNme);
			reEntry.setCarSubmitterPhone(carSubmitterPhone);
			reEntry.setCaseId(caseId);
			reEntry.setEntryDate(entryDate);
			reEntry.setHandoverWish(handoverWish);
			reEntry.setIsSeal(isSeal);
			reEntry.setKeliometer(kilometer);
			reEntry.setKeyManager(keyManager);
			reEntry.setKeyManagerPhone(keyManagerPhone);
			reEntry.setLicenceType(licenceType);
			reEntry.setLinkMan(linkMan);
			reEntry.setMemo(memo);
			reEntry.setOperator(userId);
			reEntry.setParkingFee(parkingFee);
			reEntry.setParkingLocation(parkingLocation);
			reEntry.setQuantityKey(quantityKey);
			reEntry.setRepossDate(repossDate);
			reEntry.setRepossStatus(repossStatus);
			reEntry.setSealMemo(sealMemo);
			reEntry.setIsBuyback(isBuyback);
			reEntry.setUpdateDate(entryDate);
			
			
			//获取发动机号
			//收车表记录车型、车牌、车架、发动机号
			reEntry.setVehicleRegNbr(vehicleRegNbr);
			reEntry.setVinNbr(vinNbr);
			reEntry.setCarStyle(carStyle);
			reEntry.setCarEngineNbr(carEngineNbr);
			reEntry.setColor(color);

			CaseSumNew caseSum = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
			RepossEntry exitEntry =RepossHelper.getInstance().getRepossByContractNo(caseId, caseSum.getContractNo());
			result.put("status", "");
			if (exitEntry!=null){
				result.put("status", "Y");
				result.put("state", "000");
				result.put("msg", "查询异常：已登记收车");
				paraseJsonDateFormatDefault(result);
				return success();
			}
			
			final Double pf = parkingFee==null?0:parkingFee;
			
			HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
				
				public Object doInHibernate(Session session) throws HibernateException {
					CaseSumNew caseSum = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
					ContractSum contractSum = ContractSumHander.getInstance().getContractSumByNo(caseSum.getContractNo());
					
					reEntry.setContractNo(caseSum.getContractNo());
					
					HibernateTemplateEx.getInstance().save(reEntry);
					contractSum.setRepossDate(repossDate);
					caseSum.setRepossDate(repossDate);
					if(repossDate==null||"".equals(repossDate.toString())){
						caseSum.setRepossStatus("N");
						contractSum.setRepairStatus("N");
					}else{
						caseSum.setRepossStatus("Y");
						contractSum.setRepairStatus("Y");
					}
					//记录车牌号、车型、车架号、发动机号
					caseSum.setAssetModelDsc(carStyle);
					caseSum.setVehicleRegNbr(vehicleRegNbr);
					caseSum.setVinNbr(vinNbr);
					caseSum.setEngineNo(carEngineNbr);
					contractSum.setAssetModelDsc(carStyle);
					contractSum.setVehicleRegNbr(vehicleRegNbr);
					contractSum.setVinNbr(vinNbr);
					contractSum.setEngineNo(carEngineNbr);
					
					HibernateTemplateEx.getInstance().saveOrUpdate(caseSum);
					HibernateTemplateEx.getInstance().saveOrUpdate(contractSum);
					
					//车辆主信息
					CarInfoMain cim=new CarInfoMain(caseSum,color);
					HibernateTemplateEx.getInstance().saveOrUpdate(cim);
					HibernateTemplateEx.getInstance().flush();
					String hql = "from Writeoffs wo where wo.caseId = '"+ caseId +"' and wo.writeOffFlag='Y'";
					List<Writeoffs> woList = HibernateTemplateEx.getInstance().find(hql);
					if(woList!=null && woList.size()>0){
						Writeoffs wf = woList.get(0);
						wf.setParkingFee(pf);
						HibernateTemplateEx.getInstance().saveOrUpdate(wf);
						HibernateTemplateEx.getInstance().flush();
					}
					return null;
				}
			});
			result.put("state", "001");
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "查询异常："+e.getMessage());
			logger.error("查询异常：+"+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
		return success();
	}
}
