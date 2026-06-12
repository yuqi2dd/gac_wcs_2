package workbench.core.search;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import workbench.core.java.util.GenericBean;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.content.services.MetaForXMLContent;

public class SearchEntity {
	public String userId=null;
	public String positionId=null;
	public String pkField=null;
	public Map FieldMap=new HashMap();
	public List FieldIDList=new ArrayList();
	public List whereList=new ArrayList();
	public String whereString = new String();
	public List returnList=new ArrayList();
	public List orderList=new ArrayList();
	public String EntityClassName=null;
	public String packageName=null;
	public String EntityClassShowName=null;
	public String ModelID=null;
	public  int returnNumber;//返回字段的个数
	public  int sortNumber;//排序字段的个数
	public boolean isHideSelect=false;
	public boolean isHideWhere=false;
	public List extraSQL=null;//item:map(name= op= value=)
	public List mappingList=null;
	public void setExtraSQL(List sql){
		this.extraSQL=sql;
	}
	public List getExtraSQL(){
		return this.extraSQL;
	}
    public void setIsHideSelect(boolean isHide){
    	this.isHideSelect=isHide;
    }
    public void setIsHideWhere(boolean isHide){
    	this.isHideWhere=isHide;
    }
    public boolean getIsHideSelect(){
    	return this.isHideSelect;
    }
    public boolean getIsHideWhere(){
    	return this.isHideWhere;
    }
    
    public List getMappingList() {
		return mappingList;
	}
	public void setMappingList(List mappingList) {
		this.mappingList = mappingList;
	}
	public boolean isInMappingList(String name){
		
		if(mappingList!=null){
			for(int i=0;i<mappingList.size();i++){
				MappingEntity me=(MappingEntity)mappingList.get(i);
				if(name.startsWith(me.getName()+".")){
					return true;
				}
			}

			
		}
		return false;
	}
	public SearchEntity(String entityClassName,String entityshowName,String modelID)
    {
    	this.EntityClassName=entityClassName;
    	this.EntityClassShowName=entityshowName;
    	this.ModelID=modelID;
/*    	int i=entityClassName.indexOf('.');
    	if(i!=-1)
    		{ 
    		    packageName=entityClassName.substring(0,i);
    		    entityClassName=entityClassName.substring(i+1);  		   
    		}
    	DataSourceMeta dt=DataSourceMeta.loadByName(entityClassName);
    	if(packageName==null&&dt.getEntityclass()!=null)
    	{
    		String entityClazz=dt.getEntityclass();
    		packageName=entityClazz.substring(entityClazz.indexOf('.')+1);
    	}
    	
    	//dt.getBaseName()
    	if(dt!=null){
    		pkField=dt.getPkField();
    	}*/
    }
    
    //@modelId 就是模板的Id
    public SearchEntity(String entityClassName,String modelID)
    {
    	this.EntityClassName=entityClassName;
    	this.ModelID=modelID;
    	//int i=entityClassName.indexOf('.');
    	/*if(i!=-1)
    		{ 
    		    packageName=entityClassName.substring(0,i);
    		    entityClassName=entityClassName.substring(i+1);  		   
    		}
    	DataSourceMeta dt=DataSourceMeta.loadByName(entityClassName);
    	if(packageName==null&&dt.getEntityclass()!=null)
    	{
    		String entityClazz=dt.getEntityclass();
    		packageName=entityClazz.substring(entityClazz.indexOf('.')+1);
    	}
    	if(dt!=null){
    		pkField=dt.getPkField();
    	}
    	*/
    }
    
