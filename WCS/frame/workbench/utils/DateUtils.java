package workbench.utils;

import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import workbench.core.services.EntityManager;
import workbench.entities.constants.ParamConstants;
import workbench.entities.generated.CutOver;
import workbench.exceptions.Debug;
import workbench.functions.sys.SysParamHandler;

public class DateUtils {
	public static final String DEFAULT_PATTERN = "yyyy-MM-dd HH:mm";

	public static final String CHINESE_PATTERN = "yyyy年MM月dd日 HH时mm分";

	public static final String DEFAULT_PATTERN_S = "yyyy-MM-dd HH:mm:ss";

	public static final String CHINESE_PATTERN_S = "yyyy年MM月dd日 HH时mm分ss秒";

	public static final String DATE_PATTERN_S = "yyyy-MM-dd";
	
	public static final String DATE_CHINESE_PATTERN = "yyyy年MM月dd日";
	
	public static final String DATE_PATTERN_INTERFACE ="yyyyMMdd";
	
	public static final long MILESECONDS_OF_DAY = 86400000L;

	private static final Map cutOverMap = Collections.synchronizedMap(new HashMap());

	private static final long CUT_OVER_INTERVAL=1000*60;
	
	private static volatile long lastTimeCutOver=0;
	
	public static final String CASE_TYPE_ONE = "0001";

	private static CutOver getCutOver(String caseTypeId) {
		if (!cutOverMap.containsKey(caseTypeId)||System.currentTimeMillis()-lastTimeCutOver>CUT_OVER_INTERVAL)
			reset(caseTypeId);
		return (CutOver) cutOverMap.get(caseTypeId);
	}

	/**
	 * 重置业务日期
	 * 
	 */
	public static void reset(String caseTypeId) {
		CutOver cutOver = (CutOver) EntityManager
				.get(CutOver.class, caseTypeId);
		cutOverMap.put(cutOver.getCaseTypeId(), cutOver);
		lastTimeCutOver=System.currentTimeMillis();
	}

	/**
	 * 获得caseType业务系统的业务日期,以Calendar对象返回
	 * 
	 * @param caseTypeId
	 * @return Calendar
	 */
	static public Calendar getBusinessCalendar(String caseTypeId) {
		Debug.check(caseTypeId);
		CutOver cutover = getCutOver(caseTypeId);
		Calendar businCalendar = Calendar.getInstance();
		businCalendar.setTime(cutover.getCurrDate());
		Calendar sysCalendar = getCalendar(getSysDate());
		businCalendar.set(Calendar.HOUR_OF_DAY, sysCalendar
				.get(Calendar.HOUR_OF_DAY));
		businCalendar.set(Calendar.MINUTE, sysCalendar.get(Calendar.MINUTE));
		businCalendar.set(Calendar.SECOND, sysCalendar.get(Calendar.SECOND));
		return businCalendar;
	}

	/**
	 * 获得caseType业务系统的下一个业务日期,以Calendar对象返回
	 * 
	 * @param caseTypeId
	 * @return Calendar
	 */
	static public Calendar getNextBusinessCalendar(String caseTypeId) {
		Debug.check(caseTypeId);
		CutOver cutOver = getCutOver(caseTypeId);
		Calendar businCalendar = Calendar.getInstance();
		businCalendar.setTime(cutOver.getNextDate());
		Calendar sysCalendar = getCalendar(getSysDate());
		businCalendar.set(Calendar.HOUR_OF_DAY, sysCalendar
				.get(Calendar.HOUR_OF_DAY));
		businCalendar.set(Calendar.MINUTE, sysCalendar.get(Calendar.MINUTE));
		businCalendar.set(Calendar.SECOND, sysCalendar.get(Calendar.SECOND));
		return businCalendar;
	}

	/**
	 * 获得caseType业务系统的上一个业务日期,以Calendar对象返回
	 * 
	 * @param caseTypeId
	 * @return Calendar
	 */
	static public Calendar getPreBusinessCalendar(String caseTypeId) {
		Debug.check(caseTypeId);
		CutOver cutOver = (CutOver) EntityManager
				.get(CutOver.class, caseTypeId);
		Calendar businCalendar = Calendar.getInstance();
		businCalendar.setTime(cutOver.getPreDate());
		Calendar sysCalendar = getCalendar(getSysDate());
		businCalendar.set(Calendar.HOUR_OF_DAY, sysCalendar
				.get(Calendar.HOUR_OF_DAY));
		businCalendar.set(Calendar.MINUTE, sysCalendar.get(Calendar.MINUTE));
		businCalendar.set(Calendar.SECOND, sysCalendar.get(Calendar.SECOND));
		return businCalendar;
	}

