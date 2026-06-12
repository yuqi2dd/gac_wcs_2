package workbench.apps.cc.functions.outerscore.web;

import java.io.File;
import java.io.FileInputStream;
import java.io.OutputStream;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.io.IOUtils;
import org.springframework.util.Assert;

import workbench.app.cc.entities.generated.LoadLog;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.model.view.ListPageViewer;
import workbench.core.model.view.Pager;
import workbench.core.web.DaoWebAction;
import workbench.exceptions.global.exceptions.Exceptions;

/**
 * @author = KevinWong
 * 
 */

public class ExportOutScoreLogWebAction extends DaoWebAction {

	private static final String relativePath="d:/workbench/OUTSCORE/log";

	public Object actGetFile() {
		String filepath = request("ID").stringValue();
		File file = new File(filepath);
		if(file.exists()) {
			
		}
		FileInputStream fis = null;
		OutputStream out=null;
		// getResponse().setCharacterEncoding("GBK");

//		this.setContentType("application/x-msdownload;charset=GBK");
		this.setContentType("application/x-msdownload;charset=ISO8859-1");
		this.setHeader("Content-disposition", "attachment;filename="
				+ file.getName());
		try {
			out = getResponse().getOutputStream();
			fis = new FileInputStream(file);
			IOUtils.copy(fis, out);
		} catch (Exception e) {
			throw Exceptions.code("err_download_file").cause(e);
		}finally {
			IOUtils.closeQuietly(fis);
			IOUtils.closeQuietly(out);
		}
		return success();
	}

	public Object actQuery() {
		File[] files=null;
		File file = new File(relativePath);
		if(file.isDirectory()&&file.exists()) {
			files=file.listFiles();
		}
		String queryDate = getRequest().getParameter("queryDate");
		if(queryDate!=null&&"".equals(queryDate.trim())) {
			this.setTransientVar("queryDate", "");
			queryAllLog(files);
		}else {
			if(queryDate==null) {
				SimpleDateFormat formatter=new SimpleDateFormat("yyyy-MM-dd");
				queryDate = formatter.format(new Date());
			}
			this.setTransientVar("queryDate", queryDate);
			queryByQueryDate(files, queryDate);
		}
		return success();
	}

	void queryAllLog(File[] files) {
		List fileContents= new ArrayList();
		if (files != null) {
			for (int i = 0; i < files.length; i++) {
				File f = files[i];
				Date date = new Date(f.lastModified());
				SimpleDateFormat formatter=new SimpleDateFormat("yyyy-MM-dd");
				String dateStr = formatter.format(date);
				HashMap record = new HashMap();
				record.put("ID", f.getPath());
				record.put("lastModifyDate", new Timestamp(f.lastModified()));
				record.put("size", String.valueOf(f.length()));
				record.put("fileName", f.getName());
				fileContents.add(record);
			}
		}

		ListPageViewer listPageViewer = new ListPageViewer(fileContents);
		Pager pager = new Pager(listPageViewer, 20);
		pager.setName(PAGER_NAME);
		thisObj.put(PAGER_NAME, pager);

		List logInfo = new ArrayList();
		thisObj.put("logInfo", new HashMap());
	}

	void queryByQueryDate(File[] files, String queryDate) {
		List fileContents= new ArrayList();
		if (files != null) {
			for (int i = 0; i < files.length; i++) {
				File f = files[i];
				Date date = new Date(f.lastModified());
				SimpleDateFormat formatter=new SimpleDateFormat("yyyy-MM-dd");
				String dateStr = formatter.format(date);
				if(dateStr!=null&&dateStr.equals(queryDate)) {
					HashMap record = new HashMap();
					record.put("ID", f.getPath());
					record.put("lastModifyDate", new Timestamp(f.lastModified()));
					record.put("size", String.valueOf(f.length()));
					record.put("fileName", f.getName());
					fileContents.add(record);
				}
			}
		}
		
		ListPageViewer listPageViewer = new ListPageViewer(fileContents);
		Pager pager = new Pager(listPageViewer, 20);
		pager.setName(PAGER_NAME);
		thisObj.put(PAGER_NAME, pager);
		
		List logInfo = new ArrayList();
		SimpleDateFormat formatter=new SimpleDateFormat("yyyy-MM-dd");
		Date sysLogDate;
		try {
			sysLogDate = formatter.parse(queryDate);
			SQL hql=SQL.begin().sql(" from LoadLog where sysLogDate=?",sysLogDate)
			.sql(" and messageCategory =?","OUTSCORE")
			.sql("order by id desc").end();
			LoadLog log= (LoadLog) HibernateTemplateEx.getInstance().findOneByHql(hql);
			if(log==null) {
				thisObj.put("logInfo", new HashMap());
				return ;
			}
			Map map = parseLogInfo(log.getMessageText());
			logInfo.add(map);
			thisObj.put("logInfo", logInfo);
		} catch (ParseException e) {
			throw Exceptions.code("error_loading_log").cause(e);
		}
	}
	
	Map parseLogInfo(String logText) {
		Assert.hasText(logText);
		HashMap map = new HashMap();
		String[] contents = logText.split(";");
		for (int i = 0; i < contents.length; i++) {
			String content = contents[i];
			String fieldName = content.substring(0, content.indexOf(":"));
			String fieldValue = content.substring(content.indexOf("[")+1, content.indexOf("]"));
			map.put(fieldName, fieldValue); 
		}
		return map;
	}

}
