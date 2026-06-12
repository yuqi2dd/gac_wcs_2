package net.atos.wcs.kcss;

import net.atos.wcs.entity.kcss.*;
import net.atos.wcs.kcss.utils.KcssCommonWebAction;
import net.atos.wcs.kcss.utils.KcssExcelTemplateUtil;
import net.atos.wcs.kcss.utils.KcssNumberUtil;
import net.atos.wcs.kcss.utils.KcssWordTemplateUtil;
import net.atos.wcs.repossession.web.PageModel;
import net.atos.wcs.study.utils.ZipUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang.StringUtils;
import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.java.util.WorkbenchConfig;
import workbench.utils.DateFormatUtils;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.Charset;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 职责：经销商处理类
 *
 * @author linjl
 */
public class KcssDealerWebAction extends KcssCommonWebAction {
	private final static Map<String,String> TEMPLATES1 = new LinkedHashMap<String, String>();
	private final static Map<String,String> TEMPLATES2 = new LinkedHashMap<String, String>();
	private static final String MODEL_ID = "2025090511";
	private static final String MODEL_NAME = "库存诉讼管理";
	static {
		TEMPLATES1.put("fkmxbb.xlsx","放款明细报表.xlsx");
		TEMPLATES1.put("qkmxbb.xlsx","欠款明细报表.xlsx");
		TEMPLATES2.put("msqsz-zyd.docx","民事起诉状-自营贷.docx");
		TEMPLATES2.put("msqsz-hcd.docx","民事起诉状-汇财贷.docx");
	}

    /**
     * 功能：列表查询ajax
     */
    public Object actQuery() {
		this.validateAuth(MODEL_ID, MODEL_NAME);
        SqlBuilder sqlBuilder =  SQL.begin().sql("SELECT " +
        	"D.DLR_ID as id" +
			",D.DLR_NAME as dealerName" +
			",D.DLR_ID as dealerId" +
			",D.UNIFIED_SOCIAL_CREDIT_CODE as unifiedCreditCode" +
			",D.REGISTERED_ADDRESS as registrationAddress" +
			",D.CONTACT_PHONE as contactPhone" +
			",D.CORPORATE_REPRESENTATIVE as legalRepresentative" +
			",D.ID_NO as legalRepCertNo" +
			",D.COR_CONTACT_PHONE as legalRepPhone" +
			",D.NAME as groupName" +
			",D.GROUP_CODE as groupCode" +
			",D.DLR_CODE as dealerCode" +
			",D.DIST_NAME as hostFactoryName" +
			",D.SURETY_BALANCE as deposit" +
			//",D.AGREEMENT_DATE as agreementDate" +
			",L.TAG_CODE as liTagCode" +
			",L.TAG_TIME as liTagName" +
                " FROM WCS_DEALER_DIM D left join KCSS_LITIGATION L on D.DLR_ID = L.DEALER_ID where 1 = 1 ");
		this.queryLike(sqlBuilder, "dealerName", "DLR_NAME");
		this.queryLike(sqlBuilder, "dealerCode", "DLR_CODE");
		this.queryLike(sqlBuilder, "hostFactoryName", "DIST_NAME");
		this.queryLike(sqlBuilder, "groupName", "NAME");

		PageModel pageModel = new PageModel(JdbcTemplateEx.getInstance(), sqlBuilder.end());
		int pageNo = request("moveToPage").intValue();
		List lists = pageModel.fetchPage(pageNo);
		this.setTransientVar("lists", lists);
		this.setTransientVar("pageModel", pageModel);
        return success();
    }


