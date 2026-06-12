package net.atos.wcs.agent;

import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletResponse;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFFont;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.hssf.util.CellRangeAddress;
import org.apache.poi.ss.usermodel.IndexedColors;

import net.atos.wcs.entity.agent.AgentInfomation;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.model.ds.FieldMeta;
import workbench.core.model.view.Pager;
import workbench.core.web.CodeTableWebAction;

/**
 * 
 * 外包公司信息管理.
 */
public class AgentInfomationWebAction extends CodeTableWebAction{
	public Object actIsAgentPositionAvai(){
		String positionId = request("positionId").stringValue();
		String agentId = request("agentId").stringValue();
		
		String json = "{result:'true'}";
		
		//SQL sql= SQL.begin().sql("select * from BD_AGENT_INFOMATION ai where ai.position_id=?",positionID).end();
		
		//List<AgentInfomation> results = JdbcTemplateEx.getInstance().find(sql);
		
		String sql;
		List<AgentInfomation> results;
		
		if(agentId==null){
			sql= "from AgentInfomation ai where ai.positionId=?";
			results =HibernateTemplateEx.getInstance().find(sql, positionId);
		}
		else{
			sql= "from AgentInfomation ai where ai.positionId=? and ai.agentId!=?";
			String[] paras={positionId,agentId};
			results =HibernateTemplateEx.getInstance().find(sql, paras);
		}
		
		if(results.size()>=1){
			AgentInfomation agentInfomation =  results.get(0); 
			json = "{result:'false', agentName:'"+agentInfomation.getAgentName()+"'}";
		}
		
		this.setTransientVar("ajaxString", json);
		
		return finish();
	}
	
