<%@ page import="net.sf.jasperreports.engine.*" %>
<%@ page import="java.util.*" %>
<%@ page import="java.io.*" %>
<%@ page import="java.lang.Exception" %>
<%@ page import="net.sf.jasperreports.engine.export.JRXlsExporterParameter"%>
<%@ page import="net.sf.jasperreports.engine.export.JRXlsExporter"%>
<%@ page import="workbench.functions.report.services.*" %>

<%
	JasperReport jasperReport = (JasperReport)request.getAttribute("jasperReport");
	Map params = (Map)request.getAttribute("params");
	ServletOutputStream ouputStream =null;
//	Connection conn=(Connection)request.getAttribute("conn");
	try{
    // fill
   JasperPrint jasperPrint = JasperFillManagerProxy.fillReport(jasperReport,params);
   //excel export
	ByteArrayOutputStream oStream = new ByteArrayOutputStream();
	JRXlsExporter exporter = new JRXlsExporter();
	exporter.setParameter(JRExporterParameter.JASPER_PRINT, jasperPrint);
    exporter.setParameter(JRExporterParameter.OUTPUT_STREAM, oStream);
    exporter.setParameter(JRXlsExporterParameter.IS_REMOVE_EMPTY_SPACE_BETWEEN_ROWS,Boolean.TRUE);
    exporter.setParameter(JRXlsExporterParameter.IS_ONE_PAGE_PER_SHEET,Boolean.FALSE);
    exporter.setParameter(JRXlsExporterParameter.IS_WHITE_PAGE_BACKGROUND,Boolean.TRUE);
    exporter.setParameter(JRXlsExporterParameter.IS_DETECT_CELL_TYPE,Boolean.TRUE); //add by Jenny
    exporter.exportReport();
   byte[] bytes = oStream.toByteArray();
   if(bytes != null && bytes.length > 0) {
    response.reset();
    response.setContentType("application/vnd.ms-excel");
    response.setHeader("Content-disposition","attachment;filename=report.xls");
    response.setContentLength(bytes.length); 
    ouputStream = response.getOutputStream(); 
    ouputStream.write(bytes,0,bytes.length); 
    ouputStream.flush(); 
   }else{
    out.print("bytes were null!");
   }
 //  if(conn!=null)
//	   conn.close();
   }catch(Exception ex){
	out.print("Jasper Output Error:"+ex.getMessage());
  }finally{
   if(ouputStream!=null)
        ouputStream.close();
  }
%>


