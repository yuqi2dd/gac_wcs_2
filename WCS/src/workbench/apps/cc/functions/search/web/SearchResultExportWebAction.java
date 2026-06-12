package workbench.apps.cc.functions.search.web;

import java.util.ArrayList;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.collections.map.ListOrderedMap;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;

import workbench.core.web.DaoWebAction;
import workbench.functions.common.Perspective;
import workbench.functions.report.CoreReport;
import workbench.functions.report.ReportDetail;
import workbench.functions.report.printer.JRPrinter;
import workbench.utils.CSVWriter;


public class SearchResultExportWebAction extends DaoWebAction {
	public Object actSearchResultExport()
	{
		
		return success();
	}
	
	
	
	
//   ***************** start******************************** 

	public ActionForward execute(ActionMapping mapping, ActionForm form,
			HttpServletRequest request, HttpServletResponse response)
			throws Exception {		List detailMeta = new ArrayList();

		List detailLines = new ArrayList();

		List detailLine1 = new ArrayList();// column Name
		String radio = request.getParameter("RadioGroup");
		// export search listbean
		Perspective perspective = (Perspective) request.getSession()
				.getAttribute("perspective");
		Hashtable columns = (Hashtable) request.getSession().getAttribute(
				"returnColumns");
		// GET EXPORT LIMIT FROM SYSTEM PARAM
		//int limit = new Integer(new SystemParamAppDAO().getExportLimit())
				//.intValue();
		//Get radio type - "txt","excel" and "pdf"
		if (!radio.equals("pdf")) {
			response.reset();
			// @info set content type attribute will force weblogic to set
			// chararcheter encoding internally
			// chararcher encoding must be set before response.getWriter() is
			// called
			// because writer must know its encoding.
			response.setContentType("application/csv;charset=GBK");
			if (radio.equals("txt")) {
				response.setContentType("application/vnd.ms-txt;charset=GBK");
				response.setHeader("Content-disposition",
						"attachment;filename=export.txt");

			}
			if (radio.equals("xls")) {
				response.setContentType("application/vnd.ms-excel;charset=GBK");
				response.setHeader("Content-disposition",
						"attachment;filename=export.csv");
			}
		}

		CSVWriter out = null;
		if (!radio.equals("pdf"))
			out = new CSVWriter(response.getWriter());
		// export column headers
		List header = new ArrayList();
		Iterator it_header = columns.keySet().iterator();
		while (it_header.hasNext()) {
			String column = (String) it_header.next();
			String field = (String) columns.get(column);
			header.add(field);
			detailMeta.add(field);
			detailLine1.add(field);

		}
		detailLines.add(detailLine1);
		if (!radio.equals("pdf")) {
			out.writeln(header);
		}
		// 从Page中获取记录数据，getAllData()方法获取所有记录数不可取，会造成系统性能负担，改为导出显示的页面数据
		
		List result = perspective.getListBean().getAllData();
		int m=result.size();
		// limit the export quantity
		//if (result.size() > limit) {
		//	m = limit;
		//} else {
		//	m = result.size();
		//}

		for (int k = 0; k < m; k++) {
			List detailLine = new ArrayList();
			Object obj = result.get(k);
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

			if (!radio.equals("pdf")) {
				out.writeln(contentArray);
			}
			int i, n = content.size();
			for (i = 0; i < n - 1; i++) {
				if(content.getValue(i)!=null)
					detailLine.add(content.getValue(i).toString());
				else 
					detailLine.add("");
			}
			detailLines.add(detailLine);

		}

		if (radio.equals("pdf")) {
			response.setContentType("application/pdf");
			String suffix = request.getLocale().getLanguage();
			CoreReport report = new CoreReport(request, "searchCase_" + suffix + ".xml");
        
			report.addMeta("TemplatePath", report.getRptTemplatePath());
			report.addHeader("reportTitle", "");
			ReportDetail reportDetail = new ReportDetail("searchCaseDetail.xml");

			reportDetail.appendDetail(detailMeta, detailLines);

			report.addDetail(reportDetail);

			JRPrinter printer = JRPrinter.getInstance();

			printer.printToPdfStream(report, response.getOutputStream());

		}

		return null;
	}
//  ***************** end******************************** 
}
