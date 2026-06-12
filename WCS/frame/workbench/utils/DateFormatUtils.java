package workbench.utils;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Date;

public class DateFormatUtils
{
	public static final String DEFAULT_PATTERN = "yyyy-MM-dd HH:mm";
	
	public static final String CHINESE_PATTERN = "yyyy年MM月dd日 HH时mm分";
	
	public static final String DEFAULT_PATTERN_S = "yyyy-MM-dd HH:mm:ss";
	
	public static final String CHINESE_PATTERN_S = "yyyy年MM月dd日 HH时mm分ss秒";
	
	public static final String DATE_PATTERN_S = "yyyy-MM-dd";
	
	public static String now()
	{
		return now(DEFAULT_PATTERN);
	}
	
	public static String now_CHN()
	{
		return now(CHINESE_PATTERN);
	}
	
	public static String now(String pattern)
	{
		return format(new Date(),pattern);
	}
	/*private Date getDate(){
		return new Date();
	}*/
	public static String format(Date date, String pattern)
	{
		SimpleDateFormat sdf = new SimpleDateFormat(pattern);
		return sdf.format(date);
	}
	public static long getSysDateLong(){
		return getSysDate().getTime();
	}
	public static long getBusinessDateLong(){
		return getBusinessDate().getTime();
	}
	public static void toBeDel(String[] args)
	{
		long a =1138336320000L;
		System.out.println(new Timestamp(a));
	}
    static public java.util.Calendar getJavaCalendar(long timeStamp) {
        java.util.Calendar cl = java.util.Calendar.getInstance();
        cl.setTime(new Date(timeStamp));
        return cl;
    }
   public static String getSysDate(String pattern) {
        
        return format(new Date(),pattern);
    }
   public static Date getSysDate() {
       
       return new Date();
   }
   public static Timestamp getSysTimestamp() {
       
       return new Timestamp(System.currentTimeMillis());
   }
   public static Date getBusinessDate(){
	 //need to completed
	   return new Date();
   }
   public static String getBusinessDate(String pattern){
		 //need to completed
		   return format(new Date(),pattern);
	   }
   public static Timestamp getBusinessTimestamp(){
	   //need to completed
	   return new Timestamp(System.currentTimeMillis());
   }
}
