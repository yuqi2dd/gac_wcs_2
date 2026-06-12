package workbench.core.java.util;

import java.sql.Timestamp;
import java.util.Date;

import workbench.exceptions.global.exceptions.Exceptions;

public class Coercions {
	public static int toInt(Object o, int defaultValue){
		if(o == null)
			return defaultValue;
		if(o instanceof String)
			return Integer.parseInt(o.toString());
		return ((Number)o).intValue(); 
	}
	public static double toDouble(Object o, double defaultValue){
		if(o == null)
			return defaultValue;
		if(o instanceof String)
			return Double.parseDouble(o.toString());
		return ((Number)o).doubleValue(); 
	}
	
	public static Date toDate(Object o, Date defaultValue){
		if(o == null)
			return null;
		if(o instanceof Date)
			return (Date)o;
		if(o instanceof String){
			String s = (String)o;
			return stringToDate(s,defaultValue);
		}else{
			return defaultValue;
		}
	}
	
	static Date stringToDate(String s, Date defaultValue){;
        if(s == null)
        	return null;
            String date_s;
            String time_s;
            String nanos_s;
            int year;
            int month = 0;
            int day = 1;
            int hour=0;
            int minute=0;
            int second=0;
            int a_nanos = 0;
            int firstDash;
            int secondDash;
            int dividingSpace;
            int firstColon = 0;
            int secondColon = 0;
            int period = 0;
            String formatError = "data.CAN_err_invalid_date_format";
            String zeros = "000000000";

            // Split the string into date and time components
            s = s.trim();
            if(s.length() <= 0)
                return null;
            dividingSpace = s.indexOf(' ');
            if (dividingSpace > 0) {
                date_s = s.substring(0,dividingSpace);
                time_s = s.substring(dividingSpace+1);
            } else {
                date_s = s;
                time_s = null;
            }


            // Parse the date
            firstDash = date_s.indexOf('-');
            if(firstDash < 0)
            	firstDash = date_s.indexOf('.');
            if(firstDash < 0)
            	firstDash = date_s.indexOf('/');
            secondDash = date_s.indexOf('-', firstDash+1);
            if(secondDash < 0)
            	secondDash = date_s.indexOf('.',firstDash+1);
            if(secondDash < 0)
            	secondDash = date_s.indexOf('/',firstDash+1);

            // Parse the time
            if (time_s != null){
                firstColon = time_s.indexOf(':');
                secondColon = time_s.indexOf(':', firstColon+1);
                period = time_s.indexOf('.', secondColon+1);
            }

            if(firstDash <= 0)
                throw new java.lang.IllegalArgumentException(formatError);

            year = Integer.parseInt(date_s.substring(0,firstDash)) - 1900;

            // Convert the date
            if(secondDash < 0){
                month = Integer.parseInt(date_s.substring(firstDash+1)) - 1;
            }else{
                month = Integer.parseInt(date_s.substring(firstDash+1,secondDash)) -1;
                String ds = date_s.substring(secondDash + 1);
                if (ds.length() > 0) {
                    day = Integer.parseInt(ds);
                }
            }


            // Convert the time; default missing nanos
            if(time_s != null){
            if ((firstColon > 0)) {
                hour = Integer.parseInt(time_s.substring(0, firstColon).trim());
                if(secondColon < 0)
                    secondColon = time_s.length();
                String ts = time_s.substring(firstColon+1, secondColon);
                if(ts.length() > 0){
                    minute = Integer.parseInt(ts);
                }
                if ((period > 0) & (period < time_s.length()-1)) {
                second =
                    Integer.parseInt(time_s.substring(secondColon+1, period));
                nanos_s = time_s.substring(period+1);
                if (nanos_s.length() > 9)
                    throw Exceptions.code(formatError);
                if (!Character.isDigit(nanos_s.charAt(0)))
                    throw Exceptions.code(formatError);
                nanos_s = nanos_s + zeros.substring(0,9-nanos_s.length());
                a_nanos = Integer.parseInt(nanos_s);
                } else if (period > 0) {
                throw Exceptions.code(formatError);
                } else if(secondColon < time_s.length()){

                    String ss = time_s.substring(secondColon+1);
                    if(ss.length() > 0)
                        second = Integer.parseInt(ss);
                }
            }}
            return new Timestamp(year, month, day, hour, minute, second, a_nanos);
	}
	
	public  Timestamp stringToDate(String s){;
    if(s == null)
    	return null;
        String date_s;
        String time_s;
        String nanos_s;
        int year;
        int month = 0;
        int day = 1;
        int hour=0;
        int minute=0;
        int second=0;
        int a_nanos = 0;
        int firstDash;
        int secondDash;
        int dividingSpace;
        int firstColon = 0;
        int secondColon = 0;
        int period = 0;
        String formatError = "data.CAN_err_invalid_date_format";
        String zeros = "000000000";

        // Split the string into date and time components
        s = s.trim();
        if(s.length() <= 0)
            return null;
        dividingSpace = s.indexOf(' ');
        if (dividingSpace > 0) {
            date_s = s.substring(0,dividingSpace);
            time_s = s.substring(dividingSpace+1);
        } else {
            date_s = s;
            time_s = null;
        }


        // Parse the date
        firstDash = date_s.indexOf('-');
        if(firstDash < 0)
        	firstDash = date_s.indexOf('.');
        if(firstDash < 0)
        	firstDash = date_s.indexOf('/');
        secondDash = date_s.indexOf('-', firstDash+1);
        if(secondDash < 0)
        	secondDash = date_s.indexOf('.',firstDash+1);
        if(secondDash < 0)
        	secondDash = date_s.indexOf('/',firstDash+1);

        // Parse the time
        if (time_s != null){
            firstColon = time_s.indexOf(':');
            secondColon = time_s.indexOf(':', firstColon+1);
            period = time_s.indexOf('.', secondColon+1);
        }

        if(firstDash <= 0)
            throw new java.lang.IllegalArgumentException(formatError);

        year = Integer.parseInt(date_s.substring(0,firstDash)) - 1900;

        // Convert the date
        if(secondDash < 0){
            month = Integer.parseInt(date_s.substring(firstDash+1)) - 1;
        }else{
            month = Integer.parseInt(date_s.substring(firstDash+1,secondDash)) -1;
            String ds = date_s.substring(secondDash + 1);
            if (ds.length() > 0) {
                day = Integer.parseInt(ds);
            }
        }


        // Convert the time; default missing nanos
        if(time_s != null){
        if ((firstColon > 0)) {
            hour = Integer.parseInt(time_s.substring(0, firstColon).trim());
            if(secondColon < 0)
                secondColon = time_s.length();
            String ts = time_s.substring(firstColon+1, secondColon);
            if(ts.length() > 0){
                minute = Integer.parseInt(ts);
            }
            if ((period > 0) & (period < time_s.length()-1)) {
            second =
                Integer.parseInt(time_s.substring(secondColon+1, period));
            nanos_s = time_s.substring(period+1);
            if (nanos_s.length() > 9)
                throw Exceptions.code(formatError);
            if (!Character.isDigit(nanos_s.charAt(0)))
                throw Exceptions.code(formatError);
            nanos_s = nanos_s + zeros.substring(0,9-nanos_s.length());
            a_nanos = Integer.parseInt(nanos_s);
            } else if (period > 0) {
            throw Exceptions.code(formatError);
            } else if(secondColon < time_s.length()){

                String ss = time_s.substring(secondColon+1);
                if(ss.length() > 0)
                    second = Integer.parseInt(ss);
            }
        }}
        return new Timestamp(year, month, day, hour, minute, second, a_nanos);
}
}
