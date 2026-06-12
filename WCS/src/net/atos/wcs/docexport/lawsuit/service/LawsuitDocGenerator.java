package net.atos.wcs.docexport.lawsuit.service;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

import workbench.core.services.EntityManager;
import net.atos.wcs.docexport.BasicDocGenerator;
import net.atos.wcs.docexport.ContentMapGenerator;

public class LawsuitDocGenerator extends BasicDocGenerator {
	@Override
	public Map<String, Object> generateContents(Map<String, Object> params) throws Exception{
		
		String caseId=(String)params.get("caseId");
		String docType=(String)params.get("docType");
		ContentMapGenerator generator=new ContentMapGenerator(caseId);
		return generator.getContentMapByDocType(docType);
	}
}
