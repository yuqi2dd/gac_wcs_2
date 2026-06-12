package workbench.functions.report.util;

import java.io.InputStream;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.design.JasperDesign;
import net.sf.jasperreports.engine.xml.JRXmlLoader;

public class JasperComplieManagerUtil {
	  public static JasperReport compileReport(InputStream inputStream)
      throws JRException
  {
      JasperDesign jasperDesign = JRXmlLoader.load(inputStream);
      jasperDesign.setLanguage("java");
      return JasperCompileManager.compileReport(jasperDesign);
  }
}