	/**
	 * 获得当前系统的系统日期,以Date类型返回
	 * 
	 * @return Date对象
	 */
	public static Date getSysDate() {
		return new Date();
	}

	/**
	 * 获得当前系统的系统日期时间,以TimeStamp对象返回结果
	 * 
	 * @return Timestamp对象
	 */
	public static Timestamp getSysTimestamp() {
		return new Timestamp(System.currentTimeMillis());
	}

	/**
	 * 获得caseType业务系统的系统日期,以Date对象返回
	 * 
	 * @param caseType
	 *            业务类型:aps,cc
	 * @return Date对象
	 */
	public static Date getBusinessDate(String caseTypeId) {
		return getBusinessCalendar(caseTypeId).getTime();
	}

	/**
	 * 获得caseType业务系统的系统日期,以Date对象返回
	 * 
	 * @param caseType
	 *            业务类型:aps,cc
	 * @return Date对象
	 */
	public static String getBusinessDate(String pattern, String caseTypeId) {
		return format(getBusinessDate(caseTypeId), pattern);
	}	
	
	/**
	 * 获得caseType业务系统的系统日期,以Date对象返回
	 * 
	 * @param caseType
	 *            业务类型:aps,cc
	 * @return Date对象
	 */
	public static String getSysDate(String pattern) {
		return format(getSysDate(), pattern);
	}
	/**
	 * 获得caseType业务系统的业务日期时间,
	 * 
	 * @param caseType
	 *            业务类型:aps,cc
	 * @return Timestamp对象
	 */
	public static Timestamp getBusinessTimestamp(String caseType) {
	  Calendar tmpCal=getBusinessCalendar(caseType);
	  Calendar businCalendar = Calendar.getInstance();
	  businCalendar.setTimeInMillis(System.currentTimeMillis());
	  businCalendar.set(Calendar.DAY_OF_MONTH,tmpCal.get(Calendar.DAY_OF_MONTH));
	  businCalendar.set(Calendar.YEAR,tmpCal.get(Calendar.YEAR));
	  businCalendar.set(Calendar.MONTH,tmpCal.get(Calendar.MONTH));
	  
	  return new Timestamp(businCalendar.getTimeInMillis());
	}

	/**
	 * 获得caseType业务系统的系统日期,以Date对象返回
	 * 

	 * @param caseType
	 *            业务类型:aps,cc
	 * @return Date对象
	 */
	public static Date getNextBusinessDate(String caseTypeId) {
		return getNextBusinessCalendar(caseTypeId).getTime();
	}
	/**
	 * 获得caseType业务系统的系统日期,以Date对象返回
	 * 

	 * @param caseType
	 *            业务类型:aps,cc
	 * @return String对象
	 */
	public static String getNextBusinessDateStr(String pattern,String caseTypeId) {
		return 	format(getNextBusinessDate(caseTypeId), pattern);
	}
	
	/**
	 * 获得caseType业务系统的上一个系统日期,以Date对象返回
	 * 
	 * @param caseType
	 *            业务类型:aps,cc
	 * @return Date对象
	 */
	public static Date getPreBusinessDate(String caseTypeId) {
		return getPreBusinessCalendar(caseTypeId).getTime();
	}

	/**
	 *  获得caseType业务系统的上一个系统日期,以String对象返回
	 * @param pattern 日期格式
	 * @param caseTypeId	业务类型
	 * @return	上一个系统业务日期字符串
	 */
	public static String getPreBusinessDateStr(String pattern, String caseTypeId) {
		return format(getPreBusinessDate(caseTypeId), pattern);
	}
	
	/**
	 * 获取当前业务日期的星期几
	 * 
	 * @param caseType
	 * @return int
	 */
	public static int getWeekOfDay(String caseType) {
		Calendar c = getCalendar(getBusinessDate(caseType));
		return c.get(Calendar.DAY_OF_WEEK);
	}

	/**
	 * 获取本周是当前月的第几周
	 * 
	 * @param time
	 * @return
	 */
	public static int getWeekOfMonth(Date time) {
		Calendar c = getCalendar(time);
		return c.get(Calendar.WEEK_OF_MONTH);
	}

