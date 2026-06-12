package workbench.functions.content.services;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.betwixt.io.BeanReader;
import org.apache.commons.betwixt.io.BeanWriter;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.util.StringUtils;

import workbench.core.java.util.GenericBean;
import workbench.core.services.EntityManager;
import workbench.entities.generated.Content;
import workbench.entities.generated.ContentEntity;
import workbench.entities.generated.ContentTemplate;
import workbench.entities.generated.ContentType;
import workbench.exceptions.Debug;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.exceptions.global.exceptions.OperationExecutionException;
import workbench.utils.DateUtils;

public class ContentManager{
 
    protected File contentRepository;
    protected BeanReader beanReader;
    private String patternString = "\\[{2}(.[^\\]{2}]*)\\]{2}";
    private String lenthPatternString=",[0-9]{1,3},[0-9]{1,3}";
    private String currentDate="#today#";
    private String currentYear="#Year#";
    private String currentMonth="#Month#";
    private String currentDay="#Date#";
    private String chinaDate="#chToday#";
    
    private String repeatPatternString="\\(\\(R\\)\\)(.[^(</\1>)]*)\\(\\(/R\\)\\)";
	//Pattern mutilP=Pattern.compile("((Repeat))(.[^(</\1>)]*)((/Repeat))");
    //private ContentTemplateHandler contentServiceDAO;
    private static Log logger = LogFactory.getLog(ContentManager.class);
    private static ContentManager instance=null;
    public static ContentManager getInstance(){
    	if(instance==null)
    	{
    		instance=new ContentManager();
    	}
    	return instance;
    }
    public ContentManager()
    {
        try
        {
            contentRepository = null;
            
            beanReader  = new BeanReader();
            beanReader.getXMLIntrospector().getConfiguration().setAttributesForPrimitives(false);
            beanReader.getBindingConfiguration().setMapIDs(false);
            beanReader.registerBeanClass(ContentType.class);
            beanReader.registerBeanClass(Content.class);
            beanReader.registerBeanClass(ContentTemplate.class);
        }
        catch (Exception e)
        {
            logger.error(e.getMessage(), e);
        }
    }
    private void readBean(String beanFileName, Object bean) throws OperationExecutionException
    {
        
        try {
            // First construct the xml which will be read in
            // For this example, read in from a hard coded string
            FileReader xmlReader = new FileReader(new File(contentRepository, beanFileName));
            
            // Now we parse the xml
            Object newBean = beanReader.parse(xmlReader);
            BeanUtils.copyProperties(bean, newBean);
        } catch (Exception e) {
            throw new OperationExecutionException(e.getMessage(), e);
        }
    }
    
    private void writeBean(String beanFileName, Object bean) throws OperationExecutionException
    {
        try
        {
            // Start by preparing the writer
            // We'll write to a string
            FileWriter outputWriter = new FileWriter(new File(contentRepository, beanFileName)); 
            
            // Betwixt just writes out the bean as a fragment
            // So if we want well-formed xml, we need to add the prolog
            outputWriter.write("<?xml version='1.0' ?>");
            
            // Create a BeanWriter which writes to our prepared stream
            BeanWriter beanWriter = new BeanWriter(outputWriter);
            
            // Configure betwixt
            // For more details see java docs or later in the main documentation
            beanWriter.getXMLIntrospector().getConfiguration().setAttributesForPrimitives(false);
            beanWriter.getBindingConfiguration().setMapIDs(false);
            beanWriter.enablePrettyPrint();
            beanWriter.write(bean);
            outputWriter.close();
        }
        catch (Exception e)
        {
            throw new OperationExecutionException(e.getMessage(), e);
        }
    }
    
 

   
    public void setContentRepositoryPath(String contentRepositoryPath)
    {
        contentRepository = new File(contentRepositoryPath);
        if (!contentRepository.exists())
            contentRepository.mkdirs();
    }

    

