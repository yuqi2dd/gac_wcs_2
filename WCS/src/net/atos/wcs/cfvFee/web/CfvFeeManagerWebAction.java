package net.atos.wcs.cfvFee.web;

import java.util.List;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.ParseException;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;

import javax.servlet.http.HttpServletResponse;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFFont;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.hssf.util.CellRangeAddress;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.hibernate.HibernateException;
import org.hibernate.Session;

import net.atos.wcs.app.operation.service.TrackHandler;
import net.atos.wcs.cfvFee.service.CfvFeeManagerHander;
import net.atos.wcs.entity.appinfo.AppRoute;
import net.atos.wcs.entity.appinfo.UserSign;
import net.atos.wcs.entity.cfvFee.CfvFee;
import net.atos.wcs.entity.cfvFee.CfvFeeApply;
import net.atos.wcs.entity.proc.WfProcInst;
import net.atos.wcs.proc.service.ProcessRuntimeService;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.web.DaoWebAction;
import workbench.utils.DateUtils;
import workbench.utils.StringUtils;

@SuppressWarnings({"deprecation","rawtypes","unchecked"})
public class CfvFeeManagerWebAction extends DaoWebAction{
	

	/**
	 * 主管查看费用情况
	 * **/
	public Object actMonitorCfvFee(){
		
		String feeDate1 = request("feeDate1").stringValue();
		String feeDate2 = request("feeDate2").stringValue();
		String searchUserId = request("searchUserId").stringValue()==null?"":request("searchUserId").stringValue().trim();
		
		
		//高级实地协调员查看自己名下的cfv，经理查看所有的cfv
				String positionId = this.getPositionId();
				SQL userListsql =  TrackHandler.getInstance().getTrackUsers(positionId);
				List userList =JdbcTemplateEx.getInstance().find(userListsql);
				String userIds="";
				if(userList!=null&&userList.size()>0){
					for (Iterator it=userList.iterator();it.hasNext();) {
						Map poi = (Map)it.next();
						// 'user1','user2','user3' ... 
						userIds=userIds+"'"+(String) poi.get("user_id")+"'";
						if(it.hasNext()){
							userIds=userIds+",";
						}
					}
				}
			//	String searchUserId = request("searchUserId").stringValue();//查询用户
				
		
		
		StringBuilder sqlBuilder=new StringBuilder(
						"select ar.user_id," +
						"       to_char(ar.create_date,'yyyy-mm-dd') as create_date," +
						"       count(1) as  count ," +
						"      sum(nvl(ar.distance,0))/1000 as  sum_distance ," +
						"      (nvl(sum(acf.parking_fee),0)+nvl(sum(acf.toll_fee),0)+nvl(sum(acf.refueling_fee),0)+nvl(sum(acf.hotel_fee),0)+nvl(sum(acf.other_fee),0)) as sum_amt " +
						"from APP_ROUTE ar left join APP_CFV_FEE acf  on  acf.route_id = ar.id " +
						"where 1=1 ");
		if(searchUserId!=null&&!"".equals(searchUserId)){
			sqlBuilder.append("and ar.user_id='").append(searchUserId+"' ");
		}
		if(!userIds.equals("")){
			sqlBuilder.append("and ar.user_id in (").append(userIds+") ");
			this.setTransientVar("userList", userList);
		}
		else{
			this.setTransientVar("userList", userList);
		}
		if(feeDate1!=null&&!"".equals(feeDate1)){
			sqlBuilder.append("and ar.create_date>=").append("to_date('"+feeDate1+"','yyyy-mm-dd') ");
		}
		if(feeDate2!=null&&!"".equals(feeDate2)){
			sqlBuilder.append("and ar.create_date<=").append("to_date('"+feeDate2+"','yyyy-mm-dd') ");
		}
		sqlBuilder.append(" group by user_id,to_char(ar.create_date,'yyyy-mm-dd')");
		SQL sql = SQL.begin().sql(sqlBuilder.toString()).end();
		this.makePagerNew_SQL(sql);
		this.setTransientVar("feeDate1", feeDate1);
		this.setTransientVar("feeDate2", feeDate2);
		this.setTransientVar("searchUserId", searchUserId);
		return success();
	}
	
	/**
	 * cfv查看费用列表
	 * **/
	@Override
	public Object actQuery(){
		String userId=this.getUserId();
		String feeDate1 = request("feeDate1").stringValue();//合同号
		String feeDate2 = request("feeDate2").stringValue();//任务ID
		String curentDt = DateUtils.getBusinessDate("yyyy-MM-dd", DateUtils.CASE_TYPE_ONE);
		
		SQL sql = getCfvFeeListSql(userId,feeDate1,feeDate2);
		this.makePagerNew_SQL(sql);
		this.setTransientVar("feeDate1",feeDate1);
		this.setTransientVar("feeDate2",feeDate2);
		this.setTransientVar("currentDt", curentDt);
		return success();
	}
	
