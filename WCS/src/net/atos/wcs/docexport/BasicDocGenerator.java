package net.atos.wcs.docexport;

import java.io.File;
import java.util.Map;

import workbench.apps.css.entities.generated.FormatTemplate;
import net.atos.wcs.docexport.IDocumentGenerator;
import workbench.core.services.EntityManager;
import workbench.utils.DocTemplateEntry;
import workbench.utils.Word2007Utils;

/**
 * @author kevinwong
 *         实现了获取模板文件(getTemplateFile)、获取目标文件(getDestFile)、生成目标文件(generateDocx
 *         )方法，需要请继承
 */

public class BasicDocGenerator implements IDocumentGenerator {

	public void generateDocx(File templateFile, Map<String, Object> contents,
			File destFile) throws Exception {
		Word2007Utils.replaceTemplatePlaceHolders(templateFile, contents,
				destFile);
	}

	public File getTemplateFile(String templateId) throws Exception {
		String templateFileName = ((FormatTemplate) EntityManager.get(
				FormatTemplate.class, templateId)).getTemplatePath();
		if (templateFileName == null || templateFileName.equalsIgnoreCase(""))
			throw new Exception("Template File Name has not been set:"
					+ templateId);
		File templateFile = DocTemplateEntry.getTemplateFile(templateFileName);
		return templateFile;
	}

	public File getDestFile(String path, String fileName) throws Exception {
		File filePath = new File(path);
		if (!filePath.exists()) {
			filePath.mkdirs();
		}
		return new File(path, fileName);
	}

	public Map<String, Object> generateContents(Map<String, Object> params)
			throws Exception {
		// TODO Auto-generated method stub

		String caseId = (String) params.get("caseId");
		String contractNo = (String) params.get("contractNo");
		String docType = (String) params.get("docType");
		if(contractNo != null && !"".equals(contractNo)){
			SMEContentMapGenerator SMEgenerator = new SMEContentMapGenerator(caseId,contractNo);
			return SMEgenerator.getContentMapByDocType(docType);
		}else{
			ContentMapGenerator	generator = new ContentMapGenerator(caseId);
			return generator.getContentMapByDocType(docType);
		}
		
	}

}
