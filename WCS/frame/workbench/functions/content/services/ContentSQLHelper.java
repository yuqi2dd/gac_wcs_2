package workbench.functions.content.services;

import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.apache.log4j.Logger;
import org.dom4j.Element;

import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.search.MappingEntity;
import workbench.core.xml.dom4j.Dom4jUtils;
import workbench.functions.channel.services.ChannelColumn;


public class ContentSQLHelper{
	Logger logger = Logger.getLogger( ContentSQLHelper.class );
	private  Map mappingMap=new HashMap();
    private  Map nameMap=new HashMap();
    private  Map basicSQLMap=new HashMap();
    private static ContentSQLHelper instance;
    public static ContentSQLHelper getInstance(){
    	if(instance==null){
    		instance=new ContentSQLHelper();
    	}
    	return instance;
    }
    
    public  Map getBasicSQLMap() {
		return basicSQLMap;
	}

	public  Map getMappingMap() {
		return mappingMap;
	}

	public  Map getNameMap() {
		return nameMap;
	}

	public ContentSQLHelper(){
    	init();
    }
    private void init(){
    	Element e= Dom4jUtils.loadFromClassPath("/resource/MetaData/mappingForChannel.xml");
    	initMapping(e);
    	initNameMap(e);
    	initBasicSQLMap(e);
    }
    private  void initMapping(Element e){
		
	    List elsList=e.elements("list");
	    Iterator it=elsList.iterator();
	    while(it.hasNext()){
	    	Element tmp=(Element)it.next();
	    	String name=tmp.attributeValue("name");
	    	String from=tmp.attributeValue("from");
	    	String to=tmp.attributeValue("to");
	    	String op=tmp.attributeValue("op");
	    	String on=tmp.attributeValue("on");
            MappingEntity mEntity=new MappingEntity(name,from,to,op,on);
//	    	if(mappingMap.containsKey(name)){
//	    		((List)mappingMap.get(name)).add(mEntity);
//	    	}else{
//	    	
//	    		List mappingList=new ArrayList(1);
//	    		mappingList.add(mEntity);
//	    		mappingMap.put(name,mappingList);
//	    	}
	    	mappingMap.put(name,mEntity);
	    }
	}
   
    private  void initNameMap(Element e){
	
	    List elsList=e.element("nameMap").elements("list");
	    Iterator it=elsList.iterator();
	    while(it.hasNext()){
	    	Element tmp=(Element)it.next();
	    	String name=tmp.attributeValue("name");
	    	String alias=tmp.attributeValue("alias");
	    	if(alias==null)
	    		alias=name;
	    	String className=tmp.attributeValue("className");
	         Map nMap=new HashMap(3);
	         nMap.put("name",name);
	         nMap.put("alias",alias);
	         nMap.put("className",className);
	         
	    	  nameMap.put(name,nMap);
	    
	    	//mappingMap.put("name",mEntity);
	    }
	}
   private  void initBasicSQLMap(Element e){
	
    List elsList=e.element("basicSQL").elements("list");
    Iterator it=elsList.iterator();
    while(it.hasNext()){
    	Element tmp=(Element)it.next();
    	String name=tmp.attributeValue("name");
    	String basicSql=tmp.getTextTrim();
         basicSQLMap.put(name,basicSql);
    
    	//mappingMap.put("name",mEntity);
    }
   }
   public boolean isInNameMap(String alias){
	  Iterator it= nameMap.values().iterator();
	  while(it.hasNext()){
		  Map nMap=(Map)it.next();
		  if(alias.equals(nMap.get("alias"))){
			  return true;
		  }
	  }
	  return false;
   }
   public String getBasicSQL(String name){
		return (String)basicSQLMap.get(name);
	   }
   