	public Object actPreApprove(){
		String procId = request("procInstId").stringValue();
		WfProcInst procInst = (WfProcInst)HibernateTemplateEx.getInstance().get(WfProcInst.class, procId);
		this.setTransientVar("procInst", procInst);
		CfvFeeApply apply  = CfvFeeManagerHander.getInstance().getApplyByProcId(procId);
		this.setTransientVar("apply", apply);
		if(apply!= null){
			AppRoute r = (AppRoute) HibernateTemplateEx.getInstance().get(AppRoute.class, apply.getRouteId());
			this.setTransientVar("feeDate", r.getCreateDate());
		}
		List<?> traceList = ProcessRuntimeService.getInstance().getTraceListByProcInstId(procId);
		this.setTransientVar("traceList", traceList);
		return finish();
	}
	public Object actApprove(){
		String procInstId = request("procInstId").stringValue();
		String currUserId = this.getUserId();
		String comments = request("ApprovalMemo").stringValue();
		
		CfvFeeManagerHander.getInstance().approve(procInstId, currUserId, comments);
		this.setTransientVar("redirect","/base/wf/procinstlist.jsp?objectName=ProcessInst&objectEvent=Query");
		return finish();
	}
	public Object actReject(){
		final String procInstId = request("procInstId").stringValue();
		final String currUser = this.getUserId();
		final String comments = request("ApprovalMemo").stringValue();
		ProcessRuntimeService.getInstance().reject(procInstId, currUser, comments);
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			
			public Object doInHibernate(Session session) throws HibernateException {
				ProcessRuntimeService.getInstance().reject(procInstId, currUser, comments);
				CfvFeeApply apply  = CfvFeeManagerHander.getInstance().getApplyByProcId(procInstId);
				apply.setState("R");
				HibernateTemplateEx.getInstance().update(apply);
				return null;
			}
		});
		this.setTransientVar("redirect","/base/wf/procinstlist.jsp?objectName=ProcessInst&objectEvent=Query");
		return finish();
	}
	/**
	 * 补登费用
	 * */
	public Object actPreFillCfvFee(){
		
		String  routeId=request("routeId").stringValue();
		SQL sql = SQL.begin().sql("select id from app_cfv_fee where route_id='"+routeId+"'").end();
		Map idMap = JdbcTemplateEx.getInstance().findFirst(sql);
		if(idMap!=null){
			String feeId = (String) idMap.get("id");
			CfvFee  cfvFee=(CfvFee)HibernateTemplateEx.getInstance().get(CfvFee.class, feeId);
			this.setTransientVar("cfvFee",cfvFee);
		}
		AppRoute appRoute=(AppRoute)HibernateTemplateEx.getInstance().get(AppRoute.class, routeId);
		
		if(appRoute.getStartSignId()!=null&!"".equals(appRoute.getStartSignId())){
			UserSign startusersign=(UserSign)HibernateTemplateEx.getInstance().get(UserSign.class, appRoute.getStartSignId());
			this.setTransientVar("startAddress", startusersign.getSignAddress());
		}
		if(appRoute.getEndSignId()!=null&!"".equals(appRoute.getEndSignId())){
			UserSign endusersign=(UserSign)HibernateTemplateEx.getInstance().get(UserSign.class, appRoute.getEndSignId());
			this.setTransientVar("endAddress", endusersign.getSignAddress());
		}
		
		this.setTransientVar("appRoute",appRoute);
		return success();
	}
	/**
	 * 补登费用
	 * @throws ParseException 
	 * */
	public Object actFillCfvFee() throws ParseException{
		CfvFee cfvFee;
		String  feeId=request("feeId").stringValue();
		String  routeId=request("routeId").stringValue();
		//费用
		String parkingFee=request("parkingFee").stringValue()==null?null:request("parkingFee").stringValue().trim();
		String tollFee=request("tollFee").stringValue()==null?null:request("tollFee").stringValue().trim();
		String hotelFee=request("hotelFee").stringValue()==null?null:request("hotelFee").stringValue().trim();
		String refuelingFee=request("refuelingFee").stringValue()==null?null:request("refuelingFee").stringValue().trim();
		String otherFee=request("otherFee").stringValue()==null?null:request("otherFee").stringValue().trim();
		
		String feeDemo=request("feeDemo").stringValue();
		Timestamp createTime=DateUtils.getBusinessTimestamp("0001");
		if(!(feeId==null||"".equals(feeId))){
			cfvFee=(CfvFee)HibernateTemplateEx.getInstance().get(CfvFee.class, feeId);
		}
		else{
			cfvFee= new CfvFee();
			cfvFee.setRouteId(routeId);
		}
		
		cfvFee.setCreateDatetime(createTime);
		cfvFee.setCreateUserId(this.getUserId());
	//	cfvFee.setCreatePositionId(this.getPositionId());
		if(!(parkingFee==null||"".equals(parkingFee))){
			cfvFee.setParkingFee(new BigDecimal(parkingFee));
		}
		if(!(tollFee==null||"".equals(tollFee))){
			cfvFee.setTollFee(new BigDecimal(tollFee));
		}
		if(!(hotelFee==null||"".equals(hotelFee))){
			cfvFee.setHotelFee(new BigDecimal(hotelFee));
		}
		if(!(refuelingFee==null||"".equals(refuelingFee))){
			cfvFee.setRefuelingFee(new BigDecimal(refuelingFee));
		}
		if(!(otherFee==null||"".equals(otherFee))){
			cfvFee.setOtherFee(new BigDecimal(otherFee));
		}
		cfvFee.setFeeDemo(feeDemo);
		
		HibernateTemplateEx.getInstance().save(cfvFee);
		HibernateTemplateEx.getInstance().flush();
		
		this.setTransientVar("type","saved");
		return success();
	}

	private int getWeekDayBegin(int year,int month,int week){
		
		Calendar calendar = Calendar.getInstance(Locale.CHINA);
		calendar.setFirstDayOfWeek(Calendar.MONDAY);
		calendar.set(Calendar.YEAR, year);
		calendar.set(Calendar.MONTH, month-1);
		calendar.set(Calendar.WEEK_OF_MONTH, week);
		calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
		if(calendar.get(Calendar.WEEK_OF_MONTH) == week){
			return calendar.get(Calendar.DAY_OF_MONTH);
		}else{
			return calendar.getActualMinimum(Calendar.DAY_OF_MONTH);
		}
		
	}

	private int getWeekDayEnd(int year,int month,int week){
		
		Calendar calendar = Calendar.getInstance(Locale.CHINA);
		calendar.setFirstDayOfWeek(Calendar.MONDAY);
		calendar.set(Calendar.YEAR, year);
		calendar.set(Calendar.MONTH, month-1);
		calendar.set(Calendar.WEEK_OF_MONTH, week);
		calendar.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY);
		 
		if(calendar.get(Calendar.WEEK_OF_MONTH) == week){
			return calendar.get(Calendar.DAY_OF_MONTH);
		}else{
			calendar.add(Calendar.MONTH, -1);
			return calendar.getActualMaximum(Calendar.DAY_OF_MONTH);
		}
		
	}
	
	private String getDateString(int year,int month,int day){
		Calendar calendar = Calendar.getInstance(Locale.CHINA);
		calendar.set(Calendar.YEAR, year);
		calendar.set(Calendar.MONTH, month-1);
		calendar.set(Calendar.DAY_OF_MONTH, day);
		return DateUtils.format(calendar.getTime(), "yyyy-MM-dd");
	}
	/**
	 * 费用清单导出
	 * @throws Exception 
	 * */
	public Object actExportFeeList() throws Exception{
		
		String feeMoth=request("feeMoth").stringValue();//查询条件-费用日期
		String userId=this.getUserId();
		String flag=request("flag").stringValue(); // 导出的类型
		String isManager = request("isManager").stringValue();
 		if("Y".equals(isManager)){
			userId =  request("searchUserId").stringValue()==null?"":request("searchUserId").stringValue().trim();
		}
		if(!StringUtils.isNullOrEmpty(feeMoth)){
			String[]s = feeMoth.split("-");
			if(s!=null&&s.length==2){
				OutputStream outputStream = null;
				try {
					HSSFWorkbook wb = new HSSFWorkbook();
					int year = Integer.parseInt(s[0]);
					int month = Integer.parseInt(s[1]);
					Map sumMap = new HashMap();
					for(int i = 1;i<=6;i++){
						int begin = getWeekDayBegin(year,month,i);
						int end = getWeekDayEnd(year,month,i);
						if(end - begin >7){
							continue;
						}
						writeExcelWeek(wb,begin,end,year,month,i,sumMap,userId,isManager,flag);
					}
					
					writeExcelSum(wb,sumMap,year,month,isManager);
					
					String fileNameEx = "";
					if ("O".equals(flag)) {
						fileNameEx = "自有车_";
					} else if ("R".equals(flag)) {
						fileNameEx = "租车_";
					}
					
					String fileName = fileNameEx + userId+"_"+ feeMoth + ".xls";
					// 定义输出流，以便打开保存对话框______________________begin
					HttpServletResponse response = this.getResponse();
					outputStream = response.getOutputStream();// 取得输出流
					response.reset();// 清空输出流
					this.setHeader("Content-disposition", "attachment; filename="+ new String(fileName.getBytes("GB2312"), "ISO8859-1"));// 设定输出文件头
					this.setContentType("application/msexcel;charset=GBK");// 定义输出类型
					// 定义输出流，以便打开保存对话框_______________________end
					// 第六步，将文件写入流中
					
					wb.write(outputStream);
					
					
				} catch (Exception e) {
					logger.error(e);
					throw e;
				}finally{
					if(outputStream!=null){
						outputStream.close();
					}
				}
			}
		}
		return success();
	}
	private static Map monthMap = null;
	private void initMonth(){
		monthMap = new HashMap();
		monthMap.put(1,"Jan");
		monthMap.put(2,"Feb");
		monthMap.put(3,"Mar");
		monthMap.put(4,"Apr");
		monthMap.put(5,"May");
		monthMap.put(6,"Jun");
		monthMap.put(7,"Jul");
		monthMap.put(8,"Aug");
		monthMap.put(9,"Sep");
		monthMap.put(10,"Oct");
		monthMap.put(11,"Nov");
		monthMap.put(12,"Dec");
	}
	
	private void writeExcelSum(HSSFWorkbook wb, Map sumMap, int year, int month,String isManager) {
		
		if(monthMap== null){
			initMonth();
		}
		String titleName1 = "Reimbursement summary of gas fee,toll and parking fee in "+monthMap.get(month)+".\r\n"+month+"月汽油费，停车费和高速公路费报销概要。";
		String[] titles1={"Date日期","Item项目","Working Mileage 因工公里数","Actual total fee   实际使用费用","comment\r\n备注"};
		Calendar calendar = Calendar.getInstance(Locale.CHINA);
		calendar.set(Calendar.YEAR, year);
		calendar.set(Calendar.MONTH, month-1);
		int d = calendar.getActualMaximum(Calendar.DAY_OF_MONTH);
		String dateString = year+"."+month+".1--"+year+"."+month+"."+d;
		HSSFSheet sheet = wb.createSheet("报销小结");
		sheet.setColumnWidth(0, 3200);//设置宽度
		sheet.setColumnWidth(1, 3800);
		sheet.setColumnWidth(2, 3800);
		sheet.setColumnWidth(3, 3800);
		sheet.setColumnWidth(4, 3800);
		sheet.setColumnWidth(5, 4200);
		sheet.addMergedRegion(new CellRangeAddress(0, 0, 0,4));//合并单元格       参数1：行号 参数2：行号 参数3：起始列号  参数4：终止列号
		sheet.addMergedRegion(new CellRangeAddress(5, 5, 0, 4));//合并单元格       参数1：行号 参数2：行号 参数3：起始列号  参数4：终止列号
		HSSFFont font1 = wb.createFont();
		//font1.setFontName("黑体");
		font1.setFontHeightInPoints((short) 14);//设置字体大小
		HSSFFont font2 = wb.createFont();
		//font1.setFontName("黑体");
		font1.setFontHeightInPoints((short) 13);//设置字体大小
		HSSFFont font3 = wb.createFont();
		font3.setColor(HSSFFont.COLOR_RED);
		
		  
		//单元格样式1
		HSSFCellStyle titleStyle = wb.createCellStyle();
		//titleStyle.setAlignment(HSSFCellStyle.ALIGN_CENTER); // 创建一个居中格式
		titleStyle.setWrapText(true);
		titleStyle.setFont(font1);
		//单元格样式2
		HSSFCellStyle talbeStyle = wb.createCellStyle();
		talbeStyle.setAlignment(HSSFCellStyle.ALIGN_CENTER); // 创建一个居中格式
		talbeStyle.setFillForegroundColor(IndexedColors.WHITE.getIndex());// 设置背景色  
		talbeStyle.setWrapText(true);//自动换行
		talbeStyle.setFillPattern(HSSFCellStyle.SOLID_FOREGROUND); 
		talbeStyle.setBorderBottom(HSSFCellStyle.BORDER_THIN);//加边框
		talbeStyle.setBorderLeft(HSSFCellStyle.BORDER_THIN);
		talbeStyle.setBorderRight(HSSFCellStyle.BORDER_THIN);
		talbeStyle.setBorderTop(HSSFCellStyle.BORDER_THIN);
		talbeStyle.setFont(font2);
		//单元格样式3
		HSSFCellStyle contentStyle = wb.createCellStyle();
		contentStyle.setWrapText(true);//自动换行
		contentStyle.setAlignment(HSSFCellStyle.ALIGN_CENTER); 
		contentStyle.setBorderBottom(HSSFCellStyle.BORDER_THIN);
		contentStyle.setBorderLeft(HSSFCellStyle.BORDER_THIN);
		contentStyle.setBorderRight(HSSFCellStyle.BORDER_THIN);
		contentStyle.setBorderTop(HSSFCellStyle.BORDER_THIN);
		contentStyle.setFont(font2);
		//单元格样式3
		HSSFCellStyle contentStyle2 = wb.createCellStyle();
		contentStyle2.setWrapText(true);//自动换行
		contentStyle2.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());// 设置背景色  
		contentStyle2.setAlignment(HSSFCellStyle.ALIGN_CENTER); 
		contentStyle2.setBorderBottom(HSSFCellStyle.BORDER_THIN);
		contentStyle2.setBorderLeft(HSSFCellStyle.BORDER_THIN);
		contentStyle2.setBorderRight(HSSFCellStyle.BORDER_THIN);
		contentStyle2.setBorderTop(HSSFCellStyle.BORDER_THIN);
		contentStyle2.setFont(font2);
		
		//汇总日期样式
		HSSFCellStyle dateStyle = wb.createCellStyle();
		dateStyle.setWrapText(true);//自动换行
		dateStyle.setAlignment(HSSFCellStyle.ALIGN_CENTER);
		dateStyle.setVerticalAlignment(HSSFCellStyle.VERTICAL_CENTER); 
		dateStyle.setBorderBottom(HSSFCellStyle.BORDER_THIN);
		dateStyle.setBorderLeft(HSSFCellStyle.BORDER_THIN);
		dateStyle.setBorderRight(HSSFCellStyle.BORDER_THIN);
		dateStyle.setLeftBorderColor(HSSFColor.BLACK.index);
		dateStyle.setBorderTop(HSSFCellStyle.BORDER_THIN);
		dateStyle.setFont(font2);

		HSSFCellStyle dateStyleRed = wb.createCellStyle();
		dateStyleRed.cloneStyleFrom(dateStyle);
		dateStyleRed.setFont(font3);
		
		// 标题样式
		HSSFCellStyle titleStyle2 = wb.createCellStyle();
		titleStyle2.setWrapText(true);//自动换行
		titleStyle2.setAlignment(HSSFCellStyle.ALIGN_CENTER);
		titleStyle2.setVerticalAlignment(HSSFCellStyle.VERTICAL_CENTER); 
		titleStyle2.setFont(font2);
		//汇总表头  第一行
		HSSFRow titleRow = sheet.createRow(0);
		titleRow.setHeightInPoints(40);
		HSSFCell titleCell =titleRow.createCell(0);
		titleCell.setCellValue(titleName1);
		titleCell.setCellStyle(titleStyle2);
		//汇总列  第二行
		HSSFRow tableRow = sheet.createRow(1);
		tableRow.setHeightInPoints(70);
		for (int i = 0; i < titles1.length; i++) {
			HSSFCell cell = tableRow.createCell(i);
			cell.setCellValue(titles1[i]);
			cell.setCellStyle(dateStyle);
		}
				
		//明细表头 第六行
		HSSFRow titleRow1 = sheet.createRow(5);
		titleRow1.setHeightInPoints(25);
		HSSFCell titleCell1 =titleRow1.createCell(0);
		titleCell1.setCellValue("More detail明细:");
		titleCell1.setCellStyle(titleStyle);
		//明细列  第七行
		String[] titles2={"","Gas charge 汽油费","Parking fee停车费","toll路桥费","Total总计"};
		HSSFRow tableRow1 = sheet.createRow(6);
		tableRow1.setHeightInPoints(30);
		for (int i = 0; i < titles2.length; i++) {
			HSSFCell cell = tableRow1.createCell(i);
			cell.setCellValue(titles2[i]);
			cell.setCellStyle(talbeStyle);
		}
		int i = 7;
		double gassSumFee = 0;
		double parkSumFee = 0;
		double tollSumFee = 0;
		double totalSumFee = 0;
		double otherTotal = 0;
		double distanceSum = 0; 
		//明细详情
		for (Object o : sumMap.keySet()) {
			int week = (Integer) o;
			HSSFRow detail = sheet.createRow(i);
			Map feeSum = (Map) sumMap.get(week);
			HSSFCell weekCell = detail.createCell(0);
			weekCell.setCellValue("第"+week+"周");
			weekCell.setCellStyle(contentStyle);
			double gassFee = feeSum == null||feeSum.get("sum(nvl(acf.refueling_fee,0))")==null?0:((BigDecimal) feeSum.get("sum(nvl(acf.refueling_fee,0))")).doubleValue();
			HSSFCell gassFeeCell = detail.createCell(1);
			gassFeeCell.setCellValue(gassFee);
			gassFeeCell.setCellStyle(contentStyle);
			gassSumFee = gassSumFee+gassFee;
			double parkFee = feeSum == null||feeSum.get("sum(nvl(acf.parking_fee,0))")==null?0:((BigDecimal) feeSum.get("sum(nvl(acf.parking_fee,0))")).doubleValue();
			HSSFCell parkFeeCell = detail.createCell(2);
			parkFeeCell.setCellStyle(contentStyle);
			parkFeeCell.setCellValue(parkFee);
			parkSumFee =parkSumFee +parkFee;
			
			double tollFee = feeSum == null||feeSum.get("sum(nvl(acf.toll_fee,0))")==null?0:((BigDecimal) feeSum.get("sum(nvl(acf.toll_fee,0))")).doubleValue();
			HSSFCell tollFeeCell = detail.createCell(3);
			tollFeeCell.setCellValue(tollFee);
			tollFeeCell.setCellStyle(contentStyle);
			tollSumFee = tollSumFee +tollFee;
			double totalFee = parkFee + tollFee +gassFee;
			HSSFCell totalFeeCell = detail.createCell(4);
			totalFeeCell.setCellValue(totalFee);
			totalFeeCell.setCellStyle(contentStyle2);
			totalSumFee = totalSumFee + totalFee;
			double distance = feeSum == null||feeSum.get("distance")==null?0:((BigDecimal)feeSum.get("distance")).doubleValue();
			distanceSum = distanceSum + distance;
			i++;
		}
		otherTotal = tollSumFee + parkSumFee;
		
		//公里数油费汇总 第三行
		HSSFRow miles = sheet.createRow(2);
		miles.setHeightInPoints(60);
		
		HSSFCell milesDateCell = miles.createCell(0);
		milesDateCell.setCellValue(dateString);
		milesDateCell.setCellStyle(dateStyle);
		HSSFCell milesItemCell = miles.createCell(1);
		milesItemCell.setCellValue("Gas charge\r\n汽油费");
		milesItemCell.setCellStyle(dateStyle);
		HSSFCell milesNumberCell = miles.createCell(2);
		milesNumberCell.setCellValue(distanceSum);
		milesNumberCell.setCellStyle(dateStyle);
