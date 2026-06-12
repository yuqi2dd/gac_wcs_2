package workbench.functions.quartz.util;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.StringTokenizer;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import workbench.exceptions.global.exceptions.Exceptions;

/**
 * @author buka
 */
public class PeriodicConfig implements Serializable, PeriodicConstants{
	private static final long serialVersionUID = 4321770611989411974L;

	// support repeat and periodic mode
	private String mode = MODE_REPEAT;
	
	private Date startTime;
	private Date endTime;
	
	// for repeat mode
	private int repeatCount;
	private long interval;	

	private String periodicMode = PERIODIC_MODE_BY_DAY;
	
	private String dayMode;
	private String monthMode;
	private String yearMode;
	
	private int intervalDay;
	private String[] dayOfWeek = new String[0];
	
	private int dayForMonth;
	private int weekNumForMonth;
	private int weekForMonth;
	private int numOfMonthForDay;
	private int dayForYear;
	private int numOfMonthForWeek;
	private int weekNumForYear;
	private int weekForYear;
	
	String cronExpr = "";

	
	private int misfireInstruction = DEFAULT_MISFIRE_INSTRUCTION;
	
	static Log logger = LogFactory.getLog(PeriodicConfig.class);
	
	public static PeriodicConfig repeat(Date startTime, int repeatCount, long interval){
		PeriodicConfig config = new PeriodicConfig();
		config.setMode(MODE_REPEAT);
		config.setStartTime(startTime);
		config.setInterval(interval);
		config.setRepeatCount(repeatCount);
		return config;
	}
	
	public static PeriodicConfig repeat(int repeatCount, long interval){
		return repeat(new Date(), repeatCount,interval);
	}
	
	public static PeriodicConfig once(Date startTime){
		return repeat(startTime, 0, 0);
	}
	
	public static PeriodicConfig hourly(Date startTime){
		return repeat(startTime, Integer.MAX_VALUE, HOUR_INTERVAL);
	}
	
	public static PeriodicConfig daily(Date startTime){
		return repeat(startTime, Integer.MAX_VALUE,DAY_INTERVAL);
	}
	
	public static PeriodicConfig weekly(Date startTime){
		return repeat(startTime, Integer.MAX_VALUE, WEEK_INTERVAL);
	}
	
	public String getCronExpression(){
		return cronExpr;
	}
	
	public void setCronExpression(String cronExpr){
		this.cronExpr = cronExpr;
	}
	
	public int getMisfireInstruction(){
		return misfireInstruction;
	}
	
	public void setMisfireInstruction(int misfireInstruction){
		this.misfireInstruction = misfireInstruction;
	}
	
	/**
	 * @return Returns the interval.
	 */
	public long getInterval() {
		return interval;
	}
	/**
	 * @param interval The interval to set.
	 */
	public void setInterval(long interval) {
		this.interval = interval;
	}
	
