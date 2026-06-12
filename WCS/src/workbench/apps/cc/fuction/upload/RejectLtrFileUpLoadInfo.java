package workbench.apps.cc.fuction.upload;

import java.io.File;
import java.io.IOException;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.io.FileUtils;

import workbench.core.java.util.WorkbenchConfig;
import workbench.core.web.WebConstants;

/**
 * 该类由宋超群于2008,11,27日最后编写 
 * 用于对退信文件导入模块导入数据时对csv格式的数据内容进行校验 
 * 校验内容:
 * 1.不为空 
 * 2.必须为5列
 * 
 * @author SongChaoqun
 * @since 27/11/08
 */
public class RejectLtrFileUpLoadInfo {
	HttpServletRequest request;
	String temporaryPath;

	public RejectLtrFileUpLoadInfo(HttpServletRequest request) {
		this.request = request;
	}

	public void upLoadFileInfo(String path) throws IOException {
		this.temporaryPath=path;
		request.setAttribute("infoError", "N");
		request.setAttribute("infoErrorValue", "N");
		File file = new File(path);
		// CSVReader reader=new CSVReader(file, ',', true);
		UploadCSVReader reader = new UploadCSVReader(file, ',');
		String[] cellValue = reader.readLine();
		reader.close();
		if (cellValue == null) {
			System.out.println("空文件！");
			file.delete();
			request.setAttribute("infoError", "Y");
			request.setAttribute("infoErrorValue", "上传失败.原因:(文件内容非法:空文件!)");
			return;
		}
		if (cellValue.length != 5) {
			System.out.println("The line is not 5!");
			file.delete();
			request.setAttribute("infoError", "Y");
			request.setAttribute("infoErrorValue",
					"上传失败.原因:(文件内容非法:该csv文件应为5列!)");
			return;
		}
		if("N".equals(request.getAttribute("infoError"))){
			String savePath=WorkbenchConfig.getWorkbenchPath(WebConstants.REJECT_LETTER_IMPORT);
			FileUtils fileUtils=new FileUtils();
			File temporaryFile=new File(temporaryPath);
			fileUtils.copyFileToDirectory(temporaryFile, new File(savePath));
			temporaryFile.delete();
		}

	}
}