//		HSSFCell  milesPerCell = miles.createCell(3);
//		milesPerCell.setCellValue(0.9);
//		milesPerCell.setCellStyle(dateStyle);
//		HSSFCell milesTotalCell = miles.createCell(4);
//		milesTotalCell.setCellValue("￥"+distanceSum*0.9);
//		milesTotalCell.setCellStyle(dateStyle);
		HSSFCell milesActualCell = miles.createCell(3);
		milesActualCell.setCellValue("￥"+gassSumFee);
		if(gassSumFee > distanceSum*0.9){
			milesActualCell.setCellStyle(dateStyleRed);
		}else{
			milesActualCell.setCellStyle(dateStyle);
		}
		HSSFCell emptyCell = miles.createCell(4);
		emptyCell.setCellValue("");
		emptyCell.setCellStyle(dateStyle);

		
		//停车过路费汇总 第四行
		HSSFRow other = sheet.createRow(3);
		other.setHeightInPoints(60);
		
		HSSFCell otherDateCell = other.createCell(0);
		otherDateCell.setCellValue(dateString);
		otherDateCell.setCellStyle(dateStyle);
		HSSFCell otherItemCell = other.createCell(1);
		otherItemCell.setCellValue("Toll and Parking Fee\r\n路桥及停车费");
		otherItemCell.setCellStyle(dateStyle);
		HSSFCell otherNumberCell = other.createCell(2);
		otherNumberCell.setCellValue(distanceSum);
		otherNumberCell.setCellStyle(dateStyle);
