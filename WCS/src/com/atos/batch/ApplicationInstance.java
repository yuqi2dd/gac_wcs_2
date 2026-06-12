package com.atos.batch;

import org.springframework.context.ApplicationContext;
import org.springframework.context.support.FileSystemXmlApplicationContext;

import workbench.functions.reui.helper.DroolsHelper;

public class ApplicationInstance {
	public static ApplicationContext ctx;
	
	public static void init() throws Exception{
		
		ApplicationInstance.ctx = new FileSystemXmlApplicationContext("classpath:/applicationContext.xml");
		//初始化规则
		DroolsHelper.deployAll();
	}
	public static ApplicationContext getApplicationContextInstance(){
		if(ApplicationInstance.ctx==null){
			ApplicationInstance.ctx = new FileSystemXmlApplicationContext("classpath:/applicationContext.xml");
		}
		return ApplicationInstance.ctx;
	}

}