	/**
	 * 当前月是本年第几月
	 * 
	 * @param time
	 * @return
	 */
	public static int getMonthOfYear(Date time) {
		Calendar c = getCalendar(time);
		return c.get(Calendar.MONTH);
	}

	/**
	 * 获取当前时间的年
	 * 
	 * @param time
	 * @return
	 */
	public static int getYear(Date time) {
		Calendar c = getCalendar(time);
		return c.get(Calendar.YEAR);
	}

	/**
	 * 判断业务的今天是否是本月最后一天
	 * 
	 * @param caseType
	 * @return boolean
	 */
	public static boolean isLastDayOfMonth(String caseType) {
		Calendar c1 = getCalendar(getBusinessDate(caseType));
		int thismonth = c1.get(Calendar.MONTH);
		c1.add(Calendar.DATE, 1);
		int nextmonth = c1.get(Calendar.MONTH);
		return thismonth != nextmonth;
	}

	/**
	 * 判断是否当天为跑周批的时间
	 * 
	 * @param time
	 * @return
	 */
	public static boolean isDayOfWeekly(int curDay) {
		int dayOfWeek = javaDayOfWeek();
		return curDay == dayOfWeek;
	}
	
	public static int javaDayOfWeek(){
//		int dayOfWeekly = new Integer(SysParamHandler.getInstance().getParam(
//				ParamConstants.SYS_PARM_REPORT_WEEKLY_TIME).getParamValue()).intValue();
		int dayOfWeekly = 6;
		dayOfWeekly = 7-dayOfWeekly==0?1:dayOfWeekly+1;
		return dayOfWeekly;
	}

	public static Date add(Date date, int field, int amount) {
		Calendar calendar = getCalendar(date);
		calendar.add(field, amount);
		return calendar.getTime();
	}

	public static Date parse(String date, String pattern) throws ParseException {
		SimpleDateFormat sdf = new SimpleDateFormat(pattern);
		return sdf.parse(date);
	}

	/**
	 * 按照pattern所指示的样式格式化日期,以String类型返回
	 * 
	 * @param date
	 * @param pattern
	 * @return String
	 */
	public static String format(Date date, String pattern) {
		if(date == null) {
			return "";
		}
		SimpleDateFormat sdf = new SimpleDateFormat(pattern);
		return sdf.format(date);
	}

	/**
	 * 按照pattern所指示的样式格式化日期,以String类型返回
	 * 
	 * @param date
	 * @param pattern
	 * @return String
	 */
	public static String format(Timestamp ts, String pattern) {
		SimpleDateFormat sdf = new SimpleDateFormat(pattern);
		return sdf.format(ts);
	}

	/**
	 * 以long型时间生成日历,以Calendar对象返回
	 * 
	 * @param timeStamp
	 * @return Calendar
	 */
	static public java.util.Calendar getCalendar(Date date) {
		Calendar calendar = Calendar.getInstance();
		calendar.setTime(date);
		return calendar;
	}

	/**
	 * 获得上个月的第一天
	 * 
	 * @param bizDate
	 * @return
	 */
	public static Date getFirstDayOfLastMonth(Date date) {
		Calendar calendar = Calendar.getInstance();
		calendar.setTime(date);
		calendar.add(Calendar.MONTH, -1);
		calendar.set(Calendar.DAY_OF_MONTH, 1);
		calendar.set(Calendar.HOUR, 0);
		calendar.set(Calendar.MINUTE, 0);
		calendar.set(Calendar.SECOND, 0);
		calendar.set(Calendar.MILLISECOND, 0);
		return calendar.getTime();
	}

	/**
	 * 获得上一个月的最后一天
	 * 
	 * @param bizDate
	 * @return
	 */
	public static Date getLastDayOfLastMonth(Date bizDate) {
		Calendar calendar = Calendar.getInstance();
		calendar.setTime(bizDate);
		calendar.add(Calendar.MONTH, -1);
		calendar.set(Calendar.HOUR, 23);
		calendar.set(Calendar.MINUTE, 59);
		calendar.set(Calendar.SECOND, 59);
		calendar.set(Calendar.MILLISECOND, 999);
		int day = calendar.getActualMaximum(Calendar.DAY_OF_MONTH);
		calendar.set(Calendar.DAY_OF_MONTH, day);
		return calendar.getTime();
	}

