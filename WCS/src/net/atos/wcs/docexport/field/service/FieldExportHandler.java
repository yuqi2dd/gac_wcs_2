package net.atos.wcs.docexport.field.service;

import java.util.HashMap;
import java.util.Map;

import net.atos.wcs.docexport.BasicDocGenerator;
import net.atos.wcs.docexport.IDocumentGenerator;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.BeanLoader;

public class FieldExportHandler extends EntityDao {
	
	public static final String DOC_FILE_PATH = "FieldExport";
	static FieldExportHandler _instance = new FieldExportHandler();
	
	public static FieldExportHandler getInstance() {
		if (BeanLoader.containsBean(FieldExportHandler.class))
			return (FieldExportHandler) BeanLoader.getBean(FieldExportHandler.class);
		else {
    		_instance.setHibernateTemplate(HibernateTemplateEx.getInstance());
    		_instance.setJdbcTemplate((JdbcTemplateEx.getInstance()));
			return _instance;
		}
	}
	
	private static Map<String, String> DOC_TYPE_MAP = 
		new HashMap<String, String>();

	static {
		DOC_TYPE_MAP.put("SUA_0001", "≤π≥‰–≠“È");

	}
	public static Map<String, String> getDocType(){
		return DOC_TYPE_MAP;
	}
	public static IDocumentGenerator getDocGenerator(String docType){
		return new BasicDocGenerator();
	}

}
