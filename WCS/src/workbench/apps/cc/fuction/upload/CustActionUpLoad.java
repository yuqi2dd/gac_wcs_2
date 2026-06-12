package workbench.apps.cc.fuction.upload;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.io.FileUtils;

import workbench.apps.cc.functions.agent.services.AgentConstant;
import workbench.core.java.util.WorkbenchConfig;

/**
 * 此类由宋超群于2008,11,27最后编写 用于检查外部催收行动导入中导入的数据内容是否符合要求
 * 检查内容:
 * 1.第一列:如：0001-808-0004-00007格式 
 * 2.第二列:20位 
 * 3.第三列:4位 
 * 4,第四列:不空 
 * 5.第五列:不大于10位
 * 6.第八列:Y或者N 
 * 7.第九列:日期 
 * 8.第十列:日期
 * 
 * @author SongChaoqun
 * @since 27/11/08
 */
public class CustActionUpLoad implements AgentConstant {
	HttpServletRequest request;
	String temporaryPath;

	public CustActionUpLoad(HttpServletRequest request) {
		this.request = request;
	}

	public void upLoadInformation(String temporaryPath) {
		this.temporaryPath=temporaryPath;
		File file = new File(temporaryPath);
		// CSVReader reader = new CSVReader(file, ',', true);
		UploadCSVReader reader = new UploadCSVReader(file, ',');

		String[] sArray = null;

		List paras = new ArrayList();
		paras.add("");

		request.setAttribute("infoError", "N");
		try {
			sArray = reader.readLine();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		if (sArray == null) {
			System.out.println("The file is null");
			reader.close();
			file.delete();
			request.setAttribute("infoError", "Y");
			request.setAttribute("infoErrorValue", "上传失败.原因:(文件内容非法:空文件!)");
			return;
		}

		reader.close();

		int sArraySize = sArray.length;
		System.out.println("sArraySize" + sArraySize);
		if (sArraySize > 11) {
			System.out.println("sArray'size==" + sArraySize);
			System.out.println("内容不符！删除");
			file.delete();
			request.setAttribute("infoError", "Y");
			request.setAttribute("infoErrorValue",
					"上传失败.原因:(文件内容非法:文件列数大于11列!)");
			return;
		}
		for (int i = 0; i < sArraySize; i++) {
			System.out.println("sArray[" + i + "]=" + sArray[i]);
			if (sArray[i].equals("") | sArray[i] == null) {
				if (i == 5 | i == 6) {
					System.out.println("sArray[" + i + "]=" + sArray[i]
							+ "不允许为空");
					file.delete();
					request.setAttribute("infoError", "Y");
					request.setAttribute("infoErrorValue",
							"上传失败.原因:(文件内容非法:第6、7列不允许为空!)");
					return;
				}
			}
		}
		// 匹配委外序号
		if (sArray[0].length() == 19) {
			boolean firstSymbol = (sArray[0].indexOf("-", 0) == 4);
			boolean secondSymbol = (sArray[0].indexOf("-", 5) == 8);
			boolean thirdSymbol = (sArray[0].indexOf("-", 9) == 13);
			if (!(firstSymbol & secondSymbol & thirdSymbol)) {
				file.delete();
				request.setAttribute("infoError", "Y");
				request.setAttribute("infoErrorValue",
						"上传失败.原因:(文件内容非法:委外序号格式不正确!)");
				return;
			}
		} else {
			file.delete();
			request.setAttribute("infoError", "Y");
			request
					.setAttribute("infoErrorValue",
							"上传失败.原因:(文件内容非法:委外序号长度不符!)");
			return;
		}

		// 校验案件索引号
		if (sArray[1].equals("") | sArray[1] == null) {
			file.delete();
			request.setAttribute("infoError", "Y");
			request.setAttribute("infoErrorValue", "上传失败.原因:(文件内容非法:案件索引号为空!)");
			return;
		} else {
			int CaseIdLength = sArray[1].length();
			if (!(CaseIdLength == 20)) {
				System.out.println("案件索引号不等于20");
				file.delete();
				request.setAttribute("infoError", "Y");
				request.setAttribute("infoErrorValue",
						"上传失败.原因:(文件内容非法:案件索引号应20位!)");
				return;
			}
		}

		// throw new MatchFaildException(ERR_CASE_ID);
		// 校验分行号
		if (sArray[2].equals("") | sArray[2] == null) {
			file.delete();
			request.setAttribute("infoError", "Y");
			request.setAttribute("infoErrorValue", "上传失败.原因:(文件内容非法:分行号为空!)");
			return;
		} else {
			if (sArray[2].length() != 4) {
				System.out.println("分行号不是4位");
				file.delete();
				request.setAttribute("infoError", "Y");
				request.setAttribute("infoErrorValue",
						"上传失败.原因:(文件内容非法:分行号应为4位!)");
				return;
			}
		}

		// throw new MatchFaildException(ERR_BANK);
		if (sArray[3].equals("") | sArray[3] == null) {
			file.delete();
			request.setAttribute("infoError", "Y");
			request.setAttribute("infoErrorValue", "上传失败.原因:(文件内容非法:客户号为空!)");
			return;
		}

		// 校验操作员ID
		if (sArray[4].equals("") | sArray[4] == null) {
			file.delete();
			request.setAttribute("infoError", "Y");
			request.setAttribute("infoErrorValue", "上传失败.原因:(文件内容非法:操作员ID为空!)");
			return;
		} else {
			if (sArray[4].length() > OPERATOR_LENGTH) {
				System.out.println("操作员ID过长！删除");
				file.delete();
				request.setAttribute("infoError", "Y");
				request.setAttribute("infoErrorValue",
						"上传失败.原因:(文件内容非法:操作员ID过长!)");
				// getRequest().setAttribute("infoErrorInfomation",
				// "上传文件内容错误:操作员ID过长");

				return;
			}
		}

		// 校验新资料
		if (sArray[7].equals("") | sArray[7] == null) {
			file.delete();
			request.setAttribute("infoError", "Y");
			request.setAttribute("infoErrorValue", "上传失败.原因:(文件内容非法:" + "新资料为空"
					+ "!)");
			return;
		} else {
			if (!sArray[7].toUpperCase().equals("Y")
					&& !sArray[7].toUpperCase().equals("N")) {
				file.delete();
				request.setAttribute("infoError", "Y");
				request.setAttribute("infoErrorValue",
						"上传失败.原因:(文件内容非法:'新资料'应为'N'或'Y'!)");
				System.out.println("This is sArray[7]");
				return;
			}
		}

		// 校验创建日期格式
		if (sArray[8].matches("[0-9]{4}[0-1][0-9][0-3][0-9]")) {
			System.out.println("Right Date");
		} else {
			file.delete();
			request.setAttribute("infoError", "Y");
			request.setAttribute("infoErrorValue", "上传失败.原因:(文件内容非法:第9列非日期格式)");
			return;
		}
		// 校验结束时间格式
		if (sArray[9].matches("[0-9]{4}[0-1][0-9][0-3][0-9]")) {
			System.out.println("Right Date");
		} else {
			file.delete();
			request.setAttribute("infoError", "Y");
			request.setAttribute("infoErrorValue",
							"上传失败.原因:(文件内容非法:第10列非日期格式)");
			return;
		}
		if("N".equals(request.getAttribute("infoError"))){
			FileUtils fileUtils=new FileUtils();
			File temporaryFile=new File(temporaryPath);
			String savePath=WorkbenchConfig.getWorkbenchPath(PATH_CUST_ACTION  + "/" + PATH_CURRENT);
			File saveFile=new File(savePath);
			try {
				fileUtils.copyFileToDirectory(temporaryFile, saveFile);
			} catch (IOException e) {
				e.printStackTrace();
			}
			temporaryFile.delete();
		}

	}
}