    /**
     * 功能：跳转编辑
     * @return
     */
    public Object actEdit() {
		this.validateAuth(MODEL_ID, MODEL_NAME);
    	String id = request("id").stringValue();
		KcssDealer entity;
		if (StringUtils.isNotBlank(id)) {
			entity = (KcssDealer) HibernateTemplateEx.getInstance().get(KcssDealer.class,Long.valueOf(id));
		} else {
			entity = new KcssDealer();
		}
		this.setTransientVar("entity",entity);

		SqlBuilder sqlBuilder = SQL.begin().sql("from KcssLitigation where dealerId = ?",id);
		KcssLitigation kcssLitigation = (KcssLitigation) HibernateTemplateEx.getInstance().findOneByHql(sqlBuilder.end());
		if(kcssLitigation == null) {
			kcssLitigation = new KcssLitigation();
		}
		this.setTransientVar("kcssLitigation",kcssLitigation);


		sqlBuilder = SQL.begin().sql("FROM KcssUgarantorOrg where dlrId = ?" , StringUtils.isNotBlank(id) ? Long.valueOf(id) : null);
		List<KcssUgarantorOrg> orgLists = HibernateTemplateEx.getInstance().findByHQL(sqlBuilder.end());
		this.setTransientVar("orgLists", orgLists);


		sqlBuilder =  SQL.begin().sql("FROM KcssUgarantorUser where dlrId = ?" , StringUtils.isNotBlank(id) ? Long.valueOf(id) : null);
		List<KcssUgarantorUser> userLists = HibernateTemplateEx.getInstance().findByHQL(sqlBuilder.end());
		this.setTransientVar("userLists", userLists);

		sqlBuilder =  SQL.begin().sql("FROM KcssFiles where isDelete != '1' and dealerId = ?" , id);
		List<KcssFiles> fileLists = HibernateTemplateEx.getInstance().findByHQL(sqlBuilder.end());
		this.setTransientVar("fileLists", fileLists);


		sqlBuilder  =  SQL.begin().sql("FROM KcssVin where dlrName = ?" , entity.getDlrName());
		List<KcssVin> vinLists = HibernateTemplateEx.getInstance().findByHQL(sqlBuilder.end());
		this.setTransientVar("vinLists", vinLists);

		sqlBuilder  =  SQL.begin().sql("FROM KcssDealerBrand where dlrId = ?" , StringUtils.isNotBlank(id) ? Long.valueOf(id) : null);
		List<KcssDealerBrand> dealerBrandLists = HibernateTemplateEx.getInstance().findByHQL(sqlBuilder.end());
		this.setTransientVar("dealerBrandLists", dealerBrandLists);

		sqlBuilder  =  SQL.begin().sql("FROM KcssProtocol where dlrId = ?" , StringUtils.isNotBlank(id) ? Long.valueOf(id) : null);
		List<KcssDealerBrand> protocolLists = HibernateTemplateEx.getInstance().findByHQL(sqlBuilder.end());
		this.setTransientVar("protocolLists", protocolLists);

		return success();
    }


    public Object actExportTemplate() {
		this.validateAuth(MODEL_ID, MODEL_NAME);
    	int type = request("type").intValue(1);
    	List<Object> lists = new ArrayList();

		if(type == 1) {
			Iterator<String> it = TEMPLATES1.keySet().iterator();
			while(it.hasNext()) {
				String key = it.next();
				Map map = new HashMap();
				map.put("id",key);
				map.put("name",TEMPLATES1.get(key));
				lists.add(map);
			}
		}else {
			Iterator<String> it = TEMPLATES2.keySet().iterator();
			while(it.hasNext()) {
				String key = it.next();
				Map map = new HashMap();
				map.put("id",key);
				map.put("name",TEMPLATES2.get(key));
				lists.add(map);
			}
		}
		this.setTransientVar("lists", lists);
		return success();
	}

