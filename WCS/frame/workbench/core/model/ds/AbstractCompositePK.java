package workbench.core.model.ds;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.builder.EqualsBuilder;
import org.apache.commons.lang.builder.HashCodeBuilder;
import org.dom4j.Element;

import workbench.core.java.util.GenericBean;
import workbench.core.xml.dom4j.Dom4jUtils;

public abstract class AbstractCompositePK implements Serializable{
	public List get_pkFieldNames(){
		GenericBean bean = new GenericBean(this,false);
		return bean.getRWPropertyNames();
	}
	
	public boolean equals(Object obj){
		return EqualsBuilder.reflectionEquals(this,obj,false);
	}
	
	public int hashCode(){
		return HashCodeBuilder.reflectionHashCode(this,false);
	}
	
	public String toString(){
		GenericBean bean = new GenericBean(this,false);
		List props = bean.getRWPropertyNames();
		Element element = Dom4jUtils.createElement("pk");
		int i,n=props.size();
		for(i=0;i<n;i++){
			String propName = (String)props.get(i);
			Object propValue = bean.getPropertyValue(propName);
			if(propValue != null){
				element.addAttribute(propName,propValue.toString());
			}
		}
		return element.asXML();
	}
	
	public void parseFrom(String str){
		GenericBean bean = new GenericBean(this);
		List props = bean.getRWPropertyNames();
		Element element = Dom4jUtils.load(str);
		int i,n=props.size();
		for(i=0;i<n;i++){
			String propName = (String)props.get(i);
			String propValue = element.attributeValue(propName);
			bean.setPropertyValue(propName,propValue);
		}
	}
	
	public void loadFrom(Map map){
		GenericBean bean = new GenericBean(this);
		List props = bean.getRWPropertyNames();
		int i,n=props.size();
		for(i=0;i<n;i++){
			String propName = (String)props.get(i);
			Object propValue = map.get(propName);
			bean.setPropertyValue(propName,propValue);
		}		
	}
}
