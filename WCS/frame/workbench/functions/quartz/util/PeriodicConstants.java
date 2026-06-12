package workbench.functions.quartz.util;

/**
 * @author buka
 *
 * TODO To change the template for this generated type comment go to
 * Window - Preferences - Java - Code Style - Code Templates
 */
public interface PeriodicConstants {
    String MODE_PERIODIC = "periodic";
    String MODE_REPEAT = "repeat";
    String MODE_CRON = "cron";
    
    String PERIODIC_MODE_BY_DAY = "byDay";
    String PERIODIC_MODE_BY_WEEK = "byWeek";
    String PERIODIC_MODE_BY_MONTH = "byMonth";
    String PERIODIC_MODE_BY_YEAR = "byYear";
    String DAY_MODE_INTERVAL = "interval";
    String DAY_MODE_WORKDAY = "workDay";
    String MONTH_MODE_DAY_OF_MONTH = "dayOfMonth";
    String MONTH_MODE_DAY_OF_WEEK = "dayOfWeek";
    String YEAR_MODE_DAY_OF_MONTH = "dayOfMonth";
    String YEAR_MODE_DAY_OF_WEEK = "dayOfWeek";
    
    String[] MONTH_LIST = new String[]{
    	"JAN","FEB","MAR","APR","MAY","JUN","JUL","AUG","SEP","OCT","NOV","DEC"  		
    };
    
    String[] WEEK_DAY_LIST = new String[]{
    	"SUN","MON","TUE","WED","THU","FRI","SAT"
    };
    
    long MINUTE_INTERVAL = 60*1000;
    long HOUR_INTERVAL = MINUTE_INTERVAL * 60;
    long DAY_INTERVAL  = HOUR_INTERVAL * 24;
    long WEEK_INTERVAL =  DAY_INTERVAL * 6;
    
    int DEFAULT_MISFIRE_INSTRUCTION = 0;
    
    public static final int SUNDAY = 1;

    public static final int MONDAY = 2;

    public static final int TUESDAY = 3;

    public static final int WEDNESDAY = 4;

    public static final int THURSDAY = 5;

    public static final int FRIDAY = 6;

    public static final int SATURDAY = 7;

    public static final int LAST_DAY_OF_MONTH = -1;
}