   public boolean isNeedExtra(String selectStr,String objAlias){
	   Iterator it= nameMap.values().iterator();
	    while(it.hasNext()){
	    	Map key=(Map)it.next();
	    	String alias=(String)key.get("alias");    	
	    	if(objAlias.equals(alias)){
	    		continue;
	    	}
	    	if(selectStr.indexOf(alias+".")!=-1){
	    		return true;
	    	}
	    }
	    return false;
   }
   public String getPartFrom(String selectStr,String objAlias){
		String fromStr="";
	 
	   
	    Iterator it= nameMap.values().iterator();
	    while(it.hasNext()){
	    	Map key=(Map)it.next();
	    	String alias=(String)key.get("alias");
	    	
	    	if(objAlias.equals(alias)){
	    		continue;
	    	}
	    	if(selectStr.indexOf(alias+".")!=-1){
	    		String name=(String)key.get("name");
	    		//MappingEntity me=(MappingEntity)mappingMap.get(name);
	    		String className=(String)key.get("className");
	    		if(fromStr.length()>0)
	    			fromStr=fromStr+",";
	    	     	fromStr=fromStr+className+" "+name;
	    	}
	    }
		return fromStr;
	}
    public String getPartWhere(String fromStr,String objAlias){
		String whereStr="";
		String objName=(String)((Map)nameMap.get(objAlias)).get("className");
	    Iterator it= nameMap.values().iterator();
	   
	    while(it.hasNext()){
	    	Map key=(Map)it.next();
	    	String alias=(String)key.get("alias");
	    	if(objAlias.equals(alias)){
	    		continue;
	    	}
	    	String name=(String)key.get("name");
	    	String className=(String)key.get("className");
	    	if(fromStr.indexOf(className+" "+name)!=-1){
	    		MappingEntity me=(MappingEntity)mappingMap.get(name);
	    		if(me==null){
	    			continue;
	    		}
	    		if(whereStr.length()>0)
	    			whereStr=whereStr+" and ";
	    	
	    		String s=me.toSQL(className,name);
	    		whereStr=whereStr+s.replaceFirst(objName+"\\.",objAlias+".");
	    	}
	    }
		return whereStr;
	}
    public String getPartSelect(String selectStr,String objAlias){
	    Iterator it= nameMap.values().iterator();
	    while(it.hasNext()){
	    	Map key=(Map)it.next();
	    	String alias=(String)key.get("alias");
	    	
	    	if(objAlias.equals(alias)){
	    		continue;
	    	}
	    	String name=(String)key.get("name");
	    	if(selectStr.indexOf(alias+".")!=-1){
	    	   selectStr=selectStr.replaceAll(alias+"\\.",name+".");
	    	}
	    	

	    }
		return selectStr;
	}
   public String getFrom(String name,String selectStr,String objAlias){
		String basicSQL=(String)basicSQLMap.get(name);
		basicSQL=basicSQL.replaceAll("\\r\\n"," ");
		int index=basicSQL.indexOf(" from ");
		int index2=basicSQL.indexOf(" where ");
		String from=basicSQL.substring(index,index2+1);
		String fromPart=getPartFrom(selectStr,objAlias);
		if(fromPart.equals("")){
			return from;
		}
		return from+","+fromPart;
	}
   public String getWhere(String name,String fromStr,String objAlias){
	   
		String basicSQL=(String)basicSQLMap.get(name);
		basicSQL=basicSQL.replaceAll("\\r\\n"," ");
		int index=basicSQL.indexOf(" where ");
		String where=basicSQL.substring(index);
		String wherePart=getPartWhere(fromStr,objAlias);
		if(!wherePart.equals(""))
		     return where+" and "+wherePart;
		return where;
	}
   public String getSelect(String name,String selectStr,String objAlias){
	    String basicSQL=(String)basicSQLMap.get(name);
		basicSQL=basicSQL.replaceAll("\\r\\n"," ");
		int index=basicSQL.indexOf(" from ");
		String select=basicSQL.substring(0,index);
	    String partSelect=this.getPartSelect(selectStr,objAlias);
	    if(partSelect!=null)
	       return select+","+partSelect;
	    return select;
   }
  public String toSQLString(String name,String selectStr,String objAlias){
	    String select=getSelect(name,selectStr,objAlias);
		
		String fromStr=getFrom(name,selectStr,objAlias);
		
		String whereStr=getWhere(name,fromStr,objAlias);

      return select+fromStr+whereStr;
  }
  public Map getColumnMap(String name,String content){
	 Map colMap=getSystemColumnMap(name);
	 int startIndex=colMap.size();
	 List parasList=ContentManager.getInstance().getAllParamNames(content);
     
     for(int i=0;i<parasList.size();i++){
    	 ChannelColumn cc=new ChannelColumn();
    	 String colstr=(String)parasList.get(i);
    	 cc.setOriginalName(colstr);
    	 cc.setIndex(startIndex+i);
    	 if(colstr.startsWith("{{")){
    		 cc.setMutiple(true);
    	 }
    	 
    	 if(colstr.indexOf(",")!=-1){
    		 String[] colst=colstr.split(",",3);
    		 try{
    		    cc.setMinSize(Integer.valueOf(colst[1]).intValue());
    		    if(cc.isMutiple()||colstr.endsWith("]]"))
    		       cc.setMaxSize(Integer.valueOf(colst[2].substring(0,colst[2].length()-2)).intValue());
    		 }catch(Exception e){
    			 e.printStackTrace();
    			logger.error(cc.getOriginalName());
    		 }
    	 }
    	 String prefix=ContentManager.removeSubfix(colstr);
    	 int lastIndex=prefix.lastIndexOf(".");
    	 if(lastIndex!=-1){
    		 cc.setPrefix(prefix.substring(0,lastIndex));
    		 cc.setColumnName(prefix.substring(lastIndex+1));
    	 }else{
    		 cc.setColumnName(prefix);
    	 }
    	 colMap.put(cc.getColumnName(),cc);
     }
     return colMap;
   }
  
