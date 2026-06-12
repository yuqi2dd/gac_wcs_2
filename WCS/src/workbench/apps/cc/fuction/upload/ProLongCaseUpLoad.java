package workbench.apps.cc.fuction.upload;

import java.io.File;
import java.io.IOException;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.io.FileUtils;

import workbench.apps.cc.functions.agent.services.AgentConstant;
import workbench.core.java.util.WorkbenchConfig;
import workbench.core.web.DaoWebAction;

/**
 * 此类由宋超群于2008,11,27日最后编写 用于委外案件批量延案中上传数据时对csv格式的数据校验
 * 校验内容:
 * 1.第一列:不空
 * 2.第二列:如：0001-808-0004-00007格式 
 * 3.第三列:20位 
 * 4.第四列:4位 
 * 5.第五列:不空 
 * 6,第七列:日期格式
 * 
 * @author SongChaoqun
 * @since 27/11/08
 */
public class ProLongCaseUpLoad extends DaoWebAction implements AgentConstant {
	HttpServletRequest request;
	String temporaryPath;

	public ProLongCaseUpLoad(HttpServletRequest request) {
		this.request = request;
	}

	public String parseProlongFile(String path) {
		this.temporaryPath=path;
		File file = new File(path);
		// CSVReader reader = new CSVReader(file, ',', true);
		UploadCSVReader reader = new UploadCSVReader(file, ',');

		String[] line = null;

		request.setAttribute("upLoadInfoError", "N");
		try {
			line = reader.readLine();
		} catch (IOException e) {
			e.printStackTrace();
		}
		reader.close();

		if (line == null) {
			System.out.println("The file is null");
			reader.close();
			file.delete();
			request.setAttribute("upLoadInfoError", "Y");
			request.setAttribute("infoErrorValue", "上传失败.原因:(文件内容非法:空文件!)");
			return path;
		}

		if (line.length != 7) {
			System.out.println("内容格式不符合");
			file.delete();
			request.setAttribute("upLoadInfoError", "Y");
			request
					.setAttribute("infoErrorValue",
							"上传失败.原因:(文件内容非法:文件列数应为7位!)");
			return path;
		}
		// 委外机构代码
		if (line[0].equals("") | line[0] == null) {
			file.delete();
			request.setAttribute("upLoadInfoError", "Y");
			request.setAttribute("infoErrorValue",
					"上传失败.原因:(文件内容非法:文件第一列,委外机构代码不能为空!)");
			return path;
		}
		// 校验委外序号
		System.out.println(line[1]);
		if (line[1].length() == 19) {
			boolean firstSymbol = (line[1].indexOf("-", 0) == 4);
			boolean secondSymbol = (line[1].indexOf("-", 5) == 8);
			boolean thirdSymbol = (line[1].indexOf("-", 9) == 13);
			if (firstSymbol & secondSymbol & thirdSymbol) {

			} else {
				System.out.println("委外序号格式不正确");
				file.delete();
				request.setAttribute("upLoadInfoError", "Y");
				request.setAttribute("infoErrorValue",
						"上传失败.原因:(文件内容非法:委外序号格式不正确!)");
				return path;
			}
		} else {
			System.out.println("委外序号长度不符！");
			file.delete();
			request.setAttribute("upLoadInfoError", "Y");
			request
					.setAttribute("infoErrorValue",
							"上传失败.原因:(文件内容非法:委外序号长度不符!)");
			return null;
		}
		// 校验案件索引号

		if (line[2].equals("") | line[2] == null) {
			file.delete();
			request.setAttribute("upLoadInfoError", "Y");
			request.setAttribute("infoErrorValue", "上传失败.原因:(文件内容非法:案件索引号为空!)");
			return path;
		} else {
			int CaseIdLength = line[2].length();
			if ((CaseIdLength != 20)) {
				file.delete();
				request.setAttribute("upLoadInfoError", "Y");
				request.setAttribute("infoErrorValue",
						"上传失败.原因:(文件内容非法:案件索引号应为20位!)");
				return path;
			}
		}

		// 校验分行号
		if (line[3].equals("") | line[3] == null) {
			file.delete();
			request.setAttribute("upLoadInfoError", "Y");
			request.setAttribute("infoErrorValue", "上传失败.原因:(文件内容非法:分行号为空!)");
			return path;
		} else {
			int bankIdLength = line[3].length();
			if (!(bankIdLength == 4)) {
				System.out.println("分行号不是4位");
				file.delete();
				request.setAttribute("upLoadInfoError", "Y");
				request.setAttribute("infoErrorValue",
						"上传失败.原因:(文件内容非法:分行号不是4位!)");
				return path;
			}
		}

		// 客户号
		if (line[4].equals("") | line[4] == null) {
			System.out.println("客户号不能为空");
			file.delete();
			request.setAttribute("upLoadInfoError", "Y");
			request.setAttribute("infoErrorValue", "上传失败.原因:(文件内容非法:客户号不能为空!)");
			return path;
		}
		// 校验延案日
		if (line[6].matches("[0-9]{4}[0-1][0-9][0-3][0-9]")) {
			System.out.println("Right Date");
		} else {
			System.out.println("Wrong Date");
			file.delete();
			request.setAttribute("upLoadInfoError", "Y");
			request.setAttribute("infoErrorValue",
					"上传失败.原因:(文件内容非法:第七列为延案日,应为日期格式!)");
			return path;
		}
		if("N".equals(request.getAttribute("upLoadInfoError"))){
			FileUtils fileUtils=new FileUtils();
			File temporaryFile=new File(temporaryPath);
			String savePath=WorkbenchConfig.getWorkbenchPath(PATH_PROLONG + "/"+ PATH_CURRENT);
			File saveFile=new File(savePath);
			try {
				fileUtils.copyFileToDirectory(temporaryFile, saveFile);
			} catch (IOException e) {
				e.printStackTrace();
			}
			temporaryFile.delete();
		}
		return path;
	}

}
