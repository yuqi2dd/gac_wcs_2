/**
 * 
 */
package workbench.apps.css.functions.field.service.interfaces;

import java.io.File;
import java.util.Map;

/**
 * @author kevinwong
 *
 */
public interface IDocumentGenerator {
	public void generateDocx(File templateFile, Map<String, Object> contents, File destFile) throws Exception;
	public Map<String, Object> generateContents(Map<String, Object> params) throws Exception;
	public File getTemplateFile(String templateId) throws Exception;
	public File getDestFile(String path, String FileName) throws Exception;
}
