package workbench.functions.report.printer;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import net.sf.jasperreports.engine.JRDataSource;
import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperPrintManager;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.view.JasperViewer;
import workbench.core.xml.dom4j.Dom4jUtils;
import workbench.functions.report.CoreReport;
import workbench.functions.report.PrintException;
import workbench.functions.report.ReportDetail;
import workbench.functions.report.util.JasperComplieManagerUtil;

/**
 * JasperReport 打印器 - 负责打印及预览
 *
 */
public class JRPrinter extends JasperPrint {
    private static JRPrinter singletonInstance;

    private JRPrinter() {
    }

    /**
     * 获取单实例
     *
     * @return Printer
     */
    public static JRPrinter getInstance() {
        if (singletonInstance == null) {
            singletonInstance = new JRPrinter();
        }

        return singletonInstance;
    }

    /**
     * 打印
     *
     * @param report 报表
     *
     * @throws PrintException 如果报表生成或打印时出现异常
     */
    public void print(CoreReport report) throws PrintException {
        try {
        	JasperPrintManager.printReport(build(report), true);
        } catch (JRException e) {
            throw new PrintException(e);
        }
    }
    /**
     * 打印pdf输出
     *
     * @param report 报表
     * @param pdfFileName pdf目标文件名
     *
     * @throws PrintException 如果报表生成或打印时出现异常
     */
    public void prinToPdfFile(CoreReport report,String pdfFileName) throws PrintException {
        try {
        	JasperExportManager.exportReportToPdfFile(build(report),pdfFileName);
        } catch (JRException e) {
            throw new PrintException(e);
        }
    }
    
    public void printToPdfStream(CoreReport report, OutputStream out) throws PrintException{
    	try{
        	JasperExportManager.exportReportToPdfStream(build(report),out);  		
    	}catch(JRException e){
    		throw new PrintException(e);
    	}
    }
    
    public void printToPdfStream(String templateFile,List datalist, OutputStream out) throws PrintException{
    	try{
    		
    		//JasperFillManager.fillReport(jasperReport, jrHeader, jrDetail);
    		JasperPrint jasperprint=this.build(datalist,templateFile);
    		
    		//JasperExportManager.exportReportToPdfStream(build(report),out); 
        	JasperExportManager.exportReportToPdfStream(jasperprint,out);  		
    	}catch(JRException e){
    		throw new PrintException(e);
    	}
    }
    public void printToPdfStream(String templateFile,List datalist,Map titleMap, OutputStream out) throws PrintException{
    	try{
    		
    		//JasperFillManager.fillReport(jasperReport, jrHeader, jrDetail);
    		JasperPrint jasperprint=this.build(datalist,templateFile);
    		
    		//JasperExportManager.exportReportToPdfStream(build(report),out); 
        	JasperExportManager.exportReportToPdfStream(jasperprint,out);  		
    	}catch(JRException e){
    		throw new PrintException(e);
    	}
    }
    public void printToPdfStream_UTF8(String templateFile,List datalist, OutputStream out) throws PrintException{
    	try{
    		
    		//JasperFillManager.fillReport(jasperReport, jrHeader, jrDetail);
    		//File file=new File(templateFile);
    	  	String xmlContent=Dom4jUtils.loadFromClassPath(templateFile).getDocument().asXML();
    	  	
    		JasperPrint jasperprint=this.buildFromJRbase(datalist,xmlContent);
    	     //JasperPrint jasperprint=this.build(datalist,templateFile);
    		
    		//JasperExportManager.exportReportToPdfStream(build(report),out); 
        	JasperExportManager.exportReportToPdfStream(jasperprint,out);  		
    	}catch(JRException e){
    		throw new PrintException(e);
    	}
    }
    public JasperPrint build(List datalist,String templateFile) throws JRException {
  
        
        JasperReport jasperReport = JasperCompileManager.compileReport(templateFile);
    
        JRDataSource _JRDataSource_Instance = null;
        if(datalist==null||datalist.size()==0)
        	_JRDataSource_Instance = new JREmptyDataSource();
        else
        	_JRDataSource_Instance = new JRDataSourceImpl(datalist);
          
        

        
        return JasperFillManager.fillReport(jasperReport, new HashMap(), _JRDataSource_Instance);
    }
    public JasperPrint build(List datalist,String templateFile,Map titleMap) throws JRException {
  
        
        JasperReport jasperReport = JasperCompileManager.compileReport(templateFile);
    
        JRDataSource _JRDataSource_Instance = null;
        if(datalist==null||datalist.size()==0)
        	_JRDataSource_Instance = new JREmptyDataSource();
        else
        	_JRDataSource_Instance = new JRDataSourceImpl(datalist,titleMap);
          
        

        
        return JasperFillManager.fillReport(jasperReport, new HashMap(), _JRDataSource_Instance);
    }