//		HSSFCell otherPerCell = other.createCell(3);
//		otherPerCell.setCellValue("——");
//		otherPerCell.setCellStyle(dateStyle);
//		HSSFCell otherTotalCell = other.createCell(4);
//		otherTotalCell.setCellValue("——");
//		otherTotalCell.setCellStyle(dateStyle);
		HSSFCell otherActualCell = other.createCell(3);
		otherActualCell.setCellValue("￥"+otherTotal);
		sheet.addMergedRegion(new CellRangeAddress(2, 3, 0,0));//合并单元格       参数1：行号 参数2：行号 参数3：起始列号  参数4：终止列号
		sheet.addMergedRegion(new CellRangeAddress(2, 3, 2,2));//合并单元格       参数1：行号 参数2：行号 参数3：起始列号  参数4：终止列号
		otherActualCell.setCellStyle(dateStyle);
		emptyCell = other.createCell(4);
		emptyCell.setCellValue("");
		emptyCell.setCellStyle(dateStyle);

		//汇总 第五行
		HSSFRow total = sheet.createRow(4);
		total.setHeightInPoints(30);
		
		HSSFCell totalDateCell = total.createCell(0);
		totalDateCell.setCellValue("Total总计");
		totalDateCell.setCellStyle(dateStyle);
		HSSFCell totalItemCell = total.createCell(1);
		//totalItemCell.setCellValue("");
		totalItemCell.setCellStyle(dateStyle);
		HSSFCell totalNumberCell = total.createCell(2);
		//totalNumberCell.setCellValue(distanceSum);
		totalNumberCell.setCellStyle(dateStyle);
