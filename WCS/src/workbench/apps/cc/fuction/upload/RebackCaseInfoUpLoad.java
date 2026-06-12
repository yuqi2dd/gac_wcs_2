package workbench.apps.cc.fuction.upload;

import java.io.File;
import java.io.IOException;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.io.FileUtils;

import workbench.apps.cc.functions.agent.services.AgentConstant;
import workbench.core.java.util.WorkbenchConfig;
import workbench.core.web.DaoWebAction;

/**
 * 该类由宋超群于2008,11,27日最后编写 
 * 用于对委外案件批量退案模块导入数据时对csv格式的数据内容进行校验 
 * 校验内容:
 * 1.第一列:不空
 * 2.第二列:如：0001-808-0004-00007格式 
 * 3.第三列:不空 
 * 4.第四列:四位数字
 * 
 * @author SongChaoqun
 * @since 27/11/08
 */
public class RebackCaseInfoUpLoad extends DaoWebAction implements AgentConstant {
	String temporaryPath;
	HttpServletRequest request;

	public RebackCaseInfoUpLoad(HttpServletRequest request) {
		this.request = request;
	}

	public void upLoadInformation(String path) {
		this.temporaryPath=path;
		request.setAttribute("reBackCaseError", "N");
		File file = new File(path);
		// CSVReader reader = new CSVReader(file, ',', true);
		UploadCSVReader reader = new UploadCSVReader(file, ',');
		String[] lines = null;
		try {
			lines = reader.readLine();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		reader.close();
		if (lines == null) {
			file.delete();
			request.setAttribute("reBackCaseError", "Y");
			request.setAttribute("infoErrorValue", "上传失败.原因:(文件内容非法:空文件!)");
			return;
		} else {
			// 校验委外机构代码
			if (lines[0].equals("") | lines[0] == null) {
				file.delete();
				request.setAttribute("reBackCaseError", "Y");
				request.setAttribute("infoErrorValue",
						"上传失败.原因:(文件内容非法:委外机构ID为空!)");
				return;
			}

			// 校验委外序号
			if (lines[1].equals("") | lines[1] == null) {
				file.delete();
				request.setAttribute("reBackCaseError", "Y");
				request.setAttribute("infoErrorValue",
						"上传失败.原因:(文件内容非法:委外序号为空!)");
				return;
			} else {
				boolean firstSymbol = (lines[1].indexOf("-", 0) == 4);
				boolean secondSymbol = (lines[1].indexOf("-", 5) == 8);
				boolean thirdSymbol = (lines[1].indexOf("-", 9) == 13);
				if (!(firstSymbol & secondSymbol & thirdSymbol)) {
					file.delete();
					request.setAttribute("reBackCaseError", "Y");
					request.setAttribute("infoErrorValue",
							"上传失败.原因:(文件内容非法:委外序号格式不正确!)");
					return;
				}
			}
			// 校验客户号
			if (lines[2].equals("") | lines[2] == null) {
				file.delete();
				request.setAttribute("reBackCaseError", "Y");
				request.setAttribute("infoErrorValue",
						"上传失败.原因:(文件内容非法:客户号为空!)");
				return;
			}

			// 校验分行号
			if (lines[3].equals("") | lines[3] == null) {
				file.delete();
				request.setAttribute("reBackCaseError", "Y");
				request.setAttribute("infoErrorValue",
						"上传失败.原因:(文件内容非法:分行号为空!)");
				return;
			} else if (lines[3].length() != 4) {
				file.delete();
				request.setAttribute("reBackCaseError", "Y");
				request.setAttribute("infoErrorValue",
						"上传失败.原因:(文件内容非法:分行号应为4位!)");
				return;
			}
			if("N".equals(request.getAttribute("reBackCaseError"))){
				FileUtils fileUtils=new FileUtils();
				String savePath = WorkbenchConfig.getWorkbenchPath(PATH_REBACK + "/" + PATH_CURRENT);
				File saveFile=new File(savePath);
				File temporaryFile=new File(temporaryPath);
				try {
					fileUtils.copyFileToDirectory(temporaryFile, saveFile);
				} catch (IOException e) {
					e.printStackTrace();
				}
				temporaryFile.delete();
			}
		}

	}
}