  public Map getSystemColumnMap(String name){
	  String basicSQL=(String)basicSQLMap.get(name);
	  int index=basicSQL.indexOf(" from ");
	  int indexs=basicSQL.indexOf("select ");
	  String selectStr=basicSQL.substring(indexs+6,index);
	  String[] column=selectStr.split(",");
	  Map nMap=new HashMap(column.length);
	  for(int i=0;i<column.length;i++){
		  ChannelColumn cc=new ChannelColumn();
		  cc.setSystem(true);
		  cc.setIndex(i);
		  int lastIndex=column[i].lastIndexOf(".");
		  if(lastIndex!=-1){
			  cc.setPrefix(column[i].substring(0,lastIndex));
			  cc.setColumnName(column[i].substring(lastIndex+1));
		  }else{
			  cc.setColumnName(column[i]);
		  }
		  cc.setOriginalName(column[i]);
		  nMap.put(cc.getColumnName(),cc);
	  }
	  return nMap;
	}
  private static List formSendData(HibernateTemplateEx htmx,String sql,Object[]para,Map colList){
  	List list=htmx.find(sql,para);
      Iterator it=list.iterator();
      List nList=new LinkedList();
      String[] caseId=new String[2];
      caseId[0]="";
      caseId[1]="N";
      Map resultMap=null;
      while(it.hasNext()){
      	Object[]obj=(Object[])it.next();
      	resultMap=listToMap(caseId,resultMap,obj,colList);
          if("Y".equals(caseId[1])){
          	nList.add(resultMap);
          	caseId[1]="N";
          }
      }
      return nList;
  }	
  private static Map listToMap(String[] caseId,Map oldMap,Object[]obj,Map colList){
  	//Map nMap=new HashMap(obj.length);
  	ContentManager cm=ContentManager.getInstance();
  	Map newMap=null;
      if(!caseId[0].equals((String)obj[0])){
      	newMap=new HashMap(colList.size());
      	caseId[0]=(String)obj[0];
      	caseId[1]="Y";
      }else{
      	newMap=oldMap;
      }
      Iterator it=colList.values().iterator();
  	while(it.hasNext()){
  		ChannelColumn cc=(ChannelColumn)it.next();
  		String replaceName=cc.getReplaceName();
  		if(!cc.isMutiple()){
  			if(newMap.containsKey(replaceName)){
  				continue;
  			}
  		     newMap.put(replaceName,obj[cc.getIndex()]);
  		}else{
  			if(newMap.containsKey(replaceName)){
  				 if(cc.getMinSize()==-1)
  				     ((List)newMap.get(replaceName)).add(obj[cc.getIndex()]);
  				 else{
  					 ((List)newMap.get(replaceName)).add(cm.formatStringValue(replaceName,obj[cc.getIndex()]));
  				 }
  			}else{
  				List clList=new LinkedList();
  				 if(cc.getMinSize()>=0){
  					clList.add(cm.formatStringValue(replaceName,obj[cc.getIndex()]));
  				 }else{
  					 clList.add(obj[cc.getIndex()]);
  				 }
  				newMap.put(replaceName,clList);
  			}
  		}
  	}
  	return newMap;
  	
  }
  public  List generateSendData(HibernateTemplateEx htx,String caseTypeId,
		  String templateId,String channelType,Object[]para)
  throws Exception{
	    String sql=null;
	    Map colList=null;
	    List resultList=null;
	    String step=null;
	   try{
		   step="step:sql";
	       sql=ContentSQLManager.getInstance().getContentSQLByName(caseTypeId,templateId,channelType);
	       step="step:colList";
    	   colList=ContentSQLManager.getInstance().getContentColListByName(caseTypeId,templateId,channelType);
    	   step="step:run the sql";
    	   resultList=formSendData(htx,sql,para,colList);
	    }catch(Exception e){
	    	logger.error(step+" with the sql:"+sql);
	    	throw e;
	    }
      return resultList;
  }
}
