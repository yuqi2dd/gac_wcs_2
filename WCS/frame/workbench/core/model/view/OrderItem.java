package workbench.core.model.view;

import java.io.Serializable;

import org.apache.commons.lang.builder.EqualsBuilder;
import org.apache.commons.lang.builder.HashCodeBuilder;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 * @since 2006-2-7
 */
public class OrderItem implements Serializable{
	private static final long serialVersionUID = 7668432436968542970L;
	
	String orderField;
	boolean asc;
	
	public OrderItem(String orderField, boolean asc){
		this.orderField = orderField;
		this.asc = asc;
	}
	
	public boolean isAsc(){
		return asc;
	}
	
	public void setAsc(boolean asc){
		this.asc = asc;
	}
	
	public String getOrderField() {
		return orderField;
	}
	public void setOrderField(String orderField) {
		this.orderField = orderField;
	}
	
	public boolean equals(Object o){
		if(o == null)
			return false;
		if(this.getClass() != o.getClass())
			return false;
		return EqualsBuilder.reflectionEquals(this,o,false);
	}
	
	public int hashCode(){
		return HashCodeBuilder.reflectionHashCode(this,false);
	}	
}