    /* (non-Javadoc)
     * @see workbench.function.content.entities.interfaces.ContentInterface#get(workbench.function.content.entities.Content, java.lang.String)
     */
    public void get(Content content, String id) throws OperationExecutionException {
    	
        Content newContent = (Content)EntityManager.get(Content.class, id);
        if (newContent == null)
            throw new OperationExecutionException("Content entity was not found, with the id:" + id);
        
        try
        {
            BeanUtils.copyProperties(content, newContent);
        }
        catch (Exception exception)
        {
            throw new OperationExecutionException(exception.getMessage(), exception);
        }
    }

  
    /* (non-Javadoc)
     * @see workbench.function.content.entities.interfaces.ContentTemplateInterface#generate(workbench.function.content.entities.ContentTemplate)
     * 用于模板内容中永远不需要重复出现的部分，参照下面generateMultiple()需要重复出现内容的解释
     */
    public Content generateSimple(ContentTemplate contentTemplate, Object entity, Map data) throws OperationExecutionException {
        try
        {
        	String content = contentTemplate.getContentTemplateDocument();
        	
        	String contentStr = generate(content,entity,data);
            Content generatedContent = new Content();
 	        generatedContent.setContentType(contentTemplate.getContentType());          
            generatedContent.setContentDocument(contentStr);
            return generatedContent;
        }
        catch (Exception e)
        {
            throw new OperationExecutionException(e.getMessage(), e);
        }
    }
    
    //用于SMS/Mail/Letter中，由于同一客户有多个账户在催收系统而部分内容需要重复出现，需要重复出现的内容需要用{{}}括起来。
    public Content generateMultiple(ContentTemplate contentTemplate, Object entity, Map data) throws OperationExecutionException {
    
    	try
        {
    		
        	String content = contentTemplate.getContentTemplateDocument();
        	//拆分content为需要根据账户数重复的部分和不需要重复的部分
        	//        	//String singleDoc = content.substring(0,content.indexOf(repeateDoc)-1);
        	//Map simpleMap =(Map) data.get("simple");
        	List multiList = (List)data.get("multiple");
        	
        	//得到发送内容中根据账户数不需要重复的部分
        	String simpleStr = generate(content,entity,data);
        	
        	//得到发送内容中根据账户数重复的部分
        	String multipleStr = "";
        	Iterator multiIt = multiList.iterator();
        	while(multiIt.hasNext()){
        		Map multiMap =(Map) multiIt.next();
        		String oneMultiStr = generate(content,entity,data);
        		multipleStr = multipleStr + oneMultiStr;
        	}
        	
        	//完整的发送内容
        	String contentStr = simpleStr + multipleStr;
        		
        	//封装Content       		
            Content generatedContent = new Content();
 	        generatedContent.setContentType(contentTemplate.getContentType());          
            generatedContent.setContentDocument(contentStr);
            return generatedContent;
        }
        catch (Exception e)
        {
            throw new OperationExecutionException(e.getMessage(), e);
        }
    }


