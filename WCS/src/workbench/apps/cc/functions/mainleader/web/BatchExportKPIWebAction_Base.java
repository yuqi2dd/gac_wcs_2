package workbench.apps.cc.functions.mainleader.web;





import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.commons.collections.map.ListOrderedMap;

import workbench.apps.cc.functions.search.service.KPIHandler;
import workbench.apps.cc.functions.system.CCSysParamHandler;
import workbench.core.model.ds.DataSourceMeta;
import workbench.core.model.ds.FieldMeta;
import workbench.core.web.DaoWebAction;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.common.ListBean;
import workbench.functions.common.Perspective;
import workbench.functions.report.printer.JRPrinter;
import workbench.utils.CSVWriter;
/*
import workbench.core.entities.Perspective;
import workbench.core.runtime.perspective.ListBean;
import workbench.core.ui.struts.user.getKPIAction;
import workbench.function.cases.services.dao.SystemParamAppDAO;

import com.atosorigin.global.exceptions.Exceptions;
import com.atosorigin.model.ds.FieldMeta;
import com.atosorigin.report.Report;
import com.atosorigin.report.ReportDetail;
import com.atosorigin.report.printer.JRPrinter;
import com.atosorigin.util.CSVWriter;*/
public class BatchExportKPIWebAction_Base extends DaoWebAction {

	
	