	/**
	 * @return Returns the repeatTimes.
	 */
	public int getRepeatCount() {
		return repeatCount;
	}
	/**
	 * @param repeatTimes The repeatTimes to set.
	 */
	public void setRepeatCount(int repeatCount) {
		this.repeatCount = repeatCount;
	}
	/**
	 * @return Returns the endTime.
	 */
	public Date getEndTime() {
		return endTime;
	}
	/**
	 * @param endTime The endTime to set.
	 */
	public void setEndTime(Date endTime) {
		this.endTime = endTime;
	}
	/**
	 * @return Returns the startTime.
	 */
	public Date getStartTime() {
		return startTime;
	}
	/**
	 * @param startTime The startTime to set.
	 */
	public void setStartTime(Date startTime) {
		this.startTime = startTime;
	}
	/**
	 * @return Returns the dayForMonth.
	 */
	public int getDayForMonth() {
		return dayForMonth;
	}
	/**
	 * @param dayForMonth The dayForMonth to set.
	 */
	public void setDayForMonth(int dayForMonth) {
		this.dayForMonth = dayForMonth;
	}
	/**
	 * @return Returns the dayForYear.
	 */
	public int getDayForYear() {
		return dayForYear;
	}
	/**
	 * @param dayForYear The dayForYear to set.
	 */
	public void setDayForYear(int dayForYear) {
		this.dayForYear = dayForYear;
	}
	/**
	 * @return Returns the dayMode.
	 */
	public String getDayMode() {
		return dayMode;
	}
	/**
	 * @param dayMode The dayMode to set.
	 */
	public void setDayMode(String dayMode) {
		this.dayMode = dayMode;
	}
	/**
	 * @return Returns the dayOfWeek.
	 */
	public String[] getDayOfWeek() {
		return dayOfWeek;
	}
	/**
	 * @param dayOfWeek The dayOfWeek to set.
	 */
	public void setDayOfWeek(String[] dayOfWeek) {
		this.dayOfWeek = dayOfWeek;
	}
	/**
	 * @return Returns the intervalDay.
	 */
	public int getIntervalDay() {
		return intervalDay;
	}
	/**
	 * @param intervalDay The intervalDay to set.
	 */
	public void setIntervalDay(int intervalDay) {
		this.intervalDay = intervalDay;
	}
	/**
	 * @return Returns the mode.
	 */
	public String getMode() {
		return mode;
	}
	/**
	 * @param mode The mode to set.
	 */
	public void setMode(String mode) {
		this.mode = mode;
	}
	/**
	 * @return Returns the monthMode.
	 */
	public String getMonthMode() {
		return monthMode;
	}
	/**
	 * @param monthMode The monthMode to set.
	 */
	public void setMonthMode(String monthMode) {
		this.monthMode = monthMode;
	}
	/**
	 * @return Returns the numOfMonthForDay.
	 */
	public int getNumOfMonthForDay() {
		return numOfMonthForDay;
	}
	/**
	 * @param numOfMonthForDay The numOfMonthForDay to set.
	 */
	public void setNumOfMonthForDay(int numOfMonthForDay) {
		this.numOfMonthForDay = numOfMonthForDay;
	}
	/**
	 * @return Returns the numOfMonthsForWeek.
	 */
	public int getNumOfMonthForWeek() {
		return numOfMonthForWeek;
	}
	/**
	 * @param numOfMonthsForWeek The numOfMonthsForWeek to set.
	 */
	public void setNumOfMonthForWeek(int numOfMonthForWeek) {
		this.numOfMonthForWeek = numOfMonthForWeek;
	}
	/**
	 * @return Returns the periodicMode.
	 */
	public String getPeriodicMode() {
		return periodicMode;
	}
	/**
	 * @param periodicMode The periodicMode to set.
	 */
	public void setPeriodicMode(String periodicMode) {
		this.periodicMode = periodicMode;
	}
	/**
	 * @return Returns the weekForMonth.
	 */
	public int getWeekForMonth() {
		return weekForMonth;
	}
	/**
	 * @param weekForMonth The weekForMonth to set.
	 */
	public void setWeekForMonth(int weekForMonth) {
		this.weekForMonth = weekForMonth;
	}
	/**
	 * @return Returns the weekForYear.
	 */
	public int getWeekForYear() {
		return weekForYear;
	}
	/**
	 * @param weekForYear The weekForYear to set.
	 */
	public void setWeekForYear(int weekForYear) {
		this.weekForYear = weekForYear;
	}
	/**
	 * @return Returns the weekNumForMonth.
	 */
	public int getWeekNumForMonth() {
		return weekNumForMonth;
	}
	/**
	 * @param weekNumForMonth The weekNumForMonth to set.
	 */
	public void setWeekNumForMonth(int weekNumForMonth) {
		this.weekNumForMonth = weekNumForMonth;
	}
	/**
	 * @return Returns the weekNumForYear.
	 */
	public int getWeekNumForYear() {
		return weekNumForYear;
	}
	/**
	 * @param weekNumForYear The weekNumForYear to set.
	 */
	public void setWeekNumForYear(int weekNumForYear) {
		this.weekNumForYear = weekNumForYear;
	}
	/**
	 * @return Returns the yearMode.
	 */
	public String getYearMode() {
		return yearMode;
	}
	/**
	 * @param yearMode The yearMode to set.
	 */
	public void setYearMode(String yearMode) {
		this.yearMode = yearMode;
	}
	
	public boolean equals(Object o){
		if(o == null)
			return false;
		if(!(o instanceof PeriodicConfig))
			return false;
		return toString().equals(((PeriodicConfig)o).toString());
	}
	
	public String toString(){
		if(MODE_PERIODIC.equals(mode))
			return toCronExpression();
		return getRepeatCount()+","+getInterval();
	}
	
	public int hashCode(){
		return toString().hashCode();
	}
	