    public String generate(String content, Object entity, Map data) throws OperationExecutionException {
    	
    	if (data == null)
            data = new Properties();
        
        StringBuffer replacementStringBuffer = new StringBuffer();
        String replacementValue; 
        String replacementKey;
        
        
        
        //String patternString = "\\[{2}(.[^\\]{2}]*)\\]{2}";
        
        Pattern pattern = Pattern.compile(this.patternString);
        Matcher matcher;
        if(content ==null){
        	matcher = pattern.matcher("");
        }else{
        	matcher = pattern.matcher(content);
        }

        while (matcher.find())
        {
            //replacementKey = matcher.group().substring(2,matcher.group().length()-2);
        	replacementKey = matcher.group();
            try
            {
                if (data.containsKey(replacementKey))
                { 
                	
                    
                    replacementValue = (String) data.get(replacementKey);
                    replacementValue=this.formatStringValue(replacementKey,replacementValue);
                }
                else
                    {
                	   String key=replacementKey.substring(2,replacementKey.length()-2);
                	 //  if(key.matches("\\,,"))
                	   
                	   replacementValue = BeanUtils.getProperty(entity,formatStringPrex(key));
                	   replacementValue=this.formatStringValue(replacementKey,replacementValue);
                    }
                
                if (replacementValue != null)
                    matcher.appendReplacement(replacementStringBuffer, replacementValue);
                else
                    matcher.appendReplacement(replacementStringBuffer, " ");
            }
            catch (IllegalArgumentException illegalArgumentException)
            {
                replacementValue = null;
            }
            catch (NoSuchMethodException noSuchMethodException)
            {
                replacementValue = null;
            } catch (IllegalAccessException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}      
           
        }
        matcher.appendTail(replacementStringBuffer);
        
    	return replacementStringBuffer.toString();
    }
    public String formatStringValue(String key,Object objValue){
    	 Pattern pattern=Pattern.compile(this.lenthPatternString);
    	 Matcher matcher = pattern.matcher(key);
    	 String start=null;
    	 String end=null;
    	 String objValueStr=objValue!=null?objValue.toString():"";
         while (matcher.find())
         {
        	
            
            String matcherValue[]=matcher.group().split(",");
            if(matcherValue.length>=3)
            {
            	start=matcherValue[1];
            	end=matcherValue[2];
            }
             break;
         }
         if(start!=null&&end!=null)
         {  
        	int startInt=Integer.parseInt(start);
        	int endInt=Integer.parseInt(end);
        	int len=objValueStr.length();
        	if(startInt>endInt||startInt>len){
        		return "";
        	}else if(endInt>len){
        		endInt=len-1;
        	}else if(startInt<1){
        		startInt=1;
        	}
        	return  objValueStr.substring(startInt-1,endInt);
         }else
        	return  objValueStr;
    }
    private String formatStringPrex(String key){
   	 Pattern pattern=Pattern.compile(this.lenthPatternString);
   	 Matcher matcher = pattern.matcher(key);
   	 String matchValue=null;
        while (matcher.find())
        {
           matchValue=matcher.group();
            break;
        }
        
      int endIndex=key.indexOf(',');
      if(matchValue==null){
    	  if(endIndex!=-1){
    		  return key.substring(0,endIndex);
    	  }else
    		  return key;
      }else{
    	  return key.substring(0,endIndex);
      }
    
   }
    public String putDateParam(String singleContent){
	if(singleContent.indexOf("#")==-1){
       	 return singleContent;	
     }
	if(singleContent.indexOf(this.chinaDate)!=-1){
		singleContent=singleContent.replaceAll(this.chinaDate,DateUtils.getSysDate("yyyy年MM月dd日"));
	}
	if(singleContent.indexOf(this.currentDate)!=-1){
		singleContent=singleContent.replaceAll(this.currentDate,DateUtils.getSysDate("yyyy-MM-dd"));
	}
	if(singleContent.indexOf(this.currentYear)!=-1){
		singleContent=singleContent.replaceAll(this.currentYear,DateUtils.getSysDate("yyyy"));
	}
	if(singleContent.indexOf(this.currentMonth)!=-1){
		singleContent=singleContent.replaceAll(this.currentMonth,DateUtils.getSysDate("MM"));
	}
	if(singleContent.indexOf(this.currentDay)!=-1){
		singleContent=singleContent.replaceAll(this.currentDay,DateUtils.getSysDate("dd"));
	}
	return singleContent;
    }
   public String generateMultil(String content, Object entity, Map data) throws OperationExecutionException {
       	String singleContent=this.generate(content,entity,data);
       
       	//System.out.println("singlContent is:"+singleContent);
       	String mutilContent=this.getRepeatContent(entity,putDateParam(singleContent),data);
       	//System.out.println("mutilContent is:"+mutilContent);
        return mutilContent;
    }
   public String generateMultilForBatch(String content, Object entity, Map data) throws OperationExecutionException {
      	String singleContent=this.generate(content,entity,data);
      
      	//System.out.println("singlContent is:"+singleContent);
      	String mutilContent=this.getRepeatContent(entity,putDateParam(singleContent),data);
      	//System.out.println("mutilContent is:"+mutilContent);
       return mutilContent;
   }
   /*public String getRepeatContent(Object entity,String content,Map data){
	   
       
   	
   	
     	List mutilparas=this.findMutilParameterNames(content);//所有变量值(分组的)一个<repeat>为一个元素
 
       StringBuffer replacementStringBuffer = new StringBuffer();
       
   	Pattern mutilP=Pattern.compile(this.repeatPatternString);
	Matcher mutilM=mutilP.matcher(content);
  
    List resultList=null;
    int maxSize=0;
    int currentSize=0;
    Map resultMap=new HashMap();

    int i=0;
    boolean fined=false;
    while(mutilM.find()){
		maxSize=0;
		currentSize=0;
		resultList=null;
		i=0;
		fined=true;
    		String repeatStr=mutilM.group();
    	  // System.out.println("doing:"+repeatStr);
    		//处理该<repeat></repeat>
    		//获取该<repeat></repeat>中的所有变量列表
    		List parasList=(List)mutilparas.get(i++);

    		Iterator it=parasList.iterator();
          	 while(it.hasNext()){
               	String columnName=(String)it.next();
               	
               	
               	String proName=columnName.substring(2,columnName.length()-2);
                String prefixProName=formatStringPrex(proName);
               	Object value=this.getValue(prefixProName,entity);
           	    
    
               	
               	String nextName=this.getCurrentName(prefixProName,false);
               	if(value instanceof Set){
               		Iterator item=((Set)value).iterator();
               		currentSize=((Set)value).size();
               		resultList=new ArrayList(currentSize);
               		if(currentSize>maxSize){
               			maxSize=currentSize;
               		}
               		while(item.hasNext()){
               			Object itemValue=item.next();
               			Object itemV=this.getValue(nextName,itemValue);	
               		   if(itemV!=null)
               			   {
               			       resultList.add(this.formatStringValue(columnName,itemV));
               			   }
               		   else
               			   resultList.add(" ");
               		}
                    }
               	else{
               		resultList=new ArrayList(1);
               		if(value!=null)
               		    resultList.add(value.toString());
               		else
               			resultList.add(" ");
               	   if(1>maxSize){
           			   maxSize=1;
           		   }
               	}
               	 resultMap.put(columnName,resultList);
               }
          	 //加入元素最个数
          	resultMap.put("maxSize",String.valueOf(maxSize));
                // 获取替换后的值
        	String result=this.replaceRepeat(resultMap,repeatStr,parasList);
        	//System.out.println("result:"+result);
    		mutilM.appendReplacement(replacementStringBuffer,result);
    }
    mutilM.appendTail(replacementStringBuffer);
   if(fined)
    return replacementStringBuffer.toString();   	
   else
	  return content;
   }*/
   public String getRepeatContent(Object entity,String content,Map data){
	   
       
	   	
	   	
    	List mutilparas=this.findMutilParameterNames(content);//所有变量值(分组的)一个<repeat>为一个元素
    
      StringBuffer replacementStringBuffer = new StringBuffer();
      
  	Pattern mutilP=Pattern.compile(this.repeatPatternString);
	Matcher mutilM=mutilP.matcher(content);
 
   List resultList=null;
   int maxSize=0;
   int currentSize=0;
   Map resultMap=new HashMap();
 
   int i=0;
   boolean fined=false;
   while(mutilM.find()){
		maxSize=0;
		currentSize=0;
		resultList=null;
		i=0;
		fined=true;
   		String repeatStr=mutilM.group();
   	  // System.out.println("doing:"+repeatStr);
   		//处理该<repeat></repeat>
   		//获取该<repeat></repeat>中的所有变量列表
   		List parasList=(List)mutilparas.get(i++);

   		Iterator it=parasList.iterator();
         	 while(it.hasNext()){
              	String columnName=(String)it.next();
              	 if (data!=null&&data.containsKey(columnName))
                 { 
                 	
                     
                      Object replacementValue =  data.get(columnName);
                     
                     if(replacementValue instanceof List){
                    	 resultMap.put(columnName,replacementValue);
                    	 int size=((List)replacementValue).size();
                    	 //String maxSizeStr=(String)resultMap.get("maxSize");
                    	 if(maxSize<size){
                    		 maxSize=size;
                    	 }else if(1>maxSize){            
                    			 maxSize=1;
                    	 }
                     }
                     continue;
                 }
              	
              	String proName=columnName.substring(2,columnName.length()-2);
                String prefixProName=formatStringPrex(proName);
              	Object value=this.getValue(prefixProName,entity);

              	String nextName=this.getCurrentName(prefixProName,false);
              	if(value instanceof Set){
              		Iterator item=((Set)value).iterator();
              		currentSize=((Set)value).size();
              		resultList=new ArrayList(currentSize);
              		if(currentSize>maxSize){
              			maxSize=currentSize;
              		}
              		while(item.hasNext()){
              			Object itemValue=item.next();
              			Object itemV=this.getValue(nextName,itemValue);	
              		   if(itemV!=null)
              			   {
              			       resultList.add(this.formatStringValue(columnName,itemV));
              			   }
              		   else
              			   resultList.add(" ");
              		}
                   }
              	else{
              		resultList=new ArrayList(1);
              		if(value!=null)
              		    resultList.add(value.toString());
              		else
              			resultList.add(" ");
              	   if(1>maxSize){
          			   maxSize=1;
          		   }
              	}
              	 resultMap.put(columnName,resultList);
              }
         	 //加入元素最个数
         
         		resultMap.put("maxSize",String.valueOf(maxSize));
               // 获取替换后的值
       	String result=this.replaceRepeat(resultMap,repeatStr,parasList);
       	//System.out.println("result:"+result);
   		mutilM.appendReplacement(replacementStringBuffer,result);
   }
   mutilM.appendTail(replacementStringBuffer);
  if(fined)
   return replacementStringBuffer.toString();   	
  else
	  return content;
  }
    /**
     *  content要求是:<repeat></repeat>
     *  paras 是变量列表
     *  resultMap (变量名,值列表)
     * @param resultMap
     * @param content
     * @param paras
     * @return 返回替换后结果<repeat>实际数</repeat>
     */
    private String replaceRepeat(Map resultMap,String content,List paras){
    	int maxSize=Integer.valueOf((String)resultMap.get("maxSize")).intValue();
    	if(paras==null||paras.size()==0||resultMap==null||resultMap.size()==0){
    		return content;
    	}
    	if(content.length()<=11){
    		return "";
    	}
    	String copycontent=content.substring(5,content.length()-6);
    	String currentContent;
    	String result="";
    	for(int i=0;i<maxSize;i++){
    		
    		currentContent=new String(copycontent);
           for(int j=0;j<paras.size();j++){
        	  String columName=(String)paras.get(j);
        	  List itemList=(List)resultMap.get(columName);
        	  String contentStr=" ";
        	  if(itemList.size()>=maxSize)
        	     {
        		    Object obj=itemList.get(i);
        		    if(obj!=null)
        		        contentStr=obj.toString();
        		    else
        		        contentStr=" ";
        	     }

        	    String propName=columName.substring(2,columName.length()-2);
        	    currentContent=currentContent.replaceAll("\\{\\{"+propName+"\\}\\}",contentStr);
             }
           result=result+"\n"+currentContent;
    	}
    	if(maxSize==0)
    		return copycontent;
    	else
    	   return result;
    	
    	
    }
    private String getCurrentName(String columnName,boolean start){
    	if(columnName==null){
    		return null;
    	}
    	int index=columnName.indexOf('.');
    	if(index!=-1){
    		if(start){
    			return columnName.substring(0,index);
    		}
    		else
    			return columnName.substring(index+1);
    	}
    	return columnName;
    }
    /***
     * 从实体中获取值columnName的值(迭代查找)
     * @param columnName
     * @param entity
     * @return
     */
    public Object getValue(String columnName,Object entity){
    	if(entity==null)
    		return null;
    	GenericBean obj=new GenericBean(entity);
    	String proName=null;
    	int index=columnName.indexOf('.');
    	if(index!=-1)
    	  proName=columnName.substring(0,columnName.indexOf('.'));
    	else
    	  proName=columnName;
    	Object value=obj.safeGetPropertyValue(proName);
    	if(value instanceof Set||value instanceof List){
    		return value;
    	} else if(index==-1){
    		return value;
    	}
    	
    	return getValue(columnName.substring(index+1),value);
    }
    public String generate(String content, Map entity, Map data) throws OperationExecutionException {
    	
    	if (data == null)
            data = new Properties();
        
        StringBuffer replacementStringBuffer = new StringBuffer();
        String replacementValue; 
        String replacementKey;
        
        
        
       // String patternString = "\\[{2}(.[^\\]{2}]*)\\]{2}";
        Pattern pattern = Pattern.compile(this.patternString);
        Matcher matcher;
        if(content ==null){
        	matcher = pattern.matcher("");
        }else{
        	matcher = pattern.matcher(content);
        }

        while (matcher.find())
        {
             replacementKey = matcher.group().substring(2,matcher.group().length()-2);
        	//replacementKey = matcher.group();
            try
            {
                if (data.containsKey(replacementKey))
                    replacementValue = (String) data.get(replacementKey);
                else
                    {
                	    
                	    //Object et=entity.get(replacementKey.substring(0,replacementKey.indexOf('.')));
                	    replacementValue = BeanUtils.getProperty(entity, replacementKey);
                    }
                
                if (replacementValue != null)
                    matcher.appendReplacement(replacementStringBuffer, replacementValue);
                else
                    matcher.appendReplacement(replacementStringBuffer, " ");
            }
            catch (IllegalArgumentException illegalArgumentException)
            {
                replacementValue = null;
            }
            catch (NoSuchMethodException noSuchMethodException)
            {
                replacementValue = null;
            } catch (IllegalAccessException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			} catch (InvocationTargetException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}      
           
        }
        matcher.appendTail(replacementStringBuffer);
        
    	return replacementStringBuffer.toString();
    }
    
