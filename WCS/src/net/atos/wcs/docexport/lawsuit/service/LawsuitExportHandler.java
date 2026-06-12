package net.atos.wcs.docexport.lawsuit.service;

import java.util.LinkedHashMap;
import java.util.Map;

import net.atos.wcs.docexport.BasicDocGenerator;
import net.atos.wcs.docexport.IDocumentGenerator;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.BeanLoader;

public class LawsuitExportHandler extends EntityDao {
	
	public static final String DOC_FILE_PATH = "LawsuitExport";
	static LawsuitExportHandler _instance = new LawsuitExportHandler();
	
	public static LawsuitExportHandler getInstance() {
		if (BeanLoader.containsBean(LawsuitExportHandler.class))
			return (LawsuitExportHandler) BeanLoader.getBean(LawsuitExportHandler.class);
		else {
    		_instance.setHibernateTemplate(HibernateTemplateEx.getInstance());
    		_instance.setJdbcTemplate((JdbcTemplateEx.getInstance()));
			return _instance;
		}
	}
	
	private static Map<String, String> DOC_TYPE_MAP = 
		new LinkedHashMap<String, String>();
	private static Map<String, String> DOC_TYPE_MAP_RJL =
			new LinkedHashMap<String, String>();
	static {
		DOC_TYPE_MAP_RJL.put("PGP_0001", "抵押车辆拍卖价款优先受偿的申请");
		DOC_TYPE_MAP_RJL.put("PPG_0001", "财产保全担保书");
		DOC_TYPE_MAP_RJL.put("PPA_0001", "财产保全申请书（保全1人）");
		DOC_TYPE_MAP_RJL.put("PPA_0002", "诉讼财产保全申请书（保全2人）");
		DOC_TYPE_MAP_RJL.put("NPA_0001", "撤诉申请书");
		DOC_TYPE_MAP_RJL.put("GEC_0001", "广汽-东方昆仑-诉状模板1（1借款人）");
		DOC_TYPE_MAP_RJL.put("GEC_0002", "广汽-东方昆仑-诉状模板2（2共同借款人）");
		DOC_TYPE_MAP_RJL.put("GEC_0003", "广汽-东方昆仑-诉状模板3（1借款人+配偶）");
		DOC_TYPE_MAP_RJL.put("GEC_0004", "广汽-东方昆仑-诉状模板4（1借款人+担保人）");
		DOC_TYPE_MAP_RJL.put("GEC_0005", "广汽-东方昆仑-诉状模板5（2共同借款人+担保人）");
		DOC_TYPE_MAP_RJL.put("GEC_0006", "广汽-东方昆仑-诉状模板6（1借款人+配偶+担保人）");
		DOC_TYPE_MAP_RJL.put("RJL_0001", "联合贷起诉状");
		DOC_TYPE_MAP_RJL.put("GEF_0001", "广汽-诉状模板1全额（1借款人）");
		DOC_TYPE_MAP_RJL.put("GEF_0002", "广汽-诉状模板2全额（2共同借款人）");
		DOC_TYPE_MAP_RJL.put("GEF_0003", "广汽-诉状模板3全额（1借款人+配偶）");
		DOC_TYPE_MAP_RJL.put("GEF_0004", "广汽-诉状模板4全额（1借款人+担保人）");
		DOC_TYPE_MAP_RJL.put("GEF_0005", "广汽-诉状模板5全额（2共同借款人+担保人）");
		DOC_TYPE_MAP_RJL.put("GEF_0006", "广汽-诉状模板6全额（1借款人+配偶+担保人）");
		DOC_TYPE_MAP_RJL.put("LOA_0001", "授权委托书（申请优先权）");
		DOC_TYPE_MAP_RJL.put("LOA_0002", "授权委托书（诉讼-律所）");
		DOC_TYPE_MAP_RJL.put("LOA_0003", "授权委托书（诉讼-员工）");
		DOC_TYPE_MAP_RJL.put("LOA_0004", "授权委托书（执行-律所）");
		DOC_TYPE_MAP_RJL.put("LOA_0005", "授权委托书（执行-员工）");
		DOC_TYPE_MAP_RJL.put("LOA_0006", "授权委托书（仲裁）");
		DOC_TYPE_MAP_RJL.put("RPA_0001", "退费申请书（保证金）");
		DOC_TYPE_MAP_RJL.put("RPA_0002", "退费申请书（诉讼费）");
		DOC_TYPE_MAP_RJL.put("AOE_0001", "申请执行书（1个被执行人）");
		DOC_TYPE_MAP_RJL.put("AOE_0002", "申请执行书（2个被执行人）");
		DOC_TYPE_MAP_RJL.put("AOE_0003", "申请执行书（3个被执行人）");
		DOC_TYPE_MAP_RJL.put("AOC_0001", "结案申请");
		DOC_TYPE_MAP_RJL.put("UPD_0001", "未还款明细1");
		DOC_TYPE_MAP_RJL.put("UPD_0002", "未还款明细2");
		DOC_TYPE_MAP_RJL.put("PPB_0001", "还款计划书");
		DOC_TYPE_MAP_RJL.put("PRL_0001", "证据清单");
		DOC_TYPE_MAP_RJL.put("AFA_0001", "仲裁申请书（1借款人）");
		DOC_TYPE_MAP_RJL.put("AFA_0002", "仲裁申请书（2共同借款人）");
		DOC_TYPE_MAP_RJL.put("AFA_0003", "仲裁申请书（1借款人+配偶）");
		DOC_TYPE_MAP_RJL.put("AFA_0004", "仲裁申请书（1借款人+担保人）");
		DOC_TYPE_MAP_RJL.put("AFA_0005", "仲裁申请书（2共同借款人+担保人）");
		DOC_TYPE_MAP_RJL.put("AFA_0006", "仲裁申请书（1借款人+配偶+担保人）");
		DOC_TYPE_MAP_RJL.put("PBC_0001", "关于返还抵押车辆或拍卖、变卖价款优先受偿申请书");
		DOC_TYPE_MAP_RJL.put("TRC_0001", "报案书1");
		DOC_TYPE_MAP_RJL.put("TRC_0002", "报案书2");

		DOC_TYPE_MAP = new LinkedHashMap<String, String>(DOC_TYPE_MAP_RJL);
		DOC_TYPE_MAP.remove("RJL_0001");
}
	
