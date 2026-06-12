package net.atos.wcs.logger;

import java.util.Date;
import java.util.Map;

import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.utils.DateUtils;
import net.atos.wcs.entity.log.MaintainHistory;

public class MaintainLogger {
	
	public static final String NEW="新增";
	public static final String DELETE="删除";
	public static final String UPDATE="更新";
	
	public static final String POSITION="岗位管理";
	public static final String USER="用户管理";
	
	private String operator;
	private String modelType;
	
	public MaintainLogger(String operator,String modelType){
		this.operator=operator;
		this.modelType=modelType;
	}
	
	
	public void recordDel(String recordId){
		
		String content="删除记录【"+recordId+"】";
		String operateType=DELETE;
		saveRecord(operateType,content);
	}
	
	public void recordNew(String recordId){
		
		String content="新增记录【"+recordId+"】";
		String operateType=NEW;
		saveRecord(operateType,content);
	}
	
	/*
	public void recordUpdate(Map<String,String> map){
		
	}
	*/
	
	private void saveRecord(String operateType,String content){
		MaintainHistory mh=new MaintainHistory();
		mh.setModleType(this.modelType);
		mh.setOperateType(operateType);
		mh.setOperator(this.operator);
		mh.setOperateTime(DateUtils.getSysDate());
		mh.setContent(content);
		
		HibernateTemplateEx.getInstance().save(mh);
	}
}
		