    public String getMultiContent(String content)
    {
    	String patterStr = "\\{{2}(.[^\\}{2}]*)\\}{2}";
        Pattern pattern = Pattern.compile(patterStr);
        Matcher matcher;
        matcher = pattern.matcher(content);
        String repeateDoc = "";
        //暂时假设需要重复的部分是集中在一起的,中间没有不需要重复的部分
        while(matcher.find())
        {
        	 repeateDoc = matcher.group();
        }
        return repeateDoc;
    }
    /* (non-Javadoc)
     * @see workbench.function.content.entities.interfaces.ContentTemplateInterface#getParameterNames(workbench.function.content.entities.ContentTemplate)
     */
    public List findParameterNames(ContentTemplate contentTemplate) throws OperationExecutionException {
        ArrayList parameterNameList = new ArrayList();
        String replacementKey;
       // String patternString = "\\[{2}(.[^\\]{2}]*)\\]{2}";
        Pattern pattern = Pattern.compile(this.patternString);
        Matcher matcher = pattern.matcher(contentTemplate.getContentTemplateDocument());
        while (matcher.find())
        {
            replacementKey = matcher.group();//.substring(2,matcher.group().length()-2);
            parameterNameList.add(replacementKey);
        }
        return parameterNameList;
    }
    /**
     * 单次替换的变量列表
     * @param content
     * @return
     * @throws OperationExecutionException
     */
    public List findParameterNames(String content) throws OperationExecutionException {
        ArrayList parameterNameList = new ArrayList();
        String replacementKey;
        
        //String patternString = "\\[{2}(.[^\\]]*)\\]{2}";
        Pattern pattern = Pattern.compile(this.patternString);
       // String content=content.
        Matcher matcher = pattern.matcher(content);
        while (matcher.find())
        {
            replacementKey = matcher.group();//.substring(2,matcher.group().length()-2);
            parameterNameList.add(replacementKey);
        }
        return parameterNameList;
    }
    /**
     * 重复内容的变量列表
     * @param content
     * @return
     * @throws OperationExecutionException
     */
    public List findMParameterNames(String content) throws OperationExecutionException {
        ArrayList parameterNameList = new ArrayList();
        String replacementKey;
        //String patternString = "\\{{2}(.[^\\}{2}]*)\\}{2}";
        String patternString = "\\{{2}(.[^\\}]*)\\}{2}";
        Pattern pattern = Pattern.compile(patternString);
       // String content=content.
        Matcher matcher = pattern.matcher(content);
        while (matcher.find())
        {
            replacementKey = matcher.group();//.substring(2,matcher.group().length()-2);
            parameterNameList.add(replacementKey);
        }
        return parameterNameList;
    }