	public static String getBusinessTime(String caseTypeId) {
		Timestamp ts=getBusinessTimestamp(caseTypeId);
		return format(ts,"HHmmss");

	}
	public static String getSysTime(String pattern) {
		Timestamp ts=getSysTimestamp();
		if(pattern==null)
			pattern="HHmmss";
		return format(ts,pattern);

	}
	/**
	 * 获得caseType业务系统的系统日期,以Calendar对象返回
	 * 
	 * @param caseTypeId
	 * @return Calendar
	 */
	static public Calendar getSysCalendar() {
	
		Calendar sysCalendar = getCalendar(getSysDate());
	
		return sysCalendar;
	}
	public static boolean isWorkTime(int startHour,int endHour){
		Calendar today=getSysCalendar();
		int hour=today.get(Calendar.HOUR_OF_DAY);
		return startHour<=hour&&hour<=endHour;
	}
  
	public static void toBeDel(String[] args) throws ParseException {
//		int dayOfWeekly = 1;
//		System.out.println(dayOfWeekly);
//		dayOfWeekly = 7-dayOfWeekly==0?1:dayOfWeekly+1;
//		System.out.println(dayOfWeekly);
//		System.out.println(DateUtils.getBusinessTimestamp("0001"))	;
//		System.out.println(DateUtils.getBusinessTimestamp("0001"))	;
//		System.out.println(DateUtils.getBusinessTimestamp("0001"))	;
//		
		Date d1=new Date(System.currentTimeMillis());
		Date d2=new Date(System.currentTimeMillis()+360000);
		
		
		System.out.println(d1.before(d2));
		System.out.println(d1.after(d2));
		
		Calendar cl=Calendar.getInstance();
		System.out.println(String.valueOf(cl.get(Calendar.HOUR_OF_DAY))+":"+String.valueOf(cl.get(Calendar.MINUTE))+":"+String.valueOf(cl.get(Calendar.SECOND)));
	    System.out.println(DateUtils.format(new Timestamp(cl.getTimeInMillis()),"HH:mm:ss"));
	}
	
	/**
	 * 
	 * @param fstDate
	 * @param sndDate
	 * @return the days from firstDate to secondDate
	 * @throws ParseException
	 */
	public static int getDaysOfTwoDate(Date fstDate, Date sndDate) throws ParseException {

		Date date1st = parse(format(fstDate, DATE_PATTERN_S), DATE_PATTERN_S);
		Date date2nd = parse(format(sndDate, DATE_PATTERN_S), DATE_PATTERN_S);

		boolean sign = date1st.before(date2nd);

		Date date1 = sign ? date1st : date2nd;
		Date date2 = sign ? date2nd : date1st;

		Calendar calendar = Calendar.getInstance();
		int days = 0;
		while (date1.before(date2)) {
			days++;
			calendar.setTime(date1);
			calendar.add(Calendar.DATE, 1);
			date1 = calendar.getTime();
		}

		return sign ? days : -days;

	}

	public static Date getBusinessDateWithoutTime(String caseTypeId) {
		Calendar calendar = Calendar.getInstance();
		calendar.setTime(getBusinessDate(caseTypeId));
		calendar.set(Calendar.HOUR_OF_DAY, 0);
		calendar.set(Calendar.MINUTE, 0);
		calendar.set(Calendar.SECOND, 0);
		calendar.set(Calendar.MILLISECOND, 0);
		return calendar.getTime();
	}
	
	/**
	 * @author kevinwong
	 * 返回d2与d1相隔天数
	 * @param d1
	 * @param d2
	 * @return 正数 如果d2>d1 负数 如果d2<d1
	 */
	public static int getDaysDiff(Date d1, Date d2) {
		Calendar c = Calendar.getInstance();
		c.setTime(d1);
		c.set(Calendar.HOUR_OF_DAY, 0);
		c.set(Calendar.MINUTE, 0);
		c.set(Calendar.SECOND, 0);
		c.set(Calendar.MILLISECOND, 0);
		Long mt1 = c.getTimeInMillis();
		c.setTime(d2);
		c.set(Calendar.HOUR_OF_DAY, 0);
		c.set(Calendar.MINUTE, 0);
		c.set(Calendar.SECOND, 0);
		c.set(Calendar.MILLISECOND, 0);
		Long mt2 = c.getTimeInMillis();
		
		int daysDiff = (int) ((mt2-mt1)/DateUtils.MILESECONDS_OF_DAY);
		return daysDiff;
	}
	