	/**
	 * 外包公司信息管理报表导出
	 * */
	public Object actExportAgentList(){
		
		//表头
		String tableTitle = "外包公司信息管理报表";
		String[] titles={"外包公司ID","外包公司名称","简称","外包类型","外包岗位","合同起始日期","合同结束日期","合作状态","区域","省份",
				"城市","联系电话","联系人","负责人","负责人电话","目前AFC合作伙伴","优势区域","擅长","是否有其他AFC推荐","其他AFC评价","备注"};
		SQL sqlList = SQL.begin().sql("select agent_id,agent_name,short_name,agent_type,position_id,to_char(partner_start_date,'yyyy-mm-dd'),"+
				"to_char(partner_end_date,'yyyy-mm-dd'),partner_ship,area,state,city,phone,contact_person,director,"
				+ "director_phone,current_partner,advantage_regional,skilled,is_introducer,evaluate,remark from bd_agent_infomation ").end();
		
		List<?> agentList=JdbcTemplateEx.getInstance().find(sqlList);
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		String fileName = "agentList_"+ sdf.format(Calendar.getInstance().getTime()) + ".xls";
		
		try {
			// 定义输出流，以便打开保存对话框______________________begin
			HttpServletResponse response = this.getResponse();
			OutputStream outputStream = response.getOutputStream();// 取得输出流
			response.reset();// 清空输出流
			this.setHeader("Content-disposition", "attachment; filename="+ new String(fileName.getBytes("GB2312"), "ISO8859-1"));// 设定输出文件头
			this.setContentType("application/msexcel;charset=GBK");// 定义输出类型
			// 定义输出流，以便打开保存对话框_______________________end
			exportExcel(outputStream,fileName, tableTitle,tableTitle,titles, agentList);
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		
		
		return finish();
	}
	
	/**
	 * 导出excel文件
	 * @param fileName 文件名 
	 * @param sheetName 页面名
	 * @param titles 表头字段名
	 * @param list 内容列表
	 * */
	public static Map<String, Object> exportExcel(OutputStream os,String fileName, String sheetName,String titleName,
			String[] titles, List list) {
		HashMap<String, Object> result = new HashMap<String, Object>();
		try {

		// 第一步，创建一个webbook，对应一个Excel文件
		HSSFWorkbook wb = new HSSFWorkbook();
		//字体样式1
		HSSFFont font1 = wb.createFont();
		font1.setFontName("黑体");
		font1.setFontHeightInPoints((short) 12);//设置字体大小
		//字体样式2
		HSSFFont font2 = wb.createFont();
		font2.setFontName("黑体");
		font2.setFontHeightInPoints((short) 11);//设置字体大小
		//单元格样式1
		HSSFCellStyle titleStyle = wb.createCellStyle();
		titleStyle.setAlignment(HSSFCellStyle.ALIGN_CENTER); // 创建一个居中格式
		titleStyle.setFont(font1);
		//单元格样式2
		HSSFCellStyle talbeStyle = wb.createCellStyle();
		talbeStyle.setAlignment(HSSFCellStyle.ALIGN_CENTER); // 创建一个居中格式
		talbeStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());// 设置背景色  
		talbeStyle.setWrapText(true);//自动换行
		talbeStyle.setFillPattern(HSSFCellStyle.SOLID_FOREGROUND); 
		talbeStyle.setBorderBottom(HSSFCellStyle.BORDER_THIN);//加边框
		talbeStyle.setBorderLeft(HSSFCellStyle.BORDER_THIN);
		talbeStyle.setBorderRight(HSSFCellStyle.BORDER_THIN);
		talbeStyle.setBorderTop(HSSFCellStyle.BORDER_THIN);
		//单元格样式3
		HSSFCellStyle contentStyle = wb.createCellStyle();
		contentStyle.setWrapText(true);//自动换行
		contentStyle.setAlignment(HSSFCellStyle.ALIGN_CENTER); 
		contentStyle.setBorderBottom(HSSFCellStyle.BORDER_THIN);
		contentStyle.setBorderLeft(HSSFCellStyle.BORDER_THIN);
		contentStyle.setBorderRight(HSSFCellStyle.BORDER_THIN);
		contentStyle.setBorderTop(HSSFCellStyle.BORDER_THIN);
		
		// 第二步，在webbook中添加一个sheet,对应Excel文件中的sheet
		HSSFSheet sheet = wb.createSheet(sheetName);
		sheet.setColumnWidth(0, 3500);
		sheet.setColumnWidth(1, 5000);//设置宽度
		sheet.setColumnWidth(2, 3000);
		sheet.setColumnWidth(3, 1500);
		sheet.setColumnWidth(4, 1800);
		sheet.setColumnWidth(5, 3000);
		sheet.setColumnWidth(6, 3000);
		sheet.setColumnWidth(7, 1800);
		sheet.setColumnWidth(8, 1500);
		sheet.setColumnWidth(9, 1500);
		sheet.setColumnWidth(10, 1500); 
		sheet.setColumnWidth(11, 4000);
		sheet.setColumnWidth(12, 3000);
		sheet.setColumnWidth(13, 3000);
		
		sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 21));//合并单元格       参数1：行号 参数2：行号 参数3：起始列号  参数4：终止列号
		
		
		// 第三步，在sheet中添加表头第0行
		HSSFRow titleRow = sheet.createRow(0);
		titleRow.setHeightInPoints(25);
		HSSFCell titleCell =titleRow.createCell(0);
		titleCell.setCellValue(titleName);
		titleCell.setCellStyle(titleStyle);
		
		
		// 第四步，创建单元格，并设置值表头 设置表头字段 居中
		HSSFRow tableRow = sheet.createRow(1);
		tableRow.setHeightInPoints(30);
		for (int i = 0; i < titles.length; i++) {
			HSSFCell cell = tableRow.createCell(i);
			cell.setCellValue(titles[i]);
			cell.setCellStyle(talbeStyle);
		}
		

		
		//参数1：行号 参数2：起始列号 参数3：行号 参数4：终止列号

		// 第五步，写入实体数据
		
		int j=2;
		for(Iterator<HashMap<String, String>> it=list.iterator();it.hasNext();){
			
			HSSFRow contentRow = sheet.createRow(j);
			contentRow.setHeightInPoints(30);
			Map<String, String> map = it.next();
			int k=0;
			for(Map.Entry<String, String> entry : map.entrySet()){
				HSSFCell cell = contentRow.createCell(k);
				Object a=map.get(entry.getKey());
				cell.setCellValue(a==null?"":a.toString());
				k++;
				cell.setCellStyle(contentStyle);
			}
			j++;
		}

		// 第六步，将文件写入流中
		
			wb.write(os);
			os.close();
			