    public void setUserId(String uid){
    	userId=uid;
    }
    public String getUserId(){
    	return userId;
    }
    public void setPositionId(String pid){
    	positionId=pid;
    }
    public String getPositionId(){
    	return positionId;
    }
    public void setPkField(String pkfield){
    	this.pkField=pkfield;
    }
    public String getPkField(){
    	return this.pkField;
    }
    public void setPackageName(String packagename){
    	packageName=packagename;
    }
    public String getPackageName(){
    	return packageName;
    }
    public String getFieldNameByseqId(String sorttype,int sortId)
    {
    	Set keys=FieldMap.keySet();
    	Iterator it=keys.iterator();
        boolean flag=true;
       
       if("OrderID".equals(sorttype))
        {
        	flag=false;
        }
    	while(it.hasNext())
    	{
    		String key=(String)it.next();
    		
    		EntityField ef=(EntityField)FieldMap.get(key);
    		if(flag)
    			{
    			   if(ef.getIsReturn()&&ef.getReturnID()==sortId)
    				   return key;
    			}
    		else
    		{
    			if(ef.getIsOrder()&&ef.getOrderID()==sortId)
 				   return key;
    		}
    			
    	}
    	return null;
    }
    public String getOrderType(String fdname)
    {
    	EntityField ef=(EntityField)this.FieldMap.get(fdname);
    	return ef.getOrederType();
    }
    public void setReturn_SortNumber()
    {
    	int len=orderList.size();
    	this.setSortNumber(len);
    	len=FieldIDList.size();
    	this.setReturnNumber(len);
    }
    public int getReturnNumber()
    {
    	return this.returnNumber;
    }
    public void setReturnNumber(int fn)
    {
    	this.returnNumber=fn;
    }
    public int getSortNumber()
    {
    	return this.sortNumber;
    }
    public void setSortNumber(int fn)
    {
    	this.sortNumber=fn;
    }
    
  
    public List getWhereList()
    {
    	return this.whereList;
    }
    public void setWhereList(List where)
    {
    	this.whereList=where;
    }
	public String getWhereString(){
		return this.whereString;
	}
	public void setWhereString(String whereString){
		
		this.whereString = whereString;
	}
    public void setWhereStringFirstTime(String whereString){
    	int index=-1;
    	int endIndex=-1;
			if(mappingList!=null){
				for(int i=0;i<mappingList.size();i++){
					MappingEntity me=(MappingEntity)mappingList.get(i);
					index=whereString.indexOf("["+me.getName()+".");
					
					while(index!=-1){
					  endIndex=whereString.indexOf(']',index);
					  whereString=whereString.substring(0,index)+
					  whereString.substring(index+1,endIndex)+whereString.substring(endIndex+1);
					  index=whereString.indexOf("["+me.getName()+".");
					}
				}				
		}
		this.whereString = whereString;
	}
    public List getOrderList()
    {
    	return this.orderList;
    }
    public List getFieldIDList()
    {
    	return this.FieldIDList;
    }
    public void setFieldIDList(List lst)
    {
    	this.FieldIDList=lst;
    }
    public Map getFieldMap()
    {
    	return this.FieldMap;
    }
    public void setFieldMap(Map fdmap)
    {
    	this.FieldMap=fdmap;
    }
    public void setModelID(String modelID)
    {
    	this.ModelID=modelID;
    }
    public String getModelID()
    {
    	return this.ModelID;
    }
	public  void setEntityClassName(String entityclass)
	{
		this.EntityClassName=entityclass;
	}
	public  String getEntityClassName()
	{
		return this.EntityClassName;
	}
	public  void setEntityClassShowName(String entityclassshowname)
	{
		this.EntityClassShowName=entityclassshowname;
	}
	public  String getEntityClassShowName()
	{
		return this.EntityClassShowName;
	}
	public void addField(String FieldName,EntityField EF)
	{
		 this.FieldMap.put(FieldName,EF);
		 this.FieldIDList.add(FieldName);
	}
	public List getReturnList()
	{
	      return this.returnList;
	}
	
/*	public String getFieldType(String fieldName)
	{
		EntityField EF=(EntityField)this.getFieldMap().get(fieldName);
		if(EF!=null)
			return EF.getType();
		else
		{
			Class clazz=ClassUtil.getFieldClass(getPackageName()+"."+getEntityClassName(),fieldName);
			if(clazz!=null)
			{
				int i=clazz.getName().indexOf('.');
				if(i!=-1)
				  return  clazz.getName().substring(i+1);
				else
				  return  clazz.getName();
			}
			else
			      return "String";
		}
	}*/
	
	public String getFieldType(String fieldName)
	{
		String entityClassName = getEntityClassName();
		MetaForXMLContent meta = MetaForXMLContent.loadMeta();
		Map fieldsMap = (Map) meta.getSearchFieldMap().get(entityClassName);
        Map field=((Map) fieldsMap.get(fieldName));
        if(field!=null){
        	return (String)field.get("type");
        }else{
        	return "String";
        }		
	}
	
	public boolean getIsReturn(String fieldName)
	{
		EntityField EF=(EntityField)this.getFieldMap().get(fieldName);
		if(EF==null)
			throw Exceptions.code("ds.entity_not_found").param(EntityField.class).param(fieldName);
		return  EF.getIsReturn();
	}
	public EntityField getField(String fieldName){
		EntityField EF=(EntityField)this.getFieldMap().get(fieldName);
		return EF;
	}
	public void setField(String fieldName,String property_name,Object value)
	{
		EntityField EF=(EntityField)this.getFieldMap().get(fieldName);
		//String methodName="set"+fieldName.substring(0,1).toUpperCase()+fieldName.substring(1);
		
		//Class[]cla=new Class[1];
		
		//try{
		//  cla[1]=EF.getClass().getField(property_name).getType();
	    //  cla[1].newInstance();
	    //  Integer.valueOf()
		//  EF.getClass().getMethod(methodName,cla).invoke().getParameterTypes();
		
	   GenericBean bean=new GenericBean(EF);
	   bean.setField(property_name,value);
		//}catch(Exception e)
		//{
		//	Exceptions.code("searchEntity.setField()_no_such_fieldmethod").param(methodName);
		//}
	    
	}
	public void replaceUserAndPostion(){
		String whereStr=getWhereString();
		if(whereStr!=null){
		   whereStr= whereStr.replaceAll("\\$\\{username\\}","'"+getUserId()+"'");
		   whereStr= whereStr.replaceAll("\\$\\{positionID\\}","'"+getPositionId()+"'");
		   setWhereString(whereStr);
		}
		if(whereList!=null&&whereList.size()>=1)
		{
			for(int i=0;i<whereList.size();i++){
				Map map=(Map)whereList.get(i);
				String fdname=(String)map.get("value");
				if(fdname==null)
					continue;
				if(fdname.compareTo("${username}")==0){
					// String value=(String)map.get("value");
					 map.put("value",getUserId());
					 
				}
				else if(fdname.compareTo("${positionID}")==0){
					map.put("value",getPositionId());
				}
			}
		}
		
	}
	
}