	/**
	 * 提供一种可以计算指定起至日期内的时间间隔函数.
	  * 计算指定日期时间之间的时间差,返回的时间差是绝对值
	  * @param beginStr 开始日期字符串
	  * @param endStr    结束日期字符串
	  * @param f        时间差的形式0-秒,1-分种,2-小时,3--天
	  * */
	 public static int getInterval(String beginStr,String endStr,int f,String pattern){
	  int hours = 0;
	  try{    
	     DateFormat df = new SimpleDateFormat(pattern);   
	     Date beginDate = df.parse(beginStr);   
	     Date endDate =  df.parse(endStr);   
	     long millisecond=endDate.getTime()-beginDate.getTime(); //日期相减得到日期差X(单位:毫秒)
	     /**
	      * 1秒 = 1000毫秒       
	      * millisecond/1000 --> 秒
	      * millisecond/1000*60 - > 分钟
	      * millisecond/(1000*60*60) -- > 小时
	      * millisecond/(1000*60*60*24) --> 天
	      * */
	      switch(f){
	      case 0: // second
	       return Math.abs((int)(millisecond/1000));      
	      case 1: // minute
	       return Math.abs((int)(millisecond/(1000 * 60)));  
	      case 2: // hour
	       return Math.abs((int)(millisecond/(1000 * 60 * 60)));
	      case 3: // day
	       return Math.abs((int)(millisecond/(1000 * 60 * 60 * 24)));      
	      }
	   }catch(Exception e){
	    e.printStackTrace();
	   }
	  return hours;
	 } 
	 
		 
	 /**   
	  * 得到本月的第一天   
	  * @return   
	  */   
	 public static String getMonthFirstDay() {    
	     Calendar calendar = Calendar.getInstance();    
	     calendar.set(Calendar.DAY_OF_MONTH, calendar    
	             .getActualMinimum(Calendar.DAY_OF_MONTH));    
	    
	     return DateFormatUtils.format(
	    		 calendar.getTime(), DateFormatUtils.DATE_PATTERN_S);
					
	 }    
	    
	 /**   
	  * 得到本月的最后一天   
	  *    
	  * @return   
	  */   
	 public static String getMonthLastDay() {    
	     Calendar calendar = Calendar.getInstance();    
	     calendar.set(Calendar.DAY_OF_MONTH, calendar    
	             .getActualMaximum(Calendar.DAY_OF_MONTH));    
	     return DateFormatUtils.format(
	    		 calendar.getTime(), DateFormatUtils.DATE_PATTERN_S);
	 }    
	 
	 /**
	  * 得到当前时间
	  * @param pattern  
	  * @return
	  */
	 public static String getCurrentTime(String pattern){
		 return DateFormatUtils.format(new Date(), pattern);
	 }
	public static void main(String[] args) throws ParseException {
//		int dayOfWeekly = 1;
//		System.out.println(dayOfWeekly);
//		dayOfWeekly = 7-dayOfWeekly==0?1:dayOfWeekly+1;
//		System.out.println(dayOfWeekly);
//		System.out.println(DateUtils.getBusinessTimestamp("0001"))	;
//		System.out.println(DateUtils.getBusinessTimestamp("0001"))	;
//		System.out.println(DateUtils.getBusinessTimestamp("0001"))	;
//		
		Date d1=new Date(System.currentTimeMillis());
		Date d2=new Date(System.currentTimeMillis()+360000);
		
		
		System.out.println(d1.before(d2));
		System.out.println(d1.after(d2));
		
		Calendar cl=Calendar.getInstance();
		System.out.println(String.valueOf(cl.get(Calendar.HOUR_OF_DAY))+":"+String.valueOf(cl.get(Calendar.MINUTE))+":"+String.valueOf(cl.get(Calendar.SECOND)));
	    System.out.println(DateUtils.format(new Timestamp(cl.getTimeInMillis()),"HH:mm:ss"));
	}
	
	public static Date getZeroTime(Date dt){
		String strDt = format(dt, "yyyy-mm-dd");
		try {
			return parse(strDt,"yyyy-mm-dd");
		} catch (ParseException e) {
			e.printStackTrace();
		}
		return new Date();
	}
	
}