//		HSSFCell  totalPerCell = total.createCell(3);
//		//totalPerCell.setCellValue(0.9);
//		totalPerCell.setCellStyle(dateStyle);
//		HSSFCell totalTotalCell = total.createCell(4);
//		//totalTotalCell.setCellValue(distanceSum*0.9);
//		totalTotalCell.setCellStyle(dateStyle);
		HSSFCell totalActualCell = total.createCell(3);
		totalActualCell.setCellValue("￥"+totalSumFee);
		if(totalSumFee > distanceSum*1.3){
			totalActualCell.setCellStyle(dateStyleRed);
		}else{
			totalActualCell.setCellStyle(dateStyle);
		}
		emptyCell = total.createCell(4);
		emptyCell.setCellValue("");
		emptyCell.setCellStyle(dateStyle);
		
		//明细总计
		HSSFRow sum = sheet.createRow(i);
		HSSFCell sumCell = sum.createCell(0);
		sumCell.setCellValue("总计");
		sumCell.setCellStyle(contentStyle);
		HSSFCell gassFeeCell = sum.createCell(1);
		gassFeeCell.setCellValue(gassSumFee);
		gassFeeCell.setCellStyle(contentStyle2);
		HSSFCell parkFeeCell = sum.createCell(2);
		parkFeeCell.setCellValue(parkSumFee);
		parkFeeCell.setCellStyle(contentStyle2);
		HSSFCell tollFeeCell = sum.createCell(3);
		tollFeeCell.setCellValue(tollSumFee);
		tollFeeCell.setCellStyle(contentStyle2);
		HSSFCell totalFeeCell = sum.createCell(4);
		totalFeeCell.setCellValue(totalSumFee);
		totalFeeCell.setCellStyle(contentStyle2);
		i++;		
		i++;		
		HSSFRow note = sheet.createRow(i);
		HSSFCell noteCell = note.createCell(0);
		noteCell.setCellValue("Note: The total amount of attached invoice should be either equal to or larger than the actual amount. ");
		sheet.addMergedRegion(new CellRangeAddress(14, 14, 0,5));
		noteCell.setCellStyle(titleStyle2);
		i++;
		
		HSSFRow noteChinese = sheet.createRow(i);
		HSSFCell noteChineseCell = noteChinese.createCell(0);
		noteChineseCell.setCellValue("附上的发票金额总计只能等于或大于实际报销金额。");
		sheet.addMergedRegion(new CellRangeAddress(15, 15, 0,5));
		noteChineseCell.setCellStyle(titleStyle2);
		i++;
		
		HSSFRow signature = sheet.createRow(i);
		int j = 0;
		if(!"Y".equals(isManager)){
			HSSFCell userSignatureCell = signature.createCell(j);
			userSignatureCell.setCellValue("User Signature：");
			j+=2;
		}
		HSSFCell teamleaderSignatureCell = signature.createCell(j);
		teamleaderSignatureCell.setCellValue("Teamleader Signature:");