	public Object actDoExportTemplate() throws IOException {
		this.validateAuth(MODEL_ID, MODEL_NAME);
		String templateIds = request("templateIds").stringValue();
		String dealerIds = request("dealerIds").stringValue();
		if(StringUtils.isBlank(templateIds) || StringUtils.isBlank(dealerIds)) {
			return error("参数异常");
		}

		String[] dealerIdArray = dealerIds.split(",");
		String[] templateIdArray = templateIds.split(",");


		String basePath = WorkbenchConfig.getWCSATMTPath();
		long fileName = System.currentTimeMillis();
		String zipDir = basePath + "/kcss/exports/" + fileName;
		String zipFile = basePath + "/kcss/exports/" + fileName + ".zip";
		DateFormat dateEndFormat = new SimpleDateFormat("yyyyMMdd");
		String dateEnd = dateEndFormat.format(new Date());
		for(String dealerId : dealerIdArray) {
			Map dataMap = new HashMap();
			KcssDealer kcssDealer = (KcssDealer)HibernateTemplateEx.getInstance().findOneByHql(SQL.begin().sql("from KcssDealer where dlrId = ? ", Long.valueOf(dealerId)).end());
			String dealerName = kcssDealer.getDlrName();
			if(StringUtils.isBlank(dealerName)) {
				continue;
			}
			dataMap.put("dateEnd",dateEnd);
			for(String templateId : templateIdArray) {
				String templateName = TEMPLATES1.get(templateId);
				if(StringUtils.isBlank(templateName)) {
					templateName = TEMPLATES2.get(templateId);
				}



				SqlBuilder sqlBuilder = sqlBuilder =  SQL.begin().sql("FROM KcssVin where dlrName = ?" , kcssDealer.getDlrName());
				List<KcssVin> vinLists = HibernateTemplateEx.getInstance().findByHQL(sqlBuilder.end());
				try {
					String filePath = zipDir + "/"
							+ dealerName + "-" + templateName;
					FileUtils.touch(new File(filePath));
					if(templateId.endsWith(".xlsx") || templateId.endsWith(".xls") ) {
						//KcssExcelTemplateUtil.generateExcelFromClasspath("net/atos/wcs/kcss/templates/" + templateId,dataMap, filePath);
						List lists = new ArrayList();
						for(KcssVin vin : vinLists) {
							Map<String,Object> map = new HashMap<String, Object>();
							map.put("vin",vin);
							map.put("dealer",kcssDealer);
							lists.add(map);
						}
						dataMap.put("lists",lists);
						KcssExcelTemplateUtil.generateExcel("resource/docTemplate/kcss/" + templateId,dataMap,filePath);
					}else {
						Map<String,Object> wordData = new HashMap<String, Object>();
						wordData.put("经销商名称",kcssDealer.getDlrName());
						wordData.put("经销商统一社会信用代码",kcssDealer.getUnifiedSocialCreditCode());
						wordData.put("经销商住所地",kcssDealer.getRegisteredAddress());
						wordData.put("经销商法定代表人姓名",kcssDealer.getCorporateRepresentative());
						wordData.put("经销商联系电话",kcssDealer.getContactPhone());
						wordData.put("自然人循环", new ArrayList());

						sqlBuilder =  SQL.begin().sql("FROM KcssUgarantorOrg where dlrId = ?" , Long.valueOf(dealerId));
						List<KcssUgarantorOrg> orgLists = HibernateTemplateEx.getInstance().findByHQL(sqlBuilder.end());
						List<Map<String,Object>> orgDataList = new ArrayList<Map<String, Object>>();
						int i = 1;
						for(KcssUgarantorOrg org : orgLists) {
							Map<String,Object> newMap = new HashMap<String, Object>();
							newMap.put("保证人（机构）名称",org.getEnterpriseName());
							newMap.put("保证人（机构）数字", KcssNumberUtil.convertToChinese(++i));
							newMap.put("保证人（机构）统一社会信用代码", org.getUnifiedSocialCreditCode());
							newMap.put("保证人（机构）住所地", org.getAddress());
							newMap.put("保证人（机构）法定代表人姓名", org.getName());
							newMap.put("保证人（机构）联系电话", org.getContactPhone());
							orgDataList.add(newMap);
						}
						wordData.put("机构循环", orgDataList);

						sqlBuilder =  SQL.begin().sql("FROM KcssUgarantorUser where dlrId = ?" , Long.valueOf(dealerId));
						List<KcssUgarantorUser> userLists = HibernateTemplateEx.getInstance().findByHQL(sqlBuilder.end());
						List<Map<String,Object>> userDataList = new ArrayList<Map<String, Object>>();
						for(KcssUgarantorUser user : userLists) {
							Map<String,Object> newMap = new HashMap<String, Object>();
							newMap.put("保证人（自然人）数字", KcssNumberUtil.convertToChinese(++i));
							String names = user.getName();
							newMap.put("保证人（自然人）名称", user.getName());
							newMap.put("保证人（自然人）身份证号码", user.getIdNo());
							newMap.put("保证人（自然人）住址", user.getAddress());
							newMap.put("保证人（自然人）电话",user.getPhone());
							userDataList.add(newMap);
						}
						wordData.put("自然人循环", userDataList);

						BigDecimal totalOutstandingAmount = new BigDecimal(0);//未偿本金
						BigDecimal outstandingInterest = new BigDecimal(0);//未结清利息
						BigDecimal outstandingPenalty = new BigDecimal(0);//未结清罚息
						for(KcssVin vin : vinLists) {
							totalOutstandingAmount = totalOutstandingAmount.add(KcssNumberUtil.getBigDecimal(vin.getUnpaidAmt())) ;
							outstandingInterest = outstandingInterest.add(KcssNumberUtil.getBigDecimal(vin.getDspUnpaidAmt())) ;
							outstandingPenalty = outstandingPenalty.add(KcssNumberUtil.getBigDecimal(vin.getPenUnpaidAmt())) ;
						}

						totalOutstandingAmount = totalOutstandingAmount.setScale(2, BigDecimal.ROUND_HALF_UP);
						outstandingInterest = outstandingInterest.setScale(2, BigDecimal.ROUND_HALF_UP);
						outstandingPenalty = outstandingPenalty.setScale(2, BigDecimal.ROUND_HALF_UP);
						wordData.put("欠款总额", totalOutstandingAmount.add(outstandingInterest).add(outstandingPenalty));
						wordData.put("未偿本金", totalOutstandingAmount);
						wordData.put("未偿利息", outstandingInterest);
						wordData.put("未偿罚息", outstandingPenalty);

						BigDecimal deposit = KcssNumberUtil.getBigDecimal(kcssDealer.getSuretyBalance() == null ? "" : kcssDealer.getSuretyBalance().toString());
						deposit = deposit.setScale(2, BigDecimal.ROUND_HALF_UP);
						wordData.put("保证金",deposit);
						wordData.put("尚欠原告",totalOutstandingAmount.subtract(deposit));

						Date now  = new Date();
						DateFormat dfnow = new SimpleDateFormat("yyyy年MM月dd日");
						wordData.put("导出文书日期", dfnow.format(now));

						//所有担保人被告
						//被告二、被告三、被告四、被告五、被告六、被告七（视保证人数量确定）
						String allBeigao = "";
						for(int j = 2 ; j <= i ; j++) {
							if(StringUtils.isNotBlank(allBeigao)) {
								allBeigao += "、";
							}
							allBeigao += "被告" + KcssNumberUtil.convertToChinese(j);
						}
						wordData.put("所有担保人被告", allBeigao);

						KcssWordTemplateUtil.generateWord("resource/docTemplate/kcss/" + templateId,wordData, filePath);
					}
				}catch (Exception e) {
					e.printStackTrace();
				}
			}
		}

		File zipDirFile = new File(zipDir);
		if(!zipDirFile.exists() || zipDirFile.listFiles().length == 0) {
			FileUtils.touch(new File(zipDir + "/没有文件"));
		}else if(zipDirFile.listFiles().length == 1) {
			File file = zipDirFile.listFiles()[0];
			doDownload(file,file.getName() , FilenameUtils.getExtension(file.getName()), false);
		}else {
			DateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			String comment = "下载时间" + df.format(new Date()) + "\r\n" + "下载用户：" + getUserId();
			ZipUtils.zipDirectory(zipDir,zipFile, comment);
			doDownload(new File(zipFile),"导出" + ".zip" , "zip" , false);
			FileUtils.deleteQuietly(new File(zipFile));
		}
		FileUtils.deleteQuietly(new File(zipDir));
		return success();
	}