    /**
     * 预览
     *
     * @param report 报表
     *
     * @throws PrintException 如果报表生成时出现异常
     */
    public void preview(CoreReport report) throws PrintException {
        try {
            JasperViewer.viewReport(build(report), false);
        } catch (JRException e) {
            throw new PrintException(e);
        }
    }

    /**
     * 构建报表
     *
     * @param report 报表
     *
     * @return JasperPrint
     *
     * @throws JRException 如果构建报表时出现异常
     */
    private JasperPrint build(CoreReport report) throws JRException {
        final String templatePath = (String) report.getMeta("TemplatePath");
        final String templateFileName = report.getName();
        String templateFile=null;
        if(templatePath.indexOf(".xml")==-1){
        	  templateFile = templatePath + templateFileName;
        }else{
        	  templateFile=templatePath;
        }
        
        JasperReport jasperReport = JasperCompileManager.compileReport(templateFile);
        Map jrHeader = report.getHeaderMap();
        JRDataSource jrDetail = null;

        if (report.hasNoDetail()) {
            jrDetail = buildEmptyJRDataSource();
        }

        if (report.hasSingleDetail()) {
            jrDetail = buildJRDataSource(report.getPrimaryDetail());
        }

        if (report.hasMultiDetails()) {
            for (Iterator i = report.getMultiDetails().iterator(); i.hasNext();) {
                final ReportDetail reportDetail = (ReportDetail) i.next();
                final String detailTemplateFileName = reportDetail.getName();
                final String detailTemplateFile = templatePath +
                    detailTemplateFileName;

                JasperReport detailJReport = JasperCompileManager.compileReport(detailTemplateFile);
                jrHeader.put(reportDetail.getName() + "_TEMPLATE", detailJReport);

                jrDetail = buildJRDataSource(reportDetail);
                jrHeader.put(reportDetail.getName() + "_DATASOURCE", jrDetail);
            }

            jrDetail = buildEmptyJRDataSource();
        }

        return JasperFillManager.fillReport(jasperReport, jrHeader, jrDetail);
    }

    /**
     * 构建报表明细空数据源
     */
    private JRDataSource buildEmptyJRDataSource() {
        return buildJRDataSource(new ReportDetail("EMPTY"));
    }

    /**
     * 构建报表明细数据源
     *
     * @param detail 报表明细
     */
    private JRDataSource buildJRDataSource(ReportDetail detail) {
        return new JRDataSourceImpl(detail);
    }
    public JasperPrint buildFromJRbase(List datalist,String xmlContent) throws JRException {
    	  
    	InputStream input=null;
       try
       {
    	
    	input=new ByteArrayInputStream(xmlContent.getBytes("UTF-8"));
       }catch(Exception e){
    	   e.printStackTrace();
       }
       
       //DataInputStream datainput=new DataInputStream(input);
    	/*InputStream input=null;
    	try
    	{
            input=new FileInputStream("D:/KPI.xml");
    	}catch(Exception e)
    	{
    		e.printStackTrace();
    	}
    	*/
    	
        JasperReport jasperReport = JasperComplieManagerUtil.compileReport(input);
    
        JRDataSource _JRDataSource_Instance = null;
        if(datalist==null||datalist.size()==0)
        	_JRDataSource_Instance = new JREmptyDataSource();
        else
        	_JRDataSource_Instance = this.buildJRDataSource(datalist);
          
        

       // HashMap t=new HashMap();
       // t.put("c1","c1");
        return JasperFillManager.fillReport(jasperReport,new HashMap(), _JRDataSource_Instance);
    }
    private JRDataSource buildJRDataSource(List  detail) {
        return new JRDataSourceImpl_StringArray(detail);
    }
}