//		j+=2;
//		HSSFCell managerSignatureCell = signature.createCell(j);
//		managerSignatureCell.setCellValue("Manager Signature:");
		
		i++;
		
		HSSFRow signatureChinese = sheet.createRow(i);
		j = 0;

		if(!"Y".equals(isManager)){
			HSSFCell userSignatureChCell = signatureChinese.createCell(j);
			userSignatureChCell.setCellValue("申请人");
			j+=2;
		}
		HSSFCell teamleaderSignatureChCell = signatureChinese.createCell(j);
		teamleaderSignatureChCell.setCellValue("主管");
//		j+=2;
//		HSSFCell managerSignatureChCell = signatureChinese.createCell(j);
//		managerSignatureChCell.setCellValue("经理");
		i++;
	}

	private void writeExcelWeek(HSSFWorkbook wb,int begin,int end,int year,int month,int week,Map sumMap,String userId,String isManager, String flag) {
		//表头
		String feeDate1 = getDateString(year,month,begin);
		String feeDate2 = getDateString(year,month,end);
		
		String titleName = "每日费用记录单";
		String timeTitle = "日期："+month+"月"+begin+"日-"+month+"月"+end+"日                                                                                                      第"+week+"周";
		String[] titles={"费用日期","时间","客户名称",
						"出发地点","到达地点","行驶里程","停车费","过路费","加油费","备注"};
			
		String sheetName = month+ "月第"+week+"周";
		SQL sqlList = getExporteListSql(userId,feeDate1,feeDate2, flag);
		SQL sqlSum = getExporteSumSql(userId,feeDate1,feeDate2,flag);
		//内容
		List<Map<String,String>> feeList=JdbcTemplateEx.getInstance().find(sqlList);
		Map<String,Object> feeSum=JdbcTemplateEx.getInstance().findFirst(sqlSum);
		sumMap.put(week, feeSum);
		// 第一步，创建一个webbook，对应一个Excel文件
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
		
		//单元格样式2
		HSSFCellStyle totalStyle = wb.createCellStyle();
		totalStyle.setAlignment(HSSFCellStyle.ALIGN_CENTER); // 创建一个居中格式
		totalStyle.setFillPattern(HSSFCellStyle.SOLID_FOREGROUND); 
		totalStyle.setBorderBottom(HSSFCellStyle.BORDER_THIN);//加边框
		totalStyle.setBorderLeft(HSSFCellStyle.BORDER_THIN);
		totalStyle.setBorderRight(HSSFCellStyle.BORDER_THIN);
		totalStyle.setBorderTop(HSSFCellStyle.BORDER_THIN);
		totalStyle.setFont(font2);
		
		//单元格样式3
		HSSFCellStyle contentStyle = wb.createCellStyle();
		contentStyle.setWrapText(true);//自动换行
		contentStyle.setAlignment(HSSFCellStyle.ALIGN_CENTER); 
		contentStyle.setBorderBottom(HSSFCellStyle.BORDER_THIN);
		contentStyle.setBorderLeft(HSSFCellStyle.BORDER_THIN);
		contentStyle.setBorderRight(HSSFCellStyle.BORDER_THIN);
		contentStyle.setBorderTop(HSSFCellStyle.BORDER_THIN);
		//单元格样式4
		HSSFCellStyle sumStyle = wb.createCellStyle();
		//单元格样式5
		
		// 第二步，在webbook中添加一个sheet,对应Excel文件中的sheet
		HSSFSheet sheet = wb.createSheet(sheetName);
		//sheet.setColumnWidth(0, 700);//设置宽度
		sheet.setColumnWidth(0, 2600);//设置宽度
		sheet.setColumnWidth(1, 1500);
		sheet.setColumnWidth(2, 1800);
		sheet.setColumnWidth(3, 5300);
		sheet.setColumnWidth(4, 5300); 
		sheet.setColumnWidth(5, 1200);
		sheet.setColumnWidth(6, 1200);
		sheet.setColumnWidth(7, 1200);
		sheet.setColumnWidth(8, 1200);
		sheet.setColumnWidth(9, 4100);
		sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 9));//合并单元格       参数1：行号 参数2：行号 参数3：起始列号  参数4：终止列号
		sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, 3));//合并单元格       参数1：行号 参数2：行号 参数3：起始列号  参数4：终止列号
				
		// 第三步，在sheet中添加表头第0行
		HSSFRow titleRow = sheet.createRow(0);
		titleRow.setHeightInPoints(25);
		HSSFCell titleCell =titleRow.createCell(0);
		titleCell.setCellValue(titleName);
		titleCell.setCellStyle(titleStyle);
		HSSFRow timeTitleRow = sheet.createRow(1);
		HSSFCell timeTitleCell =timeTitleRow.createCell(0);
		timeTitleCell.setCellValue(timeTitle);
				
		// 第四步，创建单元格，并设置值表头 设置表头字段 居中
				
		HSSFRow tableRow = sheet.createRow(2);
		tableRow.setHeightInPoints(30);
		for (int i = 0; i < titles.length; i++) {
			HSSFCell cell = tableRow.createCell(i);
			cell.setCellValue(titles[i]);
			cell.setCellStyle(talbeStyle);
		}
		int index = 1;		
		//参数1：行号 参数2：起始列号 参数3：行号 参数4：终止列号
		// 第五步，写入实体数据
		int j=3;
		Object o = null;
		for(Iterator<Map<String, String>> it=feeList.iterator();it.hasNext();){
					
			HSSFRow contentRow = sheet.createRow(j);
		//	contentRow.setHeightInPoints(30);
			Map<String, String> map = it.next();
			
			int k=0;
			
			for(Map.Entry<String, String> entry : map.entrySet()){
				HSSFCell cell = contentRow.createCell(k);
				Object a=map.get(entry.getKey());
				if(k==6||k==7||k==8||k==5){
					if(a!=null){
						cell.setCellType(HSSFCell.CELL_TYPE_NUMERIC);
						cell.setCellValue(((BigDecimal) a).doubleValue());
					}
				}if(k == 1){
					if(o!=null&&o.equals(a)){
						
					}else{
						o = a;
						cell.setCellValue(a==null?"":a.toString());
					}
				}else{
					cell.setCellValue(a==null?"":a.toString());
				}
				k++;
				cell.setCellStyle(contentStyle);
			}
					
			j++;
			//在表格底部添加 统计汇总数据和页脚
					
			if(it.hasNext()==false){
				//汇总数据
				HSSFRow sumRow = sheet.createRow(j);
				sumRow.setHeightInPoints(30);
				for(int i=0;i < titles.length; i++){
					HSSFCell sumCell = sumRow.createCell(i);
					if(i==0){
						sumCell.setCellValue("汇总");
						sumCell.setCellStyle(totalStyle);
					}else if (i==5){
						sumCell.setCellValue(feeSum.get("distance")==null?"":feeSum.get("distance").toString());
					}else if (i==6){
						sumCell.setCellValue(feeSum.get("sum(nvl(acf.parking_fee,0))")==null?null:((BigDecimal) feeSum.get("sum(nvl(acf.parking_fee,0))")).doubleValue());
							
					}else if (i==7){
						sumCell.setCellValue(feeSum.get("sum(nvl(acf.toll_fee,0))")==null?null:((BigDecimal) feeSum.get("sum(nvl(acf.toll_fee,0))")).doubleValue());
					}else if (i==8){
						sumCell.setCellValue(feeSum.get("sum(nvl(acf.refueling_fee,0))")==null?null:((BigDecimal) feeSum.get("sum(nvl(acf.refueling_fee,0))")).doubleValue());
					}else{
						sumCell.setCellValue("");
					}
					sumCell.setCellStyle(contentStyle);
						
				}
						
						
				j++;
					
			}
				
		}
				//页脚