	public Object actBatchExport(){
		

		//set content type of Response
		this.setResponseContentType(request("ExportType").stringValue());
		//get maxmum of the export records from System parameters Table
		String limitStr=CCSysParamHandler.getSpecialInstance().getExportLimit();
		int limit =Integer.valueOf(limitStr).intValue();
		//check if the perspective in current session is valid
		Perspective perspective=(Perspective)getHttpSession().getAttribute("perspective");
		if (perspective == null) {
			
			return this.forward("/workbench");
		}
		//get export data from Listbean stored in the current session
		ListBean listbean=(ListBean)getHttpSession().getAttribute("listBean");
		if(listbean==null)
			throw Exceptions.code("ListBean_is_Null").param(perspective.getName());
		List data=listbean.getAllData();
		if(limit>data.size())
		{
			limit=data.size();
		}
		
		//especial for kpi 
		String userKPIs=request("userKPIs").stringValue();
	    String caseKPIs=request("caseKPIs").stringValue();
		String rangeDate=request("rangeDate").stringValue();
		String KPIType=request("KPIType").stringValue();
		//get userKPI's name
		String[] KPI=null;
        if("User_KPI".equals(KPIType)){
        	KPI=userKPIs.split(";");
        }
        else
        {
        	KPI=caseKPIs.split(";");
        }
		//do the writing 
        
		 
		 Map titleMap=KPIHandler.getTitleMap(KPI);
		 Map showNameMap=DataSourceMeta.loadByName("KPI").getViewableFields_Map();
		 
		 //write detail
		 if("pdf".equals(request("ExportType").stringValue()))
			{
			 List formatData=this.preExport(data,titleMap,showNameMap);
			 ExportPDF(formatData);
			 //ExportPDF(data); 
			 return success();
			}
		 CSVWriter out = new CSVWriter(this.getOut());
		 //write header of Report
		 out.writeln(new String[]{"KPI Export Result","Time: "+rangeDate+" Total:"+String.valueOf(limit)});
		 this.WriteDetail(data,out,limit,titleMap,showNameMap);
		
		  out.close();
		return success();
	}
	public List getTitleName(List data,Map fieldMap){
	    List list=new ArrayList(data.size());
		Iterator it=data.iterator();
		while(it.hasNext()){
			String name=(String)it.next();
			FieldMeta fd=(FieldMeta)fieldMap.get(name);
			list.add(fd.getShowName());
		}
		return list;
	}
	public List ArrayToList(String [] arr,int fromindex){
		List list=new ArrayList(arr.length-fromindex);
		for(int i=fromindex;i<arr.length;i++){
			list.add(arr[i]);
		}
		return list;
	}
	public List preExport(List data,Map titleMap,Map fieldMap){
		if(data==null)
			return null;
		//boolean isold=false;
	
		String currentTitle="";
		//String currentTitleShowName=null;
		List currentTitleList=null;
		List list=new ArrayList(data.size());
		
		Iterator it=data.iterator();
		while(it.hasNext()){
			String[] record=(String[])it.next();
		   if(!record[0].equals(currentTitle)){
			   List recordList=new ArrayList();
			   currentTitle=record[0];
			    currentTitleList=(List)titleMap.get(currentTitle);  
			    FieldMeta fd=(FieldMeta)fieldMap.get(currentTitle);
			    recordList.add(fd.getShowName());
			    list.add(recordList);
			    list.add(this.getTitleName(currentTitleList,fieldMap));
			    
		   }
		   else{
			  list.add(ArrayToList(record,3));
		   }
		   
		}
		return list;
	}
	public void setResponseContentType(String typeName)
	{
		this.getResponse().reset();
		if ("txt".equals(typeName)) {
			this.setContentType("application/vnd.ms-txt;charset=GBK");
			this.setHeader("Content-disposition",
					"attachment;filename=export.txt");
		}
		else if ("xls".equals(typeName)) {
			this.setContentType("application/vnd.ms-excel;charset=GBK");
			this.setHeader("Content-disposition",
					"attachment;filename=export.csv");
		}
		else if("pdf".equals(typeName))
		{
			this.getResponse().setContentType("application/pdf");	
		}			
	}
	public void ExportPDF(List dataList)
	{
		//response.setContentType("application/pdf");
		//String suffix = getRequest().getLocale().getLanguage();
		//Report report = new Report(this.getRequest(), "KPI.xml");

		//report.addMeta("TemplatePath", report.getRptTemplatePath());
		//report.addHeader("reportTitle", "");
		//ReportDetail reportDetail = new ReportDetail("searchCaseDetail.xml");
        
		//reportDetail.appendDetail(null, detailLines);

		//report.addDetail(reportDetail);

		JRPrinter printer = JRPrinter.getInstance();
        //JRPrinter
		try
		 {
			printer.printToPdfStream("d:/KPI.xml",dataList,this.getResponse().getOutputStream());
		 }
		catch(Exception e)
		{
			e.printStackTrace();
			throw Exceptions.code("Error_ExportKPI");
		}
	}
	public void ExportPDF(List dataList,Map titleMap)
	{
		//response.setContentType("application/pdf");
		//String suffix = getRequest().getLocale().getLanguage();
		//Report report = new Report(this.getRequest(), "KPI.xml");

		//report.addMeta("TemplatePath", report.getRptTemplatePath());
		//report.addHeader("reportTitle", "");
		//ReportDetail reportDetail = new ReportDetail("searchCaseDetail.xml");
        
		//reportDetail.appendDetail(null, detailLines);

		//report.addDetail(reportDetail);

		JRPrinter printer = JRPrinter.getInstance();
        //JRPrinter
		try
		 {
			printer.printToPdfStream("d:/KPI.jrxml",dataList,titleMap,this.getResponse().getOutputStream());
		 }
		catch(Exception e)
		{
			e.printStackTrace();
			throw Exceptions.code("Error_ExportKPI");
		}
	}
	public void WriteDetail(List contentList,CSVWriter out,int limit,Map titleMap,Map showNameMap)
	{
		
		 if(limit==0||out==null)
			 return ;

		 for (int k = 0; k < limit; k++) {
				//List detailLine = new ArrayList();
				String[] obj =(String[]) contentList.get(k);
	            if("Y".equals(obj[1]))
	            {
	                List tList=nameToShowName((List)titleMap.get(obj[0]),showNameMap);
	            	out.writeln(tList);
	            }
	            int len=obj.length;
	            for(int i=3;i<len;i++)
	            {
	            	out.write(obj[i]);	
	            }
	            out.writeln();
				//out.writeln(obj);
		}
				
	}
	public void WritePDFDetail(List contentList,CSVWriter out,int limit,Map titleMap,Map showNameMap)
	{
		
		 if(limit==0||out==null)
			 return ;

		 for (int k = 0; k < limit; k++) {
				//List detailLine = new ArrayList();
				String[] obj =(String[]) contentList.get(k);
	            if("Y".equals(obj[1]))
	            {
	                List tList=nameToShowName((List)titleMap.get(obj[0]),showNameMap);
	            	out.writeln(tList);
	            }
	            int len=obj.length;
	            for(int i=3;i<len;i++)
	            {
	            	out.write(obj[i]);	
	            }
	            out.writeln();
				//out.writeln(obj);
		}
				
	}
	public List nameToShowName(List list,Map showNameMap)
	{
		
		List showNameList=new ArrayList();
		if(list==null)
			return showNameList;
		Iterator it=list.iterator();
		while(it.hasNext()){
		   String key=(String)it.next();
		   FieldMeta fd=(FieldMeta)showNameMap.get(key);
		   showNameList.add(fd.getShowName());
		}
		return showNameList;
	}
	public void WriteDetail_ListOrderedMap(List contentList,CSVWriter out,int limit,Map titleMap)
	{
		 if(limit==0||out==null)
			 return ;
		 for (int k = 0; k < limit; k++) {
				//List detailLine = new ArrayList();
				Object obj = contentList.get(k);
				ListOrderedMap content = (ListOrderedMap) obj;
				//convert the data structure into sting[]
				String[] contentArray= null;
				if(content!=null){
					contentArray=new String[content.size()];
					for(int i=0;i<content.size();i++){
						if(content.getValue(i)!=null)
							contentArray[i]=content.getValue(i).toString();
						else
							contentArray[i]=null;
					}
				}

		      out.writeln(contentArray);
		}
				
	}
}