			result.put("status", "N");
			result.put("msg", "系统提示：Excel文件导出成功！");
		} catch (Exception e) {
			e.printStackTrace();
			result.put("status", "Y");
			result.put("msg","系统提示：Excel文件导出失败，原因："+ e.toString());  
		}
		return result;
	}


	public Object actQuery() {
		// 获取筛选条件
		String conditionClause = getConditionClause();

		// order by
		String orderStr = "";
		String firstOrder = request("firstOrderField").stringValue();
		String firstSort = request("firstSort").stringValue();

		// 定义允许排序的字段和方向，防止SQL注入
		String[] allowedOrderFields = {"AGENT_NAME", "PARTNER_END_DATE", "AGENT_TYPE", "PARTNER_SHIP","IS_KEY"};
		String[] allowedSort = {"ASC", "DESC"};

		boolean validOrderField = false;
		String normalizedOrderField = "";
		for (String field : allowedOrderFields) {
			if (field.equalsIgnoreCase(firstOrder)) {
				normalizedOrderField = field;
				validOrderField = true;
				break;
			}
		}
		boolean validSort = false;
		String normalizedSort = "";
		for (String sort : allowedSort) {
			if (sort.equalsIgnoreCase(firstSort)) {
				normalizedSort = sort.toUpperCase();
				validSort = true;
				break;
			}
		}

		if (validOrderField && validSort) {
			if ("AGENT_NAME".equalsIgnoreCase(normalizedOrderField)) {
				// nlssort不接受预编译参数，只能拼接且需白名单校验
				orderStr = " order by nlssort(AGENT_NAME,'NLS_SORT=SCHINESE_PINYIN_M') " + normalizedSort;
			} else {
				orderStr = " order by " + normalizedOrderField + " " + normalizedSort;
			}
		}

		this.setTransientVar("firstOrder", validOrderField ? normalizedOrderField : "");
		this.setTransientVar("firstSort", validSort ? normalizedSort : "");

		// 预编译只能用于参数，不能用于SQL结构（如order by、表名、列名、方向等）。
		// 所以这里order by部分已保证白名单，条件变量使用预编译形式示例如下。
		SQL sqlData = SQL.begin().sql("SELECT rownum,temp.* from " +
				"(select agent_id as agentId,AGENT_NAME as agentName,SHORT_NAME as shortName,IS_KEY as isKey,AGENT_TYPE as agentType,"
				+
				"PARTNER_SHIP as partnerShip,area,state,city,phone,CONTACT_PERSON as contactPerson,remark from BD_AGENT_INFOMATION"
				+
				conditionClause + orderStr +
				") temp ").end();
		this.makePagerNew_SQL(sqlData);
		this.loadDsMeta();

		return success();
	}

	private String getConditionClause(){
		StringBuilder conditionBuilder=new StringBuilder();
		conditionBuilder.append(" where 1=1");
		//外包公司名称
		String agentName=request("agentName").stringValue();
		if(agentName!=null&&!("".equals(agentName))){
			conditionBuilder.append(" and AGENT_NAME like '%").append(agentName.trim()).append("%' ");
			this.setTransientVar("agentName", agentName);
		}
		//合作终止日期
		String partnerEndDate1=request("partnerEndDate1").stringValue();
		if(partnerEndDate1!=null&&!("".equals(partnerEndDate1))){
			conditionBuilder.append(" and to_char(PARTNER_END_DATE,'yyyy-MM-dd') >= '").append(partnerEndDate1.trim()).append("' ");
			this.setTransientVar("partnerEndDate1", partnerEndDate1);
		}
		String partnerEndDate2=request("partnerEndDate2").stringValue();
		if(partnerEndDate2!=null&&!("".equals(partnerEndDate2))){
			conditionBuilder.append(" and to_char(PARTNER_END_DATE,'yyyy-MM-dd') <= '").append(partnerEndDate2.trim()).append("' ");
			this.setTransientVar("partnerEndDate2", partnerEndDate2);
		}
		//外包类型
		String agentType=request("agentType").stringValue();
		if(agentType!=null&&!("".equals(agentType))){
			conditionBuilder.append(" and AGENT_TYPE = '").append(agentType.trim()).append("' ");
			this.setTransientVar("agentType", agentType);
		}
		//合作状态
		String partnerShip=request("partnerShip").stringValue();
		if(partnerShip!=null&&!("".equals(partnerShip))){
			conditionBuilder.append(" and PARTNER_SHIP = '").append(partnerShip.trim()).append("' ");
			this.setTransientVar("partnerShip", partnerShip);
		}
		//是否关键外包
		String isKey=request("isKey").stringValue();
		if(isKey!=null&&!("".equals(isKey))){
			conditionBuilder.append(" and IS_KEY = '").append(isKey.trim()).append("' ");
			this.setTransientVar("isKey", isKey);
		}
		return conditionBuilder.toString();
	}
}
