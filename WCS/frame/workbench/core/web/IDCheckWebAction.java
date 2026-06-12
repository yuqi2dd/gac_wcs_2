package workbench.core.web;


import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.metadata.ClassMetadata;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityTypeConverter;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.java.util.GenericBean;


public class IDCheckWebAction extends WebContext{
	 public Object actCheckID(){

		   String className=request("className").stringValue();
		   ClassMetadata meta= HibernateTemplateEx.getInstance().getClassMetadata(className);
		   boolean isComponent=meta.getIdentifierType().isComponentType();
		
		   List proName=null;
		  
		   String select="select 1 from "+className+" o ";
		   String where=" where ";
		
		   if(!isComponent){
			   where=" where id=?";
			   select="select 1 from "+className;
			   proName=new ArrayList(1);
			   proName.add(request("id").stringValue());
		   }
		   else
		   { 
			   Class idclazz=meta.getIdentifierType().getReturnedClass();
			   Field pds[]=idclazz.getDeclaredFields();
			   proName=new ArrayList(pds.length);
			   for(int i=0;i<pds.length;i++){
				   proName.add(pds[i].getName());
			   }
			   for(int i=0;i<proName.size();i++){
		   
			   
			   String columName=(String)proName.get(i);
			   where=where+" o.id."+columName+"=? and ";
			   //paras.add(request(columName).stringValue());
			   proName.set(i,request(columName).stringValue());
		        }
			   if(where.endsWith(" and ")){
					  where=where.substring(0,where.lastIndexOf(" and "));
				}
		   }
		  
		   SQL hql=new SQL(select+where,proName); 
		   boolean isYes=HibernateTemplateEx.getInstance().existsByHQL(hql);
		   if(isYes)
			   setTransientVar("ajaxString","Y");
		   else
			   setTransientVar("ajaxString","N");
	       return success();	   	   
	   }
//   public Object actCheckID(){
//	   String key=request("keyValue").stringValue();
//	   String className=request("className").stringValue();
//	   SQL hql=SQL.begin().sql("select 1 from "+className+" where id=?",key).end();
//	   boolean isYes=HibernateTemplateEx.getInstance().existsByHQL(hql);
//	   if(isYes)
//		   setTransientVar("isYes","Y");
//       return success();	   
//   }
   public GenericBean wrapBean(Object entity) {
		GenericBean bean = new GenericBean(entity);
		bean.setTypeConverter(new EntityTypeConverter(
				HibernateTemplateEx.getInstance().getSessionFactory()));
		return bean;
	}

   public Object actCheckPKID(){
	   String key=request("keyValue").stringValue();
	   String keys[]=key.split(",");
	   String[] columns=null;
	   String className=request("className").stringValue();
	   ClassMetadata meta= HibernateTemplateEx.getInstance().getClassMetadata(className);
	   String select="select 1 from "+className+" o ";
	   String where=" where ";
	   List paras=new ArrayList(keys.length);
	   for(int i=0;i<keys.length;i++){
		   columns=keys[i].split("=");
		   where=where+" o."+columns[0]+"=? and ";
		   paras.add(columns[1]);
	   }
	  if(where.endsWith(" and ")){
		  where=where.substring(0,where.lastIndexOf(" and "));
	  }
	   SQL hql=new SQL(select+where,paras);
	   
	   boolean isYes=HibernateTemplateEx.getInstance().existsByHQL(hql);
	   if(isYes)
		   setTransientVar("isYes","Y");
       return success();	   
   }

}