    /**
     * List 
     *    List1([[fieldName1]],[[fieldName2]])---><repeat></repeat>
     *    List2([[fieldName1]],[[fieldName2]])----><repeat></repeat>
     */
    public List findMutilParameterNames(String content) throws OperationExecutionException {
    //	Pattern mutilP=Pattern.compile("<Repeat>(.[^(</\1>)]*)</Repeat>");
    	Pattern mutilP=Pattern.compile(this.repeatPatternString);
   	                               
    	Matcher mutilM=mutilP.matcher(content);
        List multiList=new ArrayList();
        
        while(mutilM.find()){
        		String repeatStr=mutilM.group();
        		multiList.add(this.findMParameterNames(repeatStr));
        }
        
       
        return multiList;
    }
    /**
     * List
     *     (String)---><repeat></repeat>
     *     (String)---><repeat></repeat>
     * @param content
     * @return
     * @throws OperationExecutionException
     */
    public List findOnlyMutilParameterNames(String content) throws OperationExecutionException {
    	//Pattern mutilP=Pattern.compile("<Repeat>(.[^(</\1>)]*)</Repeat>");
    	Pattern mutilP=Pattern.compile(this.repeatPatternString);
    	Matcher mutilM=mutilP.matcher(content);
        List multiList=new ArrayList();
        
        while(mutilM.find()){
        		String repeatStr=mutilM.group();
        		multiList.add(repeatStr);
        }
        
       
        return multiList;
    }
    public  List getAllParamNames(String content){
    	List sList=findParameterNames(content);
    	List mList=findMParameterNames(content);
    	List rList=null;
    	
    	if(sList!=null&&mList!=null){
    		sList.addAll(mList);
    		rList=sList;
    	}else if(sList!=null&&mList==null){
    		rList=sList;
    	}else{
    		rList=mList;
    	}
    	List resultList=new ArrayList(rList.size());
    	for(int i=0;i<rList.size();i++){
    		String para=(String)rList.get(i);
    		resultList.add(para);
    	}
    	
    	return resultList;
    	
    }
    public  static String removeSubfix(String str,String objAlias){
    	String result=str.substring(2,str.length()-2); 
    	boolean isSingle=str.startsWith("[[");
       
    	int index=result.indexOf(',');
    	if(index!=-1){
    		if(isSingle)
    		   return objAlias+"."+result.substring(0,index);
    	}else if(isSingle){
    		return objAlias+"."+result;
    	}
    	return result;
    }
    public  static String removeSubfix(String str){
    	String result=str.substring(2,str.length()-2); 
    	int index=result.indexOf(',');
    	if(index!=-1){
    		   return result.substring(0,index);
    	}
    	return result;
    }
    public static void toBeDel(String args[]){
         ContentManager cm=new ContentManager();
         String c="尊敬的VIP客户[[customer.custlname]] 您好"+
         "，您的((R))卡号为{{accounts.crdnbr,12,16}}的信用卡已经拖欠{{accounts.acctolamt}}元((/R))，"+
         "请于近日内还清钱款，谢谢合作，银行卡中心";
         List list= cm.findParameterNames(c);
    	 for(int i=0;i<list.size();i++){
    		 System.out.println(list.get(i));
    	 }
    	 list=cm.findMParameterNames(c);
    	 
    	 for(int i=0;i<list.size();i++){
    		 System.out.println(list.get(i));
    	 }
 
//    	String patternString = "\\[{2}(.[^\\]{2}]*)\\]{2}";
//        Pattern pattern = Pattern.compile(patternString);
//        pattern=Pattern.compile("d");
//        Matcher matcher=pattern.matcher("aab");
//    	ContentManager ct=new ContentManager();
//    	String patternString = "\\[{2}(.[^\\]]*)\\]{2}";
//    	String pa=",[0-9]{1,5},[0-9]{1,5}";
//        Pattern pattern = Pattern.compile(pa);
//        String test1="[[customer.custmaddr1]] [[customer.custmaddr2]] [[{{2222]] [[111]]";
//        String test2="aaaa,1,2,1,2";
//        Matcher matcher = pattern.matcher(test2);
//        System.out.println(matcher.matches());
//        while (matcher.find())
//        {
//            System.out.println(matcher.group());
//            //parameterNameList.add(replacementKey);
//        }
//        System.out.println("key:a,1,2:value:hello");
//        System.out.println("result="+ct.formatStringValue("a,1,2","hello"));
//        System.out.println("key:a,13,2:value:hello");
//        System.out.println("result="+ct.formatStringValue("a,13,2","hello"));
//        System.out.println("key:a,1,20:value:hello");
//        System.out.println("result="+ct.formatStringValue(",1,20","hello"));
//        System.out.println("key:a,-1,2:value:hello");
//        System.out.println("result="+ct.formatStringValue("123,1,2","hello"));
//        System.out.println("key:a,2,2:value:hello");
//        System.out.println("result="+ct.formatStringPrex("qwerr ,2,2"));
//        String repeatPatternString="\\(\\(R\\)\\)(.[^(</\1>)]*)\\(\\(/R\\)\\)";
//        Pattern mutilP=Pattern.compile(repeatPatternString);
//    	Matcher mutilM=mutilP.matcher("  sss((R))222((/R))1((R))1111111((/R)),,,www");
//        List multiList=new ArrayList();
//        
//        while(mutilM.find()){
//        		String repeatStr=mutilM.group();
//        		System.out.println(repeatStr);
//        		
//        }
      /*  Pattern p = Pattern.compile("cat");
        Matcher m = p.matcher("one cat two cats in the yard");
        StringBuffer sb = new StringBuffer();
        while (m.find()) {
            m.appendReplacement(sb, "dog");
        }
        m.appendTail(sb);
        System.out.println(sb.toString());
*/
    }

