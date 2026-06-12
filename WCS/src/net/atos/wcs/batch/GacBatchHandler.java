package net.atos.wcs.batch;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.springframework.context.ApplicationContext;
import org.springframework.util.Assert;

import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.entities.generated.CutOver;
import workbench.utils.DateUtils;

public class GacBatchHandler implements GacBatchConstants{

	private Date currBatchDate = null, prevBatchDate = null;
	
	private static GacBatchHandler instance;

	public static GacBatchHandler getInstance() {
		if (instance == null) {
			instance = new GacBatchHandler();
		}
		return instance;
	}
	
	public GacBatchHandler(){
		this.currBatchDate = getWcsCutOver().getCurrDate();
		this.prevBatchDate = getWcsCutOver().getPreDate();
	}
	
	public boolean checkJobHasBeanRun(String taskName,Date bizDate){
		SQL sql = new SqlBuilder()
			.sql("select 1 from gac_data_task_log where task_name = ?", taskName)
			.sql(" and task_date=trunc(?,'DD')",bizDate)
			.end();
		List<?> list = JdbcTemplateEx.getInstance().find(sql);
		if (list == null || list.size() == 0) 
			return false;
		else
			return true;
	}
	
	public static Date queryCmsDate(ApplicationContext ctx) {
		return (Date) (queryCmsDateInfo(ctx).get(PROCESSING_DTE));
	}
	public static Map<?, ?> queryCmsDateInfo(ApplicationContext ctx) {
		try {
			JdbcTemplateEx jdbcTemplate=(JdbcTemplateEx) ctx.getBean("jdbcTemplateEx");
			String sql = "select * from processing_date";
			return jdbcTemplate.queryForMap(sql);
		} catch (RuntimeException e) {
			throw new RuntimeException("数据日期记录错误", e);
		}
	}
	
	
	public static Date queryCmsDate() {
		return (Date) (queryCmsDateInfo().get(PROCESSING_DTE));
	}
	public static Map<?, ?> queryCmsDateInfo() {
		try {
			String sql = "select * from processing_date";
			return JdbcTemplateEx.getInstance().queryForMap(sql);
		} catch (RuntimeException e) {
			throw new RuntimeException("数据日期记录错误", e);
		}
	}
	public int countTable(String tableName) {
		String sql = "select count(1) as count_table from " + tableName;
		List list = JdbcTemplateEx.getInstance().queryForList(sql);
		BigDecimal value = (BigDecimal) ((Map) list.get(0)).get("COUNT_TABLE");
		return value.toBigInteger().intValue();
	}
	
	
	public int countTable(String tableName,JdbcTemplateEx jdbcTemplate) {
		String sql = "select count(1) as count_table from " + tableName;
		List list = jdbcTemplate.queryForList(sql);
		BigDecimal value = (BigDecimal) ((Map) list.get(0)).get("COUNT_TABLE");
		return value.toBigInteger().intValue();
	}
	
	public static CutOver getWcsCutOver() {
	   //Object entity = EntityManager.get(CutOver.class, "0001");
		Object entity = HibernateTemplateEx.getInstance().get(CutOver.class, "0001");
		Assert.notNull(entity, "WCS业务日期为空");
		return (CutOver) entity;
	}
	public static CutOver getCMSCutOverFromWSC(){
		//CutOver entity = (CutOver)EntityManager.get(CutOver.class, "0002");
		CutOver entity = (CutOver)HibernateTemplateEx.getInstance().get(CutOver.class, "0002");
		if(entity == null){
			entity = new CutOver();
			entity.setCaseTypeId("0002");
			entity.setDescription("CMS业务日期");
			entity.setIsvalid("Y");
		}
		return entity;
	}
	
	public static Date queryCmsDateDirectly() {
		return (Date) (queryCmsDateInfoDirectly().get(PROCESSING_DTE));
	}
	public static Date queryCmsPrevDateDirectly() {
		return (Date) (queryCmsDateInfoDirectly().get(PREV_PROCESSING_DTE));
	}
	public static Map<?, ?> queryCmsDateInfoDirectly() {
		try {
			String sql = "select * from processing_date@" + DBLINK_NAME_INTERFACE;
			Map<?,?> map = JdbcTemplateEx.getInstance().queryForMap(sql);
			
			if(map.size() == 0)
				throw new RuntimeException("中间库日期记录为空");
			return map;
		} catch (RuntimeException e) {
			throw new RuntimeException("中间库日期记录错误", e);
		}
	}
	
	public static Map<?, ?> queryCmsDateInfoDirectly(ApplicationContext ctx) {
		try {
			String sql = "select * from processing_date@" + DBLINK_NAME_INTERFACE;
			JdbcTemplateEx jdbcTemplateEx=(JdbcTemplateEx) ctx.getBean("jdbcTemplateEx");
			Map<?,?> map = jdbcTemplateEx.queryForMap(sql);
			
			if(map.size() == 0)
				throw new RuntimeException("中间库日期记录为空");
			return map;
		} catch (RuntimeException e) {
			throw new RuntimeException("中间库日期记录错误", e);
		}
	}
	
	public static int calculate(Date fstDate, Date sndDate) {
		try {
			return DateUtils.getDaysOfTwoDate(fstDate, sndDate);
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}
	public static Date calculateDate(Date date, int field, int amount) {
		Calendar cal = Calendar.getInstance();
		cal.setTime(date);
		cal.add(field, amount);
		return cal.getTime();
	}
	public static void checkInterfaceDb() {
//		try {
//			/*String queryDate = "select processing_dte from processing_date";
//			Date date1 = (Date) JdbcTemplateEx.getInstance().queryForObject(queryDate  + "@" + DBLINK_NAME_INTERFACE, Date.class);
//			Date date2 = (Date) JdbcTemplateEx.getInstance4SecondDB().queryForObject(queryDate, Date.class);
//			if (!date1.equals(date2)) throw new RuntimeException();*/
//		} catch (Exception e) {
//			e.printStackTrace(System.out);
//			throw new RuntimeException("中间库连接状态错误!");
//		}
	}
	
	public static boolean isHoliday(){
		CutOver wcsCutOver = GacBatchHandler.getWcsCutOver();
 		CutOver cmsCutOver = GacBatchHandler.getCMSCutOverFromWSC();
 		String wcsDateStr = DateUtils.format(wcsCutOver.getCurrDate(), DateUtils.DATE_PATTERN_S);
 		String cmsDateStr = DateUtils.format(cmsCutOver.getCurrDate(), DateUtils.DATE_PATTERN_S);
 		return !wcsDateStr.equals(cmsDateStr);
	}
}