//		HSSFRow bottomRow = sheet.createRow(j);
//		bottomRow.setHeightInPoints(30);
//		HSSFCell bottomCell1 = bottomRow.createCell(0);
//		sheet.addMergedRegion(new CellRangeAddress(j, j, 0 , 9));
//		
//		bottomCell1.setCellValue(("Y".equals(isManager)?"":"User Siganture 申请人：                          ")+"Teamleader Siganture 主管：                          "+"Manager Siganture 经理：");
//		bottomCell1.setCellStyle(bottomStyle);		
				
	}
	/**
	 * 导出excel文件
	 * @param fileName 文件名 
	 * @param sheetName 页面名
	 * @param titles 表头字段名
	 * @param list 内容列表
	 * */
	public static Map exportExcel(OutputStream os,String fileName, String sheetName,String titleName,String timeTitle,
			String[] titles, List list,Map feeSum) {
		HashMap<String, Object> result = new HashMap<String, Object>();
		try {

			result.put("status", "N");
			result.put("msg", "系统提示：Excel文件导出成功！");
		} catch (Exception e) {
			e.printStackTrace();
			result.put("status", "Y");
			result.put("msg","系统提示：Excel文件导出失败，原因："+ e.toString());  
		}
		return result;
	}
	
	public static SQL getCfvFeeListSql(String userId,String feeDate1,String feeDate2){
		
		StringBuilder sqlBuilder=new StringBuilder(
				"select to_char(ar.create_date,'yyyy-mm-dd')  as create_date,          "+
						"       ccs.BUSINESS_PARTNER_NME,                                       "+
						"       ar.id as route_id,                                                 "+
						"       ccs.contract_no,                                                 "+
						"      	to_char(aus.sign_Date,'hh24:mi:ss') as start_date,                 "+
						"       to_char(aus2.sign_Date,'hh24:mi:ss') as end_date,               "+
						"       aus.sign_Address as start_address,                                               "+
						"       aus2.sign_Address as end_address,                                                 "+
						"       round(nvl(ar.distance,0)/1000,2) as distance,                                                   "+
						"       acf.id as fee_id,                                                   "+
						"       acf.parking_fee,                                                "+
						"       acf.toll_fee,                                                   "+
						"       acf.refueling_fee,                                              "+
						"       acf.hotel_fee,                                                  "+
						"       acf.other_fee,                                                  "+
						"       acf.fee_demo,                                                   "+
						"       to_char(acf.create_datetime,'yyyy-mm-dd hh24:mi:ss') as    create_datetime "+
						"  from app_route ar                                                    "+
						"  left join app_task_line atl                                          "+
						"    on atl.id = ar.task_line_id                                        "+
						"  left join APP_USER_SIGN aus                                          "+
						"    on aus.id = ar.start_sign_id                                      "+
						"  left join APP_USER_SIGN aus2                                          "+
						"    on aus2.id = ar.end_sign_id                                        "+
						"  left join app_cfv_fee acf                                            "+
						"    on acf.route_id = ar.id                                            "+
						"  left join cm_case_sum ccs                                            "+
						"    on ccs.case_id = atl.case_id                                       "+
						" where 1 = 1                                                           ");
		if(userId!=null&&!"".equals(userId)){
			sqlBuilder.append("and ar.user_Id='").append(userId+"' ");
		}
		if(feeDate1!=null&&!"".equals(feeDate1)){
			sqlBuilder.append("and to_date(to_char(ar.create_date,'yyyy-mm-dd'),'yyyy-mm-dd')>=").append("to_date('"+feeDate1+"','yyyy-mm-dd') ");
		}if(feeDate2!=null&&!"".equals(feeDate2)){
			sqlBuilder.append("and to_date(to_char(ar.create_date,'yyyy-mm-dd'),'yyyy-mm-dd')<=").append("to_date('"+feeDate2+"','yyyy-mm-dd') ");
		}
		SQL sql = SQL.begin().sql(sqlBuilder.toString()).end();
		return sql;
	}
	
	public static SQL getExporteListSql(String userId,String feeDate1,String feeDate2, String flag){
		
		StringBuilder sqlBuilder=new StringBuilder(
						"select to_char(ar.create_date,'yyyy-mm-dd')  as create_date,          "+
						"      	to_char(aus.sign_Date,'hh24:mi') as start_date,                 "+
						"       ccs.BUSINESS_PARTNER_NME,                                       "+
						"       aus.sign_Address as start_address,                                               "+
						"       aus2.sign_Address as end_address,                                                 "+
						"       round(nvl(ar.distance,0)/1000) as distance, "+
						"       acf.parking_fee,                                                "+
						"       acf.toll_fee,                                                   "+
						"       acf.refueling_fee,                                              "+
						"       acf.fee_demo                                                   "+
						"  from app_route ar                                                  "+
						"  left join app_cfv_fee acf                                            "+
						"    on acf.route_id = ar.id                                            "+
						"  left join app_task_line atl                                          "+
						"    on atl.id = ar.task_line_id                                        "+
						"  left join APP_USER_SIGN aus                                          "+
						"    on aus.id = ar.start_sign_id                                      "+
						"  left join APP_USER_SIGN aus2                                          "+
						"    on aus2.id = ar.end_sign_id                                        "+
						"  left join cm_case_sum ccs                                            "+
						"    on ccs.case_id = atl.case_id                                       "+
						" where 1 = 1                                                           ");
		if(userId!=null&&!"".equals(userId)){
			sqlBuilder.append("and ar.user_Id='").append(userId+"' ");
		}
		if(feeDate1!=null&&!"".equals(feeDate1)){
			sqlBuilder.append("and to_date(to_char(ar.create_date,'yyyy-mm-dd'),'yyyy-mm-dd')>=").append("to_date('"+feeDate1+"','yyyy-mm-dd') ");
		}if(feeDate2!=null&&!"".equals(feeDate2)){
			sqlBuilder.append("and to_date(to_char(ar.create_date,'yyyy-mm-dd'),'yyyy-mm-dd')<=").append("to_date('"+feeDate2+"','yyyy-mm-dd') ");
		}
		
		if (org.apache.commons.lang.StringUtils.isNotBlank(flag)) {
			sqlBuilder.append("and ar.flag = '" + flag + "'");
		}
		
		sqlBuilder.append(" order by aus.sign_Date asc");
		SQL sql = SQL.begin().sql(sqlBuilder.toString()).end();
		return sql;
	}
	public static SQL getExporteSumSql(String userId,String feeDate1,String feeDate2,String flag){
		
		StringBuilder sqlBuilder=new StringBuilder(
						"select ar.user_id,"+
						"       sum(round(nvl(ar.distance, 0) / 1000)) distance ,  "+
						"       sum(nvl(acf.parking_fee,0)),                                                "+
						"       sum(nvl(acf.toll_fee, 0)),                                                  "+
						"       sum(nvl(acf.refueling_fee,0))                                             "+
						"  from  app_route ar                                                    "+
						"  left join app_cfv_fee acf                                        "+
						"    on acf.route_id = ar.id                                            "+
						" where 1 = 1                                                           ");
		if(userId!=null&&!"".equals(userId)){
			sqlBuilder.append("and ar.user_Id='").append(userId+"' ");
		}
		if(feeDate1!=null&&!"".equals(feeDate1)){
			sqlBuilder.append("and to_date(to_char(ar.create_date,'yyyy-mm-dd'),'yyyy-mm-dd')>=").append("to_date('"+feeDate1+"','yyyy-mm-dd') ");
		}if(feeDate2!=null&&!"".equals(feeDate2)){
			sqlBuilder.append("and to_date(to_char(ar.create_date,'yyyy-mm-dd'),'yyyy-mm-dd')<=").append("to_date('"+feeDate2+"','yyyy-mm-dd') ");
		}
		
		if (org.apache.commons.lang.StringUtils.isNotBlank(flag)) {
			sqlBuilder.append(" and ar.flag = '" + flag + "'");
		} 
		
		
		sqlBuilder.append("group by  ar.user_id");
		SQL sql = SQL.begin().sql(sqlBuilder.toString()).end();
		return sql;
	}

}