    public Object get(String entityClassName, String id)  {

        try
        {
            if (entityClassName.equals("Content"))
                return EntityManager.get(Content.class, id);
            else if (entityClassName.equals("ContentTemplate"))
                return EntityManager.get(ContentTemplate.class, id);
            else if (entityClassName.equals("ContentType"))
                return EntityManager.get(ContentType.class, id);
            else
            	return null;
            	//throw new OperationExecutionException("Entity class '" + entityClassName + "' supported by ContentService");
        }
        catch (Exception e)
        {
            throw Exceptions.source(e);
        	//throw new OperationExecutionException(exception.getMessage(), exception);
        }
    }
    
   
    public String parseEmailTemplate(String template, Map input){
		String result=template;
		Iterator it = input.keySet().iterator();

		while(it.hasNext()){
			String key = (String)it.next();
			String value = (String)input.get(key);
			result= StringUtils.replace(result,key,value);
		}
		return result;
	}
    public List findContentByEntityID(String entityid,String entityType)
    {
    	String[] parameters=new String[2];
    	parameters[0]=entityid;
    	parameters[1]=entityType;
     return  ContentTemplateHandler.getInstance().findContentByEntityID(entityid,entityType);
    
    }
    public List findContentTemplatesByContentType(String contentTypeId)
    {
    	String ql = "from ContentTemplate template where template.type.id = ?";
    return	ContentTemplateHandler.getInstance().findContentTemplatesByContentType(contentTypeId);
    	//return getHibernateTemplateEx().findByHQL(ql,contentTypeId);
    }
    /*
     * 查询contentTemplat
     * 条件：contentttypeId
     * 返回：List(contenttemplateId,contenttempalatename)
     * 
     */
    public List findCTByCTTypeID(String ctTypeId)
    {
    	String[]para=new String[1];
    	para[0]=ctTypeId;
    	List typeIDList=new ArrayList();
    	typeIDList=ContentTemplateHandler.getInstance().findCTByCTTypeID(ctTypeId);
    	return typeIDList;
    }
    /*
     * 查询contentTemplate的内容:document
     * 条件：contentId
     * 返回：String contentTemplate's document
     * 
     */
    public String findCT_ContentByCTID(String ctId)
    {
    	String[]para=new String[1];
    	para[0]=ctId;
    	return ContentTemplateHandler.getInstance().findCT_ContentByCTID(ctId);
    	//return getHibernateTemplateEx().findByNamedQuery_Str("getContentTemplateByID",para);
    }

}