	public String toCronExpression(){
		if(this.mode.equals(MODE_CRON))
			return getCronExpression();
		StringBuffer buf = new StringBuffer();
		if(this.startTime != null){
			SimpleDateFormat format = new SimpleDateFormat("HH:mm:ss");
			String startTimeStr = format.format(this.startTime);
			StringTokenizer token = new StringTokenizer(startTimeStr,":");
			String startHour = token.nextToken();
			String startMinute = token.nextToken();
			String startSecond = token.nextToken();
			buf.append(startSecond + " " + startMinute + " " + startHour);
		}else{
			buf.append("0 0 0");
		}
		if(this.periodicMode.equals(PERIODIC_MODE_BY_DAY)){
			if(this.dayMode.equals(DAY_MODE_WORKDAY)){
				buf.append(" ? * MON,TUE,WED,THU,FRI");
			}else{
				buf.append(" ? * *");
			}
		}else if(this.periodicMode.equals(PERIODIC_MODE_BY_WEEK)){
			String dayOfWeekExp = "";
			for(int i = 0 ; i <  this.dayOfWeek.length ;i ++){
				if(i == 0)
					dayOfWeekExp = dayOfWeek[i];
				else
					dayOfWeekExp = dayOfWeekExp + "," + dayOfWeek[i];
			}
			buf.append(" ? * " + dayOfWeekExp);
		}else if(this.periodicMode.equals(PERIODIC_MODE_BY_MONTH)){
			if(this.monthMode.equals(MONTH_MODE_DAY_OF_MONTH)){
				buf.append(" " + this.dayForMonth + " * ?");
			}else{
				buf.append(" ? * " + this.weekForMonth + "#" + this.weekNumForMonth);
			}
		}else if(this.periodicMode.equals(PERIODIC_MODE_BY_YEAR)){
			if(this.yearMode.equals(YEAR_MODE_DAY_OF_MONTH)){
				buf.append(" " + this.dayForYear + " " + this.numOfMonthForDay + " ?");
			}else{
				buf.append(" ? " + this.numOfMonthForWeek + " " + this.weekForYear + "#" + this.weekNumForYear);
			}
		}else{
			throw Exceptions.code("job.err_invalid_periodic_mode");
		}
		return buf.toString();
	}
	
	public void fromCronExpression(String cronExpression){
		setMode(MODE_CRON);
		setCronExpression(cronExpression);
		if(true)
			return;
		
		StringTokenizer token = new StringTokenizer(cronExpression," ");
		token.nextToken(); // skip second;
		token.nextToken(); // skip minute;
		token.nextToken(); // skip hour
		String dayOfMonthValue = token.nextToken();
		String monthValue = token.nextToken();
		String dayOfWeekValue = token.nextToken();
		int index = dayOfWeekValue.indexOf('#');
		
		if(dayOfMonthValue.equals("?")&&monthValue.equals("*")&&dayOfWeekValue.equals("MON,TUE,WED,THU,FRI")){
    		this.setMode(MODE_PERIODIC);
    		this.setPeriodicMode(PERIODIC_MODE_BY_DAY);
    		this.setDayMode(DAY_MODE_WORKDAY);
		}else if(dayOfMonthValue.equals("?")&&monthValue.equals("*")&&index ==-1){
			this.setMode(MODE_PERIODIC);
    		this.setPeriodicMode(PERIODIC_MODE_BY_WEEK);
    		this.setDayOfWeek(dayOfWeekValue.split(","));
		}else if(monthValue.equals("*")&&dayOfWeekValue.equals("?")){
			this.setMode(MODE_PERIODIC);
			this.setPeriodicMode(PERIODIC_MODE_BY_MONTH);
			this.setMonthMode(MONTH_MODE_DAY_OF_MONTH);
			if(!dayOfMonthValue.startsWith("*") && !dayOfMonthValue.startsWith("?"))
				this.setDayForMonth(Integer.parseInt(dayOfMonthValue));;
		}else if(dayOfMonthValue.equals("?")&&monthValue.equals("*")){
			this.setMode(MODE_PERIODIC);
			this.setPeriodicMode(PERIODIC_MODE_BY_MONTH);
			this.setMonthMode(MONTH_MODE_DAY_OF_WEEK);
			this.setWeekNumForMonth(Integer.parseInt(dayOfWeekValue.substring(index+1)));
			this.setWeekForMonth(Integer.parseInt(dayOfWeekValue.substring(0,index)));
		}else if(dayOfWeekValue.equals("?")){
		   	this.setMode(MODE_PERIODIC);
	    	this.setPeriodicMode(PERIODIC_MODE_BY_YEAR);
	    	this.setYearMode(YEAR_MODE_DAY_OF_MONTH);
	    	if(!monthValue.startsWith("*") && !monthValue.startsWith("?"))
	    		this.setNumOfMonthForDay(Integer.parseInt(monthValue));
	    	if(!dayOfMonthValue.startsWith("*")  && !dayOfMonthValue.startsWith("?"))
	    		this.setDayForYear(Integer.parseInt(dayOfMonthValue));
		}else if(dayOfMonthValue.equals("?")){
	    	this.setMode(MODE_PERIODIC);
	    	this.setPeriodicMode(PERIODIC_MODE_BY_YEAR);
	    	this.setYearMode(YEAR_MODE_DAY_OF_WEEK);
	    	if(!monthValue.startsWith("*") && !monthValue.startsWith("?"))
	    		this.setNumOfMonthForWeek(Integer.parseInt(monthValue));
	    	this.setWeekNumForYear(Integer.parseInt(dayOfWeekValue.substring(index+1)));
	    	this.setWeekForYear(Integer.parseInt(dayOfWeekValue.substring(0,index)));
		}		
	}
}
