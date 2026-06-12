package workbench.apps.cc.fuction.upload;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.log4j.Logger;

import workbench.apps.cc.functions.agent.services.AgentConstant;
import workbench.core.java.util.WorkbenchConfig;
import workbench.core.web.WBFileRenamePolicy;
import workbench.core.web.exception.DuplicateFileException;

import com.oreilly.servlet.MultipartRequest;

/**
 * 该类用于对上传文件进行存储上传
 * 
 * @author SongChaoqun
 * @since 27/11/08
 */
public class UploadFileModel implements AgentConstant {
	public final static String TEMPORARY_FILES = "temporary_files";//临时存放上传文件
	String temporaryPath = WorkbenchConfig.getWorkbenchPath(TEMPORARY_FILES);
	private transient HttpServletRequest request;
	private transient HttpServletResponse response;
	private String path;
	public final static int FILE_MAX_SIZE = 1024 * 1024;
	private String deleteSign;
	private String fileName;
	
	public UploadFileModel(HttpServletRequest request){
		this.request=request;
		deleteSign=request.getParameter("delateSign").trim();
		fileName=request.getParameter("fileName").trim();
	}

	/**
	 * @param path
	 *            上传文件保存路径
	 * @param maxPostSize
	 *            上传文件大小的最大值
	 * @return 调用上传方法
	 */
	public File saveUploadFile(String path, String inputName, int maxPostSize) {
		return saveUploadFile(path, maxPostSize, "GBK", inputName);
	}

	/**
	 * 判断上传文件类型和文件是否已存在,若存在则删除
	 * 
	 * @param fileType
	 *            规定的上传文件类型(后缀名小写)
	 * @param otherFileType
	 *            规定的上传文件类型(后缀名大写)
	 * @param path
	 *            规定的上传文件保存的路径
	 * @return 是否上传,若为true则继续上传,否则不允许上传
	 * @throws IOException
	 */
	public boolean checkout(String fileType, String path) throws IOException {
		String fileName2 = fileName.toLowerCase();
		boolean saveSign = true;
		boolean typeBoolean = fileName2.endsWith(fileType);
		if (!typeBoolean) {
			request.setAttribute("UploadError", "Y");
			File file = new File(path);
			String[] fileNames2 = file.list();
			if (fileNames2 == null) {
				fileNames2[0] = null;
			}
			request.setAttribute("fileNames", fileNames2);
			saveSign = false;
			return saveSign;
		}
		/*if (deleteSign.equals("Y")) {
			String filePath = path + "/" + fileName;
			File deleteFile = new File(filePath);
			
			File temporaryFiles = new File(temporaryPath);
			if (!temporaryFiles.isDirectory())
				temporaryFiles.mkdir();
			String temporaryFilePath = temporaryPath + "/" + fileName;
			File temporaryFile = new File(temporaryFilePath);
			if (temporaryFile.isDirectory())
				try {
					temporaryFile.createNewFile();
				} catch (IOException e) {
					e.getMessage();
				}
			FileInputStream fin = new FileInputStream(deleteFile);
			FileOutputStream fout = new FileOutputStream(temporaryFile);
			int bytesRead;
			byte[] buf = new byte[FILE_MAX_SIZE]; // 1M
			while ((bytesRead = fin.read(buf)) != -1) {
				fout.write(buf, 0, bytesRead);
			}
			fout.flush();
			fout.close();
			fin.close();

			deleteFile.delete();
			saveSign = true;
			return saveSign;
		}*/
		return saveSign;
	}
	public void delateTemporaryFile(){
		File temporaryFile = new File(temporaryPath+"/"+fileName);
		temporaryFile.delete();
	}
	public File saveUploadFile(String path, int maxPostSize, String encoding,
			String inputName) {
		File isDirectory = new File(path);
		if(!(isDirectory.isDirectory())){
			isDirectory.mkdir();
		}
		File fileList = new File(path);
		request.setAttribute("DuplicateError", "N");
		request.setAttribute("LargeError", "N");
		request.setAttribute("UploadError", "N");
		MultipartRequest multi = null;
		try {
			String[] ss=fileList.list();
			for(int i=0;i<ss.length;i++){
				System.out.println(ss[i]);
			}
			multi = new MultipartRequest(getRequest(), path, maxPostSize,
					encoding, new WBFileRenamePolicy(false));
		} catch (IOException e) {
			request.setAttribute("LargeError", "Y");
			String[] fileNames = fileList.list();
			if (fileNames == null) {
				fileNames[0] = null;
			}
			getRequest().setAttribute("fileNames", fileNames);
			return null;
		} catch (DuplicateFileException e) {
			request.setAttribute("DuplicateError", "Y");
			String[] fileNames = fileList.list();
			if (fileNames == null) {
				fileNames[0] = null;
			}
			getRequest().setAttribute("fileNames", fileNames);
			return null;
		}
		File file1 = new File(path);
		String[] fileNames = file1.list();
		request.setAttribute("fileNames", fileNames);

		path = path + "/" + multi.getFilesystemName("file1");
		setPath(path);
		File file = multi.getFile(inputName);
		return file;
	}
	
	/**
	 * Added by Martin
	 * @param path
	 * @param maxPostSize
	 * @param encoding
	 * @param inputName
	 * @return
	 * @throws Exception
	 */
	public File uploadFile(String path, int maxPostSize, String encoding,
			String inputName) throws Exception {
		File isDirectory = new File(path);
		if(!(isDirectory.isDirectory())){
			isDirectory.mkdir();
		}
		File file = new File(path);
		File latestFile = null;
		try {
			new MultipartRequest(getRequest(), path, maxPostSize,
					encoding, new WBFileRenamePolicy(true));
			//如果上传文件重复，重命名，并取得最新上传文件
			File[] localFileList = file.listFiles();
			long fileCtreateTime = 0;
			String fileName = inputName.substring(0, inputName.indexOf(".csv"));
			for (File localFile : localFileList) {
				if (localFile.getName().contains(fileName) 
						&& fileCtreateTime < localFile.lastModified()) {
					fileCtreateTime = localFile.lastModified();
					latestFile = localFile;
				}
			}
		} catch (IOException e) {
			throw e;
		}
		return latestFile;
	}

	public void setPath(String path) {
		this.path = path;
	}

	public String getPath() {
		return path;
	}

	public HttpServletRequest getRequest() {
		return request;
	}

	public void setRequest(HttpServletRequest request) {
		this.request = request;
	}

	public HttpServletResponse getResponse() {
		return response;
	}

	public void setResponse(HttpServletResponse response) {
		this.response = response;
	}
}
