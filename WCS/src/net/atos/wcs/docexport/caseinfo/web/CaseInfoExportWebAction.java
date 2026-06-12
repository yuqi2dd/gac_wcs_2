package net.atos.wcs.docexport.caseinfo.web;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import net.atos.wcs.docexport.caseinfo.service.CaseInfoExportHandler;
import net.atos.wcs.docexport.field.service.FieldExportHandler;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.web.DaoWebAction;
import workbench.exceptions.global.exceptions.Exceptions;

public class CaseInfoExportWebAction extends DaoWebAction{
	public Object actCaseList(){
		this.setTransientVar("docTypeList", FieldExportHandler.getDocType());
		return success();
	}


	public Object actExportInfo() throws Exception {
		String selectAll=request("selectAll").stringValue();
		String taskIds=this.request("sendData").stringValue();
		if("_cancel".equals(selectAll)){
			selectAll = null;
		}

		List<String> caseList=null;
		if(selectAll==null||"_page".equals(selectAll)){//Select part not all
			taskIds=this.request("sendData").stringValue();
			if(taskIds!=null){
				caseList=Arrays.asList(taskIds.split(","));
			}
		}
		else{
			SQL sql=(SQL)this.getHttpSession().getAttribute("searchSQL");
			String fromSql=SQL.getFromClauseInSQL(sql,true);

			Map tableAlias=SQL.getTableAliasHql(fromSql);
			if(fromSql.indexOf("CaseSumNew")!=-1){
				fromSql="select distinct "+tableAlias.get("CaseSumNew")+".caseId "+fromSql;
				SQL hql = SQL.begin().sql(fromSql).end();
				if(sql.getParams()!=null)
					hql.getParams().addAll(sql.getParams());
				int orderIndex = hql.getText().indexOf("order by");
				hql.setText(hql.getText().substring(0,orderIndex));
				caseList = (List<String>)HibernateTemplateEx.getInstance().findByHQL(hql);
			}
			else{
				throw Exceptions.code("no_matched_tableAlias:CaseSumNew").param(fromSql);
			}
		}
		String[] caseIds = caseList.toArray(new String[caseList.size()]);
		ByteArrayOutputStream out = CaseInfoExportHandler.getInstance().export(caseList);
		ByteArrayInputStream in = new ByteArrayInputStream(out.toByteArray());
		downLoadFileToPC(in, "case_information_export.xls");
		return success();
	}

	public Object actExportSMEInfo() throws Exception {
		String selectAll=request("selectAll").stringValue();
		String taskIds=this.request("sendData").stringValue();
		if("_cancel".equals(selectAll)){
			selectAll = null;
		}

		List<String> caseList=null;
		if(selectAll==null||"_page".equals(selectAll)){//Select part not all
			taskIds=this.request("sendData").stringValue();
			if(taskIds!=null){
				caseList=Arrays.asList(taskIds.split(","));
			}
		}
		else{
			SQL sql=(SQL)this.getHttpSession().getAttribute("searchSQL");

			String fromSql=SQL.getFromClauseInSQL(sql,false);

			if(fromSql.indexOf("CaseSumNew")!=-1){
				fromSql="select "+"objCaseSumNew.case_Id "+fromSql;
				SQL hql = SQL.begin().sql(fromSql).end();
				if(sql.getParams()!=null)
					hql.getParams().addAll(sql.getParams());
				List<String> fromList = new ArrayList<String>();
				List newCaseList = JdbcTemplateEx.getInstance().find(sql);
				for (int i = 0; i < newCaseList.size(); i++) {
					Map<?, ?> map = (Map<?, ?>) newCaseList.get(i);

					fromList.add((String) map.get("CASE_ID"));

				}
				caseList = fromList;
			}
			else{
				throw Exceptions.code("no_matched_tableAlias:objCaseSumNew").param(fromSql);
			}
		}
		String[] caseIds = caseList.toArray(new String[caseList.size()]);
		ByteArrayOutputStream out = CaseInfoExportHandler.getInstance().SMEExport(caseList);
		ByteArrayInputStream in = new ByteArrayInputStream(out.toByteArray());
		downLoadFileToPC(in, "case_information_export.xls");
		return success();
	}

	private void downLoadFileToPC(InputStream in, String fileName) throws IOException{

		this.setContentType("application/vnd.ms-excel;charset=GBK");
		this.setHeader("Content-disposition", "attachment;filename=" + fileName);
		OutputStream out=null;
		try {
			byte[]  b=new byte[1024];
			int cnt =0;
			out=getResponse().getOutputStream();
			while(true){
				cnt = in.read(b);
				if(cnt == -1) break;
				out.write(b, 0, cnt);
			}
		} finally {
			if(in != null) in.close();
			if(out!=null)
				out.close();
		}

	}
}
