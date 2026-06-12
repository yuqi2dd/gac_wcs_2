<%@ page import="net.sf.jasperreports.engine.*" %>
<%@ page import="net.sf.jasperreports.engine.export.*" %>
<%@ page import="net.sf.jasperreports.j2ee.servlets.*" %>
<%@ page import="workbench.functions.report.services.*" %>
<%@ page import="java.util.*" %>
<%@ page import="java.sql.*" %>
<%@ page import="java.io.Writer"%>
<%@ page import="java.io.IOException" %>

<%
	JasperReport jasperReport = (JasperReport)request.getAttribute("jasperReport");
	Map params = (Map)request.getAttribute("params");
//	Connection conn=(Connection)request.getAttribute("conn");
	String htmlPxPath = (String)request.getAttribute("htmlPxPath");
	JasperPrint jasperPrint = 
		JasperFillManagerProxy.fillReport(jasperReport, params);
	JRHtmlExporter exporter = new JRHtmlExporter();
	//StringBuffer sbuffer = new StringBuffer();
	session.setAttribute(ImageServlet.DEFAULT_JASPER_PRINT_SESSION_ATTRIBUTE, jasperPrint);
	exporter.setParameter(JRExporterParameter.JASPER_PRINT, jasperPrint);
	exporter.setParameter(JRExporterParameter.OUTPUT_WRITER, out);
	exporter.setParameter(JRHtmlExporterParameter.IS_USING_IMAGES_TO_ALIGN, Boolean.FALSE);
	exporter.exportReport();	
	//if(conn!=null) 
	//	conn.close();
		out.flush();
	//	out.close();


%>
