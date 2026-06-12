package workbench.core.web;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

import workbench.core.java.util.Coercions;

public class RequestVariant {
	String[] values;
	
	public RequestVariant(String[] values){
		this.values = values;
	}
	
	public Object objectValue(){
		return stringValue();
	}
	
	public String[] stringArrayValue(){
		return values;
	}
	
	public List listValue(){
		if(values == null)
			return null;
		return Arrays.asList(values);
	}
	
	public String stringValue(){
		if(values == null || values.length <= 0)
			return null;
		return values[0];
	}
	
	public String stringValue(String defaultValue){
		String s = stringValue();
		if(s == null)
			s = defaultValue;
		return s;
	}
	
	public String stripedStringValue(){
		String s = stringValue();
		if(s == null)
			return null;
		s = s.trim();
		if(s.length() <= 0)
			return null;
		return s;
	}
	
	public String stripedStringValue(String defaultValue){
		String s = stripedStringValue();
		if(s == null)
			s = defaultValue;
		return s;
	}
	
	public int intValue(){
		String s = stripedStringValue();
		if(s == null)
			return Integer.MIN_VALUE;
		return Integer.parseInt(s);
	}
	
	public int intValue(int defaultValue){
		int i = intValue();
		if(i == Integer.MIN_VALUE)
			i = defaultValue;
		return i;
	}
	
	public long longValue(){
		String s = stripedStringValue();
		if(s == null)
			return Long.MIN_VALUE;
		return Long.parseLong(s);		
	}
	
	public long longValue(long defaultValue){
		long i = longValue();
		if(i == Long.MIN_VALUE)
			i = defaultValue;
		return i;
	}
	
	public Double doubleValue(){
		String s = stripedStringValue();
		if(s == null)
			return Double.MIN_VALUE;
		return Double.parseDouble(s);
	}
	
	public Double doubleValue(double defaultValue){
		double i = doubleValue();
		if(i == Long.MIN_VALUE)
			i = defaultValue;
		return i;
	}	
	
	public boolean booleanValue(boolean defaultValue){
		String value = stringValue();
		if(value == null)
			return defaultValue;
		if(value.equals("true"))
			return true;
		return false;
	}
	
	public Date dateValue(){
		String value = stringValue();
		if(value == null)
			return null;
		return Coercions.toDate(value,null);
	}
}
