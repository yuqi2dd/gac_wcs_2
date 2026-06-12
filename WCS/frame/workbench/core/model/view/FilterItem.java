package workbench.core.model.view;

import java.io.Serializable;

import org.apache.commons.lang.builder.EqualsBuilder;
import org.apache.commons.lang.builder.HashCodeBuilder;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 */
public class FilterItem implements Serializable{

	private static final long serialVersionUID = 4681772638241457326L;

	String filterField;
	Object filterValue;
	
	public FilterItem(String filterField, Object filterValue){
		this.filterField = filterField;
		this.filterValue = filterValue;
	}
	
	public String getFilterField() {
		return filterField;
	}
	
	public void setFilterField(String filterField) {
		this.filterField = filterField;
	}
	
	public Object getFilterValue() {
		return filterValue;
	}
	
	public void setFilterValue(Object filterValue) {
		this.filterValue = filterValue;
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
