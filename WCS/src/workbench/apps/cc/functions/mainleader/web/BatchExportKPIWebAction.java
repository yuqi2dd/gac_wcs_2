package workbench.apps.cc.functions.mainleader.web;





import java.io.OutputStream;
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
import com.atosorigin.report.printer.JRPrinter;
import com.atosorigin.util.CSVWriter;*/
public class BatchExportKPIWebAction extends DaoWebAction {

	
	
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
			try
			{
				List result=this.WritePDFDetail(data,limit,titleMap,showNameMap);
				ExportPDF(result,this.getResponse().getOutputStream()); 
			}
			catch(Exception e)
			{
				e.printStackTrace();
				throw Exceptions.code("Error_Export_KPI");
			}
			 return success();
			}
		 CSVWriter out = new CSVWriter(this.getOut());
		 //write header of Report
		 out.writeln(new String[]{"KPI Export Result","Time: "+rangeDate+" Total:"+String.valueOf(limit)});
		 this.WriteDetail(data,out,limit,titleMap,showNameMap);
		
		  out.close();
		return success();
	}
	
	public void setResponseContentType(String typeName)
	{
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
			this.setContentType("application/pdf");	
			this.setHeader("Content-Disposition","attachment;filename=export.pdf"); 
		}			
	}
	public void ExportPDF(List dataList,OutputStream out)
	{
		JRPrinter printer = JRPrinter.getInstance();
		
		try
		 {
			printer.printToPdfStream_UTF8("/resource/reportTemplates/KPI.xml",dataList,out);
		 }
		catch(Exception e)
		{
			e.printStackTrace();
			throw Exceptions.code("Error_ExportKPI_printException");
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
	public List WritePDFDetail(List contentList,int limit,Map titleMap,Map showNameMap)
	{
		List list=new ArrayList(limit);
		 if(limit==0)
			 return list;
        
        String[]lines=null;
		 for (int k = 0; k < limit; k++) {
				//List detailLine = new ArrayList();
				String[] obj =(String[]) contentList.get(k);
				
	            if("Y".equals(obj[1]))
	            {
	                List tList=nameToShowName((List)titleMap.get(obj[0]),showNameMap);
	                FieldMeta titleFD=(FieldMeta)showNameMap.get(obj[0]);
	                list.add(new String[]{titleFD.getShowName()});
	                lines=new String[tList.size()];
	                tList.toArray(lines);
	                list.add(lines);
	               
	            }
	            int len=obj.length;
	            lines=new String[len-3];
	            for(int i=3;i<len;i++)
	            {
	            	lines[i-3]=obj[i];	
	            }
	           list.add(lines);
		}
		return list;		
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

