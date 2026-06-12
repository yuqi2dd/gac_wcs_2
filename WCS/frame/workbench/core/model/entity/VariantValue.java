package workbench.core.model.entity;


import java.sql.Timestamp;
import java.util.Date;

import workbench.utils.IoUtils;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 * @since 2006-4-11
 */
public class VariantValue {
	String stringValue;
	Long longValue;
	Double doubleValue;
	Date dateValue;
	byte[] bytesValue;
	transient Object object;
	
	public boolean isNull(){
		return stringValue == null && longValue == null 
		    && doubleValue == null && dateValue == null && bytesValue == null;
	}
	
	public Object getValue(){
		if(longValue != null)
			return longValue;
		if(doubleValue != null)
			return doubleValue;
		if(dateValue != null)
			return dateValue;
		if(stringValue != null)
			return stringValue;
		if(bytesValue == null)
			return null;
		if(object != null)
			return null;
		object = IoUtils.deserialize(bytesValue);
		return object;
	}
	
	public void setValue(Object obj){
		if(obj == null){
			setNull();
		}else if(obj instanceof Integer){
			setLongValue(new Long(((Integer)obj).longValue()));
		}else if(obj instanceof Long){
			setLongValue((Long)obj);
		}else if(obj instanceof Number){
			setDoubleValue(new Double(((Number)obj).doubleValue()));
		}else if(obj instanceof Date){
			Date d = obj instanceof Timestamp ? (Timestamp)obj : 
				new Timestamp(((Date)obj).getTime());
			setDateValue(d);
		}else if(obj instanceof String){
			setStringValue((String)obj);
		}else{
			setObject(obj);
		}
	}
	
	public void setNull(){
		this.longValue = null;
		this.doubleValue = null;
		this.dateValue = null;
		this.stringValue = null;
		this.bytesValue = null;
		this.object = null;
	}
	
	public Object getObject(){
		return object;
	}
	
	public void setObject(Object obj){
		setNull();
		if(obj != null){
			this.bytesValue = IoUtils.serialize(obj);
			this.object = obj;
		}
	}
	
	public Date getDateValue() {
		return dateValue;
	}
	
	public void setDateValue(Date dateValue) {
		setNull();
		this.dateValue = dateValue;
	}
	
	public Double getDoubleValue() {
		return doubleValue;
	}
	
	public void setDoubleValue(Double doubleValue) {
		setNull();
		this.doubleValue = doubleValue;
	}
	
	public Long getLongValue() {
		return longValue;
	}
	
	public void setLongValue(Long longValue) {
		setNull();
		this.longValue = longValue;
	}
	
	public String getStringValue() {
		return stringValue;
	}
	
	public void setStringValue(String stringValue) {
		setNull();
		this.stringValue = stringValue;
	}
	
	public String stringValue(){
		return getStringValue();
	}
	
	public int intValue(){
		Long l = getLongValue();
		if(l == null)
			return 0;
		return l.intValue();
	}
	
	public long longValue(){
		Long l = getLongValue();
		if(l == null)
			return 0;
		return l.longValue();
	}
	
	public double doubleValue(){
		Double d = getDoubleValue();
		if(d == null)
			return 0;
		return d.doubleValue();
	}
	
	
	public Date dateValue(){
		return getDateValue();
	}
}