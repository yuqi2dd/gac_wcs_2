package net.atos.wcs.app.carInfo.web;

import java.sql.Timestamp;
import java.util.HashMap;
import java.util.List;

import net.atos.wcs.app.common.web.AppWebAction;
import net.atos.wcs.entity.carInfo.CarInfo;
import net.atos.wcs.entity.carInfo.CarInfoMain;
import net.atos.wcs.entity.cases.CaseSumNew;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.utils.DateUtils;

public class CarInfoWebAction extends AppWebAction{
	/**
	 * 得到车辆信息记录
	 * 
	 * @return
	 */
	public Object actViewCarInfoList() {
		HashMap<String, Object> result = new HashMap<String, Object>();
		try{
		
			String caseId = request("caseId").stringValue();
			SQL sql = new SQL("from CarInfo where createTime is not null and caseId = '" + caseId + "' order by createTime desc");
			List<CarInfo> carInfoList = super.findPartByHQL(sql, 0, 3);
			result.put("caseId", caseId);
			result.put("carInfoList", carInfoList);
			CaseSumNew caseSum = (CaseSumNew) HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
			result.put("vehicleRegNbr", caseSum.getVehicleRegNbr());
			result.put("repossStatus", caseSum.getRepossStatus());
			result.put("vinNbr", caseSum.getVinNbr());
			result.put("engineNo", caseSum.getEngineNo());
			result.put("assetModelDsc", caseSum.getAssetModelDsc());
			result.put("contractNo", caseSum.getContractNo());
			String contractId = caseSum.getContractId().toString();
			result.put("contractId", contractId);
			result.put("state", "001");
		}
		catch(Exception e){
	    		result.put("state", "000");
	    		result.put("msg", "查询异常："+e.getMessage());
	    		logger.error("查询异常：+"+e.getMessage(),e);
	    }
		paraseJsonDateFormatDefault(result);
		return success();
	}
	
	/**
	 * 添加车辆信息
	 * 
	 * @return
	 */
	public Object actAddCarInfo() {
		HashMap<String, Object> result = new HashMap<String, Object>();
		try{
			String carInfoId = request("carInfoId").stringValue();
			String caseId = request("caseId").stringValue();
			String contractNo = request("contractNo").stringValue();
			String vehicleNo = request("vehicleNo").stringValue();
			String carColor = request("carColor").stringValue();
			String isStrawbuyer = request("isStrawbuyer").stringValue();
			String isGps = request("isGps").stringValue();
			String vinNbr = request("vinNbr").stringValue();
			String engineNo = request("engineNo").stringValue();
			String assetModelDsc = request("assetModelDsc").stringValue();
			String carYear = request("carYear").stringValue();
			String isReposs = request("isReposs").stringValue();
			String repossPerson = request("repossPerson").stringValue();
			String isSell = request("isSell").stringValue();
			String beforeRepossStatus = request("beforeRepossStatus").stringValue();
			String carLocation = request("carLocation").stringValue();
			String carAppearance = request("carAppearance").stringValue();
			String carStatus = request("carStatus").stringValue();
			String carStatusInfo = request("carStatusInfo").stringValue();
			String carControlman = request("carControlman").stringValue();
			String carControlmanRel = request("carControlmanRel").stringValue();
			String carControlmanPhone = request("carControlmanPhone").stringValue();
			String carControlmanName = request("carControlmanName").stringValue();
			String carControlmanAddr = request("carControlmanAddr").stringValue();
			String drivingDistance = request("drivingDistance").stringValue();
			Timestamp createTime=DateUtils.getBusinessTimestamp("0001");
			double drivingDistanceD = 0d;
	
			if (drivingDistance != null && !"".equals(drivingDistance)) {
				drivingDistanceD = Double.parseDouble(drivingDistance);
			} else {
				drivingDistanceD = Double.parseDouble("0");
			}
	
			CarInfo carInfo = new CarInfo();
			if (carInfoId != null && !"".equals(carInfoId)) {
				carInfo =(CarInfo) HibernateTemplateEx.getInstance().get(CarInfo.class, carInfoId);
			}
			else{
				carInfo.setCreateTime(createTime);
			}
			carInfo.setCaseId(caseId);
			carInfo.setContractNo(contractNo);
			carInfo.setVehicleNo(vehicleNo);
			carInfo.setCarColor(carColor);
			carInfo.setIsStrawbuyer(isStrawbuyer);
			carInfo.setIsGps(isGps);
			carInfo.setVinNbr(vinNbr);
			carInfo.setEngineNo(engineNo);
			carInfo.setAssetModelDsc(assetModelDsc);
			carInfo.setCarYear(carYear);
			carInfo.setIsReposs(isReposs);
			carInfo.setRepossPerson(repossPerson);
			carInfo.setIsSell(isSell);
			carInfo.setBeforeRepossStatus(beforeRepossStatus);
			carInfo.setCarLocation(carLocation);
			carInfo.setCarAppearance(carAppearance);
			carInfo.setCarStatus(carStatus);
			carInfo.setCarStatusInfo(carStatusInfo);
			carInfo.setCarControlman(carControlman);
			carInfo.setCarControlmanRel(carControlmanRel);
			carInfo.setCarControlmanPhone(carControlmanPhone);
			carInfo.setCarControlmanName(carControlmanName);
			carInfo.setCarControlmanAddr(carControlmanAddr);
			carInfo.setDrivingDistance(drivingDistanceD);
	
			HibernateTemplateEx.getInstance().saveOrUpdate(carInfo);
	
			// 同步更新CaseSum信息
			 CaseSumNew caseSum = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
			 caseSum.setVehicleRegNbr(vehicleNo);
			 caseSum.setVinNbr(vinNbr);
			 caseSum.setAssetModelDsc(assetModelDsc);
			 caseSum.setEngineNo(engineNo);
			 HibernateTemplateEx.getInstance().saveOrUpdate(caseSum);
			// 保存车辆主信息
			CarInfoMain carInfoMain = new CarInfoMain(caseSum,carColor);
			HibernateTemplateEx.getInstance().saveOrUpdate(carInfoMain);
			result.put("state", "001");
			
		}
		catch(Exception e){
    		result.put("state", "000");
    		result.put("msg", "查询异常："+e.getMessage());
    		logger.error("查询异常：+"+e.getMessage(),e);
		}
		paraseJsonDateFormatDefault(result);
		return actViewCarInfoList();
	}
}
