package workbench.functions.common.web;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.web.DaoWebAction;
import workbench.entities.generated.ModelType;

public class ModelWebAction extends DaoWebAction{
	
	public Object actQuery(){
		
		super.actQuery();
		this.getModelType();
		
		return finish();
	}
	
	public Object actPageMoveNext(){
		super.actPageMoveNext();
		this.getModelType();
		
		return finish();
	}
	
	public Object actPageMovePrev(){
		
		super.actPageMovePrev();
		this.getModelType();
		
		return finish();
	}
	
	public Object actPageMoveTo(){
		super.actPageMoveTo();
		this.getModelType();
		
		return finish();
		
	}
	
	private void getModelType(){
		SQL sql = SQL.begin().sql("select o from ModelType o").end();
		List list = HibernateTemplateEx.getInstance().findByHQL(sql);
		Map<String, ModelType> modelTypeMap = new HashMap<String, ModelType>();
		for(Iterator it=list.iterator();it.hasNext();){
			ModelType m = (ModelType)it.next();
			modelTypeMap.put(m.getModelTypeId(), m);
		}
		this.setTransientVar("modelTypeMap", modelTypeMap);
	}

}
