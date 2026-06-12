package net.atos.wcs.infoRepair.web;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.ParseException;
import java.util.List;

import org.apache.commons.fileupload.FileItem;

import com.oreilly.servlet.MultipartRequest;

import net.atos.wcs.infoRepair.ImportOutRepairHandler;
import net.atos.wcs.outsorc.helper.AgentDataLoadExportHandler;
import net.atos.wcs.outsorc.web.OutImportExportWebAction;
import workbench.apps.css.functions.attachment.service.AttachmentHandler;
import workbench.apps.css.functions.attachment.web.CSSFileUploadRenamePolicy;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.web.DaoWebAction;
import workbench.core.web.exception.DuplicateFileException;
import workbench.entities.generated.Position;
import workbench.exceptions.global.exceptions.Exceptions;

public class ImportOutRepairWebAction extends DaoWebAction{
	
	
	private static AgentDataLoadExportHandler _inst;
	private static Object _obj = new Object();
	private static final int version2003 = 2003;
    private static final int version2007 = 2007;
    private static int version = version2003;
	/**
	 * 下载模板
	 * 
	 * @return
	 * @throws IOException
	 */
	public Object actDownloadTemp() throws IOException {
		String fileName = "OutRepairImportTemplate.xls";

		Class clazz = OutImportExportWebAction.class;// 当前方法所在的类。
		java.net.URL urls = clazz.getResource("");
		// str会得到这个函数所在类的路径
		String str = urls.toString();
		// 截去file：/

		str = str.substring(6, str.length());
		// 将%20换成空格（这是因为假如文件所在的目录带有空格的话，会在取得的字符串上变成%20）
		str = str.replaceAll("%20", " ");
		// 查找“classes”在该字符串的位置
		int num = str.indexOf("classes");
		str = str.substring(0, num + "classes".length());// tomcat部署的当前项目所有的classes目录所对应的路径
		str = str + "/resource/importTemplate";
		FileInputStream input = new FileInputStream(str + File.separator + fileName);

		downLoadFileToPC(input, fileName);
		return success();
	}
	
	public Object actPreImportRepair(){
		
		String positionId=this.getPositionId();
		Position position = (Position)getEntityDao().getHibernateTemplate().load(Position.class, positionId);
		List outsocList=null;
		if("Y".equals(position.getIsOutsource())){//如果当前岗位是外包岗，则只显示当前岗位对应的外包公司
			SQL outsocSql = SQL.begin().sql("select * from bd_Agent_Infomation where position_id=?",positionId).end();
	        outsocList=JdbcTemplateEx.getInstance().find(outsocSql);
		}
		else{
			SQL outsocSql = SQL.begin().sql("select * from bd_Agent_Infomation").end();
	        outsocList=JdbcTemplateEx.getInstance().find(outsocSql);
		}
		this.setTransientVar("outsocList",outsocList);
		return finish();
	}
	public Object actImportRepair()throws IOException{
		String outsocName=this.request("outsocName").stringValue();
		//String path=this.request("filePath").stringValue();
		String curUserId = this.getUserId();
		String path = 
			AttachmentHandler.getInstance().getAttachmentPath("collection");
		String fileNameBody = "TMP_OutRepairImportFile";
		File atmtFile = null;
		try {
			atmtFile = this.saveUploadFile(path, "file1", fileNameBody);
		} catch (DuplicateFileException e) {
			getRequest().setAttribute("error", "Y");
			throw Exceptions.code("duplicated_upload_file_name");
		}
		String errStr = null;
		try {
			errStr = ImportOutRepairHandler.getInstance().importRepair(atmtFile,outsocName,curUserId);
		} catch (NumberFormatException e) {
			e.printStackTrace();
		} catch (ParseException e) {
			e.printStackTrace();
		}
		if(errStr != null && !"".equals(errStr)){
			errStr = "以下合同号行动记录导入失败,请先下载模板后填入相应数据！"+errStr;
		}else{
			errStr = "导入成功！";
		}
		setTransientVar("errStr", errStr);
		return actPreImportRepair();
	}
	
	public File saveUploadFile(String path, String inputName, String fileNameBody) throws DuplicateFileException, IOException {
		int maxPostSize = 800 * 1024 * 1024;
		MultipartRequest multi = new MultipartRequest(getRequest(), path, maxPostSize, "GBK", new CSSFileUploadRenamePolicy(fileNameBody));
		File file = multi.getFile(inputName);
		return file;
	}
	
	private void downLoadFileToPC(InputStream in, String fileName) throws IOException {
		this.setContentType("application/vnd.ms-excel;charset=GBK");
		this.setHeader("Content-disposition", "attachment;filename=" + fileName);
		OutputStream out = null;
		try {
			byte[] b = new byte[1024];
			int cnt = 0;
			out = getResponse().getOutputStream();
			while (true) {
				cnt = in.read(b);
				if (cnt == -1)
					break;
				out.write(b, 0, cnt);
			}
		} finally {
			if (in != null)
				in.close();
			if (out != null)
				out.close();
		}
	}
	
	
}