	/**
	 * 功能：列表查询ajax
	 */
	public Object actExportLitigation() {
		this.validateAuth(MODEL_ID, MODEL_NAME);
		try {
			SqlBuilder sqlBuilder =  SQL.begin().sql("SELECT \n" +
					"    D.DLR_ID,\n" +
					"    D.DLR_NAME,\n" +
					"    D.DLR_CODE,\n" +
					"    D.DIST_NAME,\n" +
					"    CASE \n" +
					"        WHEN EXISTS (\n" +
					"            SELECT 1 \n" +
					"            FROM WCS_VIN_DIM v\n" +
					"            WHERE v.DLR_NAME = d.DLR_NAME  -- 关联条件\n" +
					"            AND v.JL_FLAG = 'Y'  -- JL_FLAG是Y的记录\n" +
					"        ) THEN 'Y'\n" +
					"        ELSE 'N'\n" +
					"    END AS JL_FLAG\n" +
					"FROM WCS_DEALER_DIM D where 1=1 ");

			/*kcssLitigation.setDealerId(Long.valueOf(id));
			kcssLitigation.setDistributorName(entity.getDistName());
			kcssLitigation.setDealerNameInChinese(entity.getDlrName());
			kcssLitigation.setDistributorDealerCode(entity.getDlrCode());
			kcssLitigation.setPortfolioFlag("N");
			if(vinLists != null && vinLists.size() > 0) {
				if(vinLists.stream().anyMatch(vin -> StringUtils.equals(vin.getJlFlag(),"Y"))) {
					kcssLitigation.setPortfolioFlag("Y");
				}
			}*/

			String selectCheckboxAll = request("selectCheckboxAll").stringValue();
			String[] selectCheckbox = request("selectCheckbox").stringArrayValue();
			selectCheckbox = selectCheckbox == null ? new String[] {} : selectCheckbox;
			if(StringUtils.equals(selectCheckboxAll,"1") ||  selectCheckbox.length == 0) {
				this.queryLike(sqlBuilder, "dealerName", "D.DLR_NAME");
				this.queryLike(sqlBuilder, "dealerCode", "D.DLR_CODE");
				this.queryLike(sqlBuilder, "hostFactoryName", "D.DIST_NAME");
				this.queryLike(sqlBuilder, "groupName", "D.NAME");
			}else {
				String inText = Arrays.stream(selectCheckbox).map(x-> "?").collect(Collectors.joining(","));
				sqlBuilder.sql(" and D.DLR_ID in (" + inText + ")" , selectCheckbox);
			}




			List<Map<String,Object>> lists = JdbcTemplateEx.getInstance().find(sqlBuilder.end());
			List<Long> ids = lists.stream().map(x->Long.valueOf(x.get("DLR_ID").toString())).collect(Collectors.toList());
			String textIn = ids.stream().map(x->"?").collect(Collectors.joining(","));
			sqlBuilder  =  SQL.begin().sql("FROM KcssLitigation where dealerId in (" +textIn +")" , ids.toArray());
			List<KcssLitigation> litigationLists = HibernateTemplateEx.getInstance().findByHQL(sqlBuilder.end());
			/*this.setTransientVar("vinLists", vinLists);*/
			List<KcssLitigation> resultLists = new ArrayList<>();
			for(Map<String,Object> map : lists) {
				Long dealerId = Long.valueOf(map.get("DLR_ID").toString());
				KcssLitigation litigation = null;
				for(KcssLitigation tempLitigation : litigationLists) {
					if(tempLitigation.getDealerId().equals(dealerId)) {
						litigation = tempLitigation;
						break;
					}
				}
				if(litigation == null) {
					litigation = new KcssLitigation();
					litigation.setDealerId(dealerId);
					litigation.setDealerNameInChinese((String)map.get("DLR_NAME"));
					litigation.setDistributorDealerCode((String)map.get("DLR_CODE"));
					litigation.setDistributorName((String)map.get("DIST_NAME"));
					litigation.setPortfolioFlag((String)map.get("JL_FLAG"));
				}
				resultLists.add(litigation);
			}


			String basePath = WorkbenchConfig.getWCSATMTPath();
			long fileName = System.currentTimeMillis();
			String filePath = basePath + "/kcss/exports/" + fileName + ".xlsx";
			Map<String,Object> dataMap = new HashMap<>();
			dataMap.put("lists",resultLists);
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
			dataMap.put("sdf",sdf);
			KcssExcelTemplateUtil.generateExcel("resource/docTemplate/kcss/exportLitigation.xlsx",dataMap,filePath);
			File file = new File(filePath);
			doDownload(file, "诉讼信息" + DateFormatUtils.format(new Date(),"yyyyMMdd") + ".xlsx", "xlsx", false);
			file.delete();
		} catch (Exception eee) {
			eee.printStackTrace();
			logger.error("Download log file error", eee);
		}
		return success();
	}

}
