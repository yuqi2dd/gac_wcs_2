package workbench.apps.cc.functions.agent.web;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;

import workbench.apps.cc.functions.agent.services.AgentWhiteListHandler;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.java.util.WorkbenchConfig;
import workbench.core.model.ds.EnumLoader;
import workbench.core.model.ds.EnumMeta;
import workbench.core.model.view.IPageViewer;
import workbench.core.model.view.Pager;
import workbench.core.web.DaoWebAction;
import workbench.core.web.exception.DuplicateFileException;
import workbench.entities.constants.ParamConstants;
import workbench.exceptions.global.exceptions.Exceptions;

public class AgentWhiteListWebAction extends DaoWebAction{
	private static final String WHITE_LIST = "AgentWhiteList";
	private static final String LOCK_KEY = "Handle_Lock";
	
	public Object actImportWhiteList() throws Exception{

		String token = request("token").stringValue();
		if(token == null)	token = "";
		if(!AgentWhiteListHandler.isTokenOk(token, WHITE_LIST))
			throw Exceptions.code("PageTokenError");
		AgentWhiteListHandler.getTOKEN_MAP().put(WHITE_LIST, AgentWhiteListHandler.genToken(getUserId(), WHITE_LIST));
		
		String path = AgentWhiteListHandler.getCurrentPath();
		if(!AgentWhiteListHandler.lock(LOCK_KEY)){
			throw Exceptions.code("Handling Data");
		}
		try{
			File uploadFile = saveUploadFile(path, "file1");
			try{
				Object[] obj = AgentWhiteListHandler.getInstance().importWhiteList(uploadFile);
				this.setTransientVar("successCount", obj[0]);
				this.setTransientVar("errorList", obj[1]);
				this.setTransientVar("timestamp", obj[2]);
			}catch(Exception ex){
				throw ex;
			}
		}catch (DuplicateFileException e) {
			throw Exceptions.code("Import_White_List_Error");
		}finally{
			AgentWhiteListHandler.unlock(LOCK_KEY);
		}
		return actQueryWhiteList();
	}
	public Object actQueryWhiteList(){
		String token = AgentWhiteListHandler.genToken(getUserId(), WHITE_LIST);
		AgentWhiteListHandler.getTOKEN_MAP().put(WHITE_LIST, token);
		setTransientVar("token", token);
		
		EntityDao entityDao = this.getEntityDao();
		
		ArrayList param = new ArrayList();
		String sql = "select WHITELIST_ID as whiteListId,CUSTIDNBR as custidnbr,CRDNBR as crdnbr,ACCTNBR as acctnbr from PM_WHITE_LIST_ASSIGN";
		SQL cond = new SQL(sql,param);
		IPageViewer viewer = entityDao.list_usingDATASQL_SQL(cond);
		
		Pager pager = new Pager(viewer, getPageSize());
		pager.setName(PAGER_NAME);
		thisObj.put(PAGER_NAME, pager);
		return success();
	}
	public Object actDownloadErrorLog(){
		String timestmp = request("timestamp").stringValue();
		
		File logFile = AgentWhiteListHandler.getLogFile(timestmp);
		if(!logFile.exists()){
			throw Exceptions.code("File not exists");
		}
		try {
			this.downLoadFileToPC(logFile);
		} catch (IOException e) {
			e.printStackTrace();
			throw Exceptions.code("download log file failed!");
		}
		return success();
	}
	public void downLoadFileToPC(File file) throws IOException{

		this.setContentType("text/plain;charset=GBK");
		this.setHeader("Content-disposition", "attachment;filename=" + file.getName());	
		FileInputStream in = null;
		OutputStream out=null;
		try {
			in = new FileInputStream(file);
			byte[]  b=new byte[1024];
			int cnt =0;
			out=getResponse().getOutputStream();
			while(true){
				cnt = in.read(b);
				if(cnt == -1) break;
				out.write(b,0,cnt);
			}
		} finally {
			if(in != null) in.close();
			if(out!=null)
				out.close();
		}
	}
	
	public Object actClearCache(){
		String key = request("key").stringValue();
		EnumLoader.getInstance().removeCache(key);
		return finish();
	}
}