	public static Map<String, String> getDocType(String jlFlag){
		if("Y".equals(jlFlag)){
			return DOC_TYPE_MAP_RJL;
		}else{
			return DOC_TYPE_MAP;
		}
	}
	
	//免抵押用户诉讼文书
	private static Map<String, String> DOC_TYPE_MAP_FREE_MORTAGE = 
			new LinkedHashMap<String, String>();
	private static Map<String, String> DOC_TYPE_MAP_FREE_MORTAGE_RJL =
			new LinkedHashMap<String, String>();
		static {
			DOC_TYPE_MAP_FREE_MORTAGE_RJL.put("PPG_0001", "（无抵押）财产保全担保书");
			DOC_TYPE_MAP_FREE_MORTAGE_RJL.put("PPA_0001", "（无抵押）财产保全申请书（保全1人）");
			DOC_TYPE_MAP_FREE_MORTAGE_RJL.put("PPA_0002", "（无抵押）诉讼财产保全申请书（保全2人）");
			DOC_TYPE_MAP_FREE_MORTAGE_RJL.put("NPA_0001", "（无抵押）撤诉申请书");
			DOC_TYPE_MAP_FREE_MORTAGE_RJL.put("GEC_1001", "（无抵押）天河法院诉状模板1（1借款人）");
			DOC_TYPE_MAP_FREE_MORTAGE_RJL.put("GEC_1002", "（无抵押）天河法院诉状模板2（2共同借款人）");
			DOC_TYPE_MAP_FREE_MORTAGE_RJL.put("GEC_1003", "（无抵押）天河法院诉状模板3（1借款人+配偶）");
			DOC_TYPE_MAP_FREE_MORTAGE_RJL.put("GEC_1004", "（无抵押）天河法院诉状模板4（1借款人+担保人）");
			DOC_TYPE_MAP_FREE_MORTAGE_RJL.put("GEC_1005", "（无抵押）天河法院诉状模板5（2共同借款人+担保人）");
			DOC_TYPE_MAP_FREE_MORTAGE_RJL.put("GEC_1006", "（无抵押）天河法院诉状模板6（1借款人+配偶+担保人）");
			DOC_TYPE_MAP_FREE_MORTAGE_RJL.put("RJL_0001", "联合贷起诉状");
			DOC_TYPE_MAP_FREE_MORTAGE_RJL.put("GEF_1001", "（无抵押）诉状模板1全额（1借款人）");
			DOC_TYPE_MAP_FREE_MORTAGE_RJL.put("GEF_1002", "（无抵押）诉状模板2全额（2共同借款人）");
			DOC_TYPE_MAP_FREE_MORTAGE_RJL.put("GEF_1003", "（无抵押）诉状模板3全额（1借款人+配偶）");
			DOC_TYPE_MAP_FREE_MORTAGE_RJL.put("GEF_1004", "（无抵押）诉状模板4全额（1借款人+担保人）");
			DOC_TYPE_MAP_FREE_MORTAGE_RJL.put("GEF_1005", "（无抵押）诉状模板5全额（2共同借款人+担保人）");
			DOC_TYPE_MAP_FREE_MORTAGE_RJL.put("GEF_1006", "（无抵押）诉状模板6全额（1借款人+配偶+担保人）");
			DOC_TYPE_MAP_FREE_MORTAGE_RJL.put("LOA_0002", "（无抵押）授权委托书（诉讼-律所）");
			DOC_TYPE_MAP_FREE_MORTAGE_RJL.put("LOA_0003", "（无抵押）授权委托书（诉讼-员工）");
			DOC_TYPE_MAP_FREE_MORTAGE_RJL.put("LOA_0004", "（无抵押）授权委托书（执行-律所）");
			DOC_TYPE_MAP_FREE_MORTAGE_RJL.put("LOA_0005", "（无抵押）授权委托书（执行-员工）");
			DOC_TYPE_MAP_FREE_MORTAGE_RJL.put("LOA_0006", "（无抵押）授权委托书（仲裁）");
			DOC_TYPE_MAP_FREE_MORTAGE_RJL.put("RPA_0001", "（无抵押）退费申请书（保证金）");
			DOC_TYPE_MAP_FREE_MORTAGE_RJL.put("RPA_0002", "（无抵押）退费申请书（诉讼费）");
			DOC_TYPE_MAP_FREE_MORTAGE_RJL.put("AOE_1001", "（无抵押）申请执行书（1个被执行人）");
			DOC_TYPE_MAP_FREE_MORTAGE_RJL.put("AOE_1002", "（无抵押）申请执行书（2个被执行人）");
			DOC_TYPE_MAP_FREE_MORTAGE_RJL.put("AOE_1003", "（无抵押）申请执行书（3个被执行人）");
			DOC_TYPE_MAP_FREE_MORTAGE_RJL.put("AOC_0001", "（无抵押）结案申请");
			DOC_TYPE_MAP_FREE_MORTAGE_RJL.put("UPD_0001", "（无抵押）未还款明细1");
			DOC_TYPE_MAP_FREE_MORTAGE_RJL.put("UPD_0002", "（无抵押）未还款明细2");
			DOC_TYPE_MAP_FREE_MORTAGE_RJL.put("PPB_0001", "（无抵押）还款计划书");
			DOC_TYPE_MAP_FREE_MORTAGE_RJL.put("PRL_1001", "（无抵押）证据清单");
			DOC_TYPE_MAP_FREE_MORTAGE_RJL.put("AFA_1001", "（无抵押）仲裁申请书（1借款人）");
			DOC_TYPE_MAP_FREE_MORTAGE_RJL.put("AFA_1002", "（无抵押）仲裁申请书（2共同借款人）");
			DOC_TYPE_MAP_FREE_MORTAGE_RJL.put("AFA_1003", "（无抵押）仲裁申请书（1借款人+配偶）");
			DOC_TYPE_MAP_FREE_MORTAGE_RJL.put("AFA_1004", "（无抵押）仲裁申请书（1借款人+担保人）");
			DOC_TYPE_MAP_FREE_MORTAGE_RJL.put("AFA_1005", "（无抵押）仲裁申请书（2共同借款人+担保人）");
			DOC_TYPE_MAP_FREE_MORTAGE_RJL.put("AFA_1006", "（无抵押）仲裁申请书（1借款人+配偶+担保人）");
			DOC_TYPE_MAP_FREE_MORTAGE_RJL.put("TRC_1001", "（无抵押）报案书1");
			DOC_TYPE_MAP_FREE_MORTAGE_RJL.put("TRC_1002", "（无抵押）报案书2");

			DOC_TYPE_MAP_FREE_MORTAGE = new LinkedHashMap<String, String>(DOC_TYPE_MAP_FREE_MORTAGE_RJL);
			DOC_TYPE_MAP_FREE_MORTAGE.remove("RJL_0001");
	}
			
	public static Map<String, String> getDocTypeFreeMortage(String jlFlag){
		if("Y".equals(jlFlag)){
			return DOC_TYPE_MAP_FREE_MORTAGE_RJL;
		}else{
			return DOC_TYPE_MAP_FREE_MORTAGE;
		}
	}
	
	public static IDocumentGenerator getDocGenerator(){
		return new BasicDocGenerator();
	}
}