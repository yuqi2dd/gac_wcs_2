package workbench.functions.infmodule.online.query;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/*
 * 在线查询格式定义文件中的<input>标签中的<part>标签的包装
 * @Author: Li huijuan
 */
public class OLQueryInput {

	public String partId;
	public String name;
	public String showName;
	public List inputItemList;  //InputItem.java的集合
	
	
	public OLQueryInput(String partId,String name, String showName)
	{
		this.partId = partId;
		this.name = name;
		this.showName = showName;
		inputItemList = new ArrayList();
	}
	
	
	
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getPartId() {
		return partId;
	}
	public void setPartId(String partId) {
		this.partId = partId;
	}
	public String getShowName() {
		return showName;
	}
	public void setShowName(String showName) {
		this.showName = showName;
	}
	
    public void addInputItemList(InputItem item)
	{
		if(item != null)
		   inputItemList.add(item);
	}
   
	


	public List getInputItemList() {
		return inputItemList;
	}



	public void setInputItemList(List inputItemList) {
		this.inputItemList = inputItemList;
	}
	
	public InputItem getInputItemByName(String name){
		if(inputItemList==null||name==null){
			return null;
		}
		int size=this.inputItemList.size();
		for(int i=0;i<size;i++){
			InputItem it=(InputItem)inputItemList.get(i);
			if(name.equals(it.getName())){
				return it;
			}
			
		}
		return null;
		
	}
	public void setInputItemValue(Map paras){
		if(paras==null||inputItemList==null||inputItemList.isEmpty()){
			return;
		}
		Iterator it=inputItemList.iterator();
		while(it.hasNext()){
			InputItem ii=(InputItem)it.next();
			String name=ii.getName();
			if(paras.containsKey(name)){
				ii.setValue((String)paras.get(name));
			}
		}
	}

}
