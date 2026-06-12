package net.atos.wcs.litiga.web;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;

import net.atos.wcs.entity.litiga.LitigaCourt;
import net.atos.wcs.entity.litiga.LitigaDetail;
import net.atos.wcs.entity.litiga.LitigaFee;
import net.atos.wcs.litiga.helper.LitigaImportHandler;

import org.apache.commons.io.FileUtils;

import workbench.apps.css.functions.attachment.service.AttachmentHandler;
import workbench.apps.css.functions.attachment.web.CSSFileUploadRenamePolicy;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.web.DaoWebAction;
import workbench.core.web.exception.DuplicateFileException;
import workbench.exceptions.global.exceptions.Exceptions;

import com.oreilly.servlet.MultipartRequest;

public class LitigaImportWebAction extends DaoWebAction {

	public Object actPreImport() {
		return finish();
	}

	public Object actImportCollection() throws IOException {
		String currentUserId = this.getUserId();// 当前用户

		String path = AttachmentHandler.getInstance().getAttachmentPath("collection");
		String fileName = "Tmp_LitigaInfoImportFile";
		// AttachmentHandler.getInstance().getAttachmentName("", "", "");
		File atmtFile = null;
		try {
			atmtFile = this.saveUploadFile(path, "file1", fileName);//
		} catch (DuplicateFileException e) {
			getRequest().setAttribute("error", "Y");
			throw Exceptions.code("duplicated_upload_file_name");
		}
		List<String> errStrList = new ArrayList<String>();
		boolean isSuccess = false;

		try {
			errStrList = LitigaImportHandler.getInstance().importCollection(atmtFile, currentUserId);//
		} catch (NumberFormatException e) {
			e.printStackTrace();
			errStrList.add(e.getMessage());
		} catch (ParseException e) {
			e.printStackTrace();
			errStrList.add(e.getMessage());
		}

		if (errStrList != null && errStrList.size() > 0) {
			errStrList.add(0, "导入出现错误,以下为详细说明：");
			isSuccess = false;
		} else {
			errStrList.add("导入成功！");
			isSuccess = true;
		}
		setTransientVar("errStr", errStrList);
		setTransientVar("isSuccess", isSuccess);
		return actPreImport();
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

	/**
	 * 下载模板
	 * 
	 * @return
	 * @throws IOException
	 */
	public Object actDownloadTemp() throws IOException {
		String fileName = "LitigaInfoImportTemplate.xls";
		String fileAllPath = getTmpPathStr(fileName);

		FileInputStream input = new FileInputStream(fileAllPath);

		downLoadFileToPC(input, fileName);
		return success();
	}

	/**
	 * 得到模板文件路径
	 * 
	 * @param fileName
	 * @return
	 */
	public String getTmpPathStr(String fileName) {
		Class clazz = LitigaImportWebAction.class;// 当前方法所在的类。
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

		return str + File.separator + fileName;
	}

	/**
	 * 导出诉讼信息
	 * 
	 * @return
	 * @throws IOException
	 */
	public Object actExportLitigaInfo() throws IOException {// TODO
		String currentUserId = this.getUserId();// 当前用户
		String caseIds = this.request("caseIds").stringValue();// 案件号
		String contractNos = this.request("contractNos").stringValue();// 合同号

		if (caseIds == null || "".equals(caseIds)) {
			caseIds = "10000000000000620595";// TMP Test Code
			contractNos = "CR197095";// TMP Test Code
			// return success();
		}

		String path = AttachmentHandler.getInstance().getAttachmentPath("collection");
		String fileTempName = "LitigaInfoImportTemplate.xls";
		String fileExportName = "LitigaInfoExportFile";

		String fileTempAllPath = getTmpPathStr(fileTempName);
		String fileExportAllPath = path + File.separator + fileExportName + System.currentTimeMillis() + ".xls";

		try {
			FileUtils.copyFile(new File(fileTempAllPath), new File(fileExportAllPath));
		} catch (Exception e) {
			e.printStackTrace();
		}

		String[] caseIdArr = caseIds.split(",");
		String[] contractNoArr = contractNos.split(",");

		for (int i = 0; i < caseIdArr.length; i++) {
			try {
				String caseId = caseIdArr[i];
				String contractNo = contractNoArr[i];

				SQL litigaDetailSql = new SQL("from LitigaDetail where caseId = '" + caseId + "'");
				LitigaDetail litigaDetail = (LitigaDetail) HibernateTemplateEx.getInstance().findOneByHql(litigaDetailSql);

				SQL litigaCourtSql = new SQL("from LitigaCourt where contractNo = '" + contractNo + "'");
				List<LitigaCourt> litigaCourtList = HibernateTemplateEx.getInstance().findByHQL(litigaCourtSql);

				SQL litigaFeeSql = new SQL("from LitigaFee where contractNo = '" + contractNo + "'");
				List<LitigaFee> litigaFeeList = HibernateTemplateEx.getInstance().findByHQL(litigaFeeSql);

				boolean res = LitigaImportHandler.getInstance().writeLitigaFile(new File(fileExportAllPath), litigaDetail, litigaCourtList, litigaFeeList, caseId, contractNo);

				if (!res) {

				}
			} catch (NumberFormatException e) {
				e.printStackTrace();
			} catch (ParseException e) {
				e.printStackTrace();
			} catch (Exception e) {
				e.printStackTrace();
			}
		}

		String fileName = "LitigaInfoExportFile.xls";
		FileInputStream input = new FileInputStream(fileExportAllPath);
		downLoadFileToPC(input, fileName);

		return success();
	}
}
