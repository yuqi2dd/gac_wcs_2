package workbench.apps.cc.functions.logs;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import workbench.core.java.util.WorkbenchConfig;
import workbench.core.model.view.ListPageViewer;
import workbench.core.model.view.Pager;
import workbench.core.web.DaoWebAction;


/*
 * @author KevinWong
 */

public class GetDataLoadLogWebAction extends DaoWebAction {
	private Map dirMap = new HashMap();
	private long maxLogSize = 2097152;
	/*
	public Object actView() {
		ListPageViewer listPageViewer = new ListPageViewer(getLogDir(dirMap));
		Pager pager = new Pager(listPageViewer, getPageSize());
		pager.setName(PAGER_NAME);
		thisObj.put(PAGER_NAME, pager);
		return success();
	}
	
	public Object actDelFile() throws UnsupportedEncodingException {
		String filePath = URLDecoder.decode(new String(request("ID").stringValue().getBytes("8859_1"),"GB2312"), "GB2312");
		File file = new File(filePath);
		try {
			if (file.exists()) {
				file.delete();
				setTransientVar("isYes", "Y");
			}
		} catch (RuntimeException e) {
			logger.error("Fail to delete file:" + filePath, e);
//			throw Exceptions.code("FailToDel").param(file.getName());
			setTransientVar("isYes","N");
		} 
		return actView();
	}
	
	public Object actDownLoad() throws UnsupportedEncodingException {
		String filePath = URLDecoder.decode(new String(request("filePath").stringValue().getBytes("8859_1"),"GB2312"),"GB2312");
		boolean isInline = false; // 是否允许直接在浏览器内打开(如果浏览器能够预览此文件内容,
//		((List) getOut()).clear();
		getResponse().reset();
		try {
			File f = new File(filePath);
			if(!f.exists()) {
				return success();
			}
			if (f.exists() && f.canRead()) {
				String mimetype = null;
				mimetype = "application/octet-stream;charset=ISO8859-1";
				getResponse().setContentType(mimetype);
				String ua = getRequest().getHeader("User-Agent"); // 获取终端类型
				if (ua == null)
					ua = "User-Agent: Mozilla/4.0 (compatible; MSIE 6.0;)";
				String downFileName = new String(f.getName().getBytes(),
						"ISO8859-1");
				String inlineType = isInline ? "inline" : "attachment"; // 是否内联附件
				getResponse().setHeader("Content-Disposition",
						inlineType + ";filename=" + downFileName);
				getResponse().setContentLength((int) f.length()); // 设置下载内容大小
				byte[] buffer = new byte[40960]; // 缓冲区
				BufferedOutputStream output = null;
				BufferedInputStream input = null;
				try {
					output = new BufferedOutputStream(getResponse()
							.getOutputStream());
					input = new BufferedInputStream(new FileInputStream(f));

					int n = (-1);
					while ((n = input.read(buffer, 0, 40960)) > -1) {
						output.write(buffer, 0, n);
					}
					getResponse().flushBuffer();
				} catch (Exception e) {
					logger.error("Download log file error",e);
				} // 用户可能取消了下载
				finally {
					if (input != null)
						input.close();
					if (output != null)
						output.close();
				}

			}
		} catch (Exception ex) {
			logger.error("Fail to download file" + filePath, ex);
		}
		return success();
	}
	
	private List getLogDir(Map dirMap) {
		List rs = new ArrayList();
		Iterator it = dirMap.keySet().iterator();
		String[] fileInfo;
		List fileList;
		while (it.hasNext()) {
			String fileKey = (String) it.next();
			File dir = new File(WorkbenchConfig.getWorkbenchPath(((String) dirMap.get(fileKey))));
			if(!dir.isDirectory())
				continue;
			fileInfo = fileKey.split("_");
			fileList = getFileList(dir);
			Iterator fit = fileList.iterator();
			while (fit.hasNext()) {
				File f = (File) fit.next();
				Map item = new HashMap();
				item.put("caseTypeId", fileInfo[0]);
				item.put("logType", fileInfo[1]);
				item.put("fileName", f.getName());
				item.put("filePath", f.getPath());
				item.put("fileSize", getFileSize(f));
				item.put("createDate", new Date(f.lastModified()));
				if (f.length() > maxLogSize)
					item.put("dlAble", "N");
				else
					item.put("dlAble", "Y");
				rs.add(item);
			}

		}
		sortFile(rs);
		return rs;
	}
	
	private List getFileList(File dir) {
		List rs = new ArrayList();
		if( dir.isFile())
			return rs;
		File[] files = dir.listFiles();
		for (int i = 0; i < files.length; i++) {
			File file = files[i];
			if (file.isFile())
				rs.add(file);
		}
		return rs;
	}
	
	private void sortFile(List fileInfoList) {
		Collections.sort(fileInfoList,new Comparator() {
			public int compare(Object o1, Object o2) {
				Map m1 = (Map) o1;
				Map m2 = (Map) o2;
				return ((Date)m1.get("createDate")).compareTo((Date)m2.get("createDate"));
			}
		});
	}
	
	public Map getDirMap() {
		return dirMap;
	}
	
	public String getFileSize(File f) {
		if(f == null) {
			return "";
		}
		long length = f.length();
		long inKb = length / 1024;
		long inMb = inKb / 1024;
		if (inMb != 0)
			return Long.toString(inMb) + " Mb";
		if	(inKb != 0)
			return Long.toString(inKb) + " Kb";
		return Long.toString(length) + " Byte";
	}
	
	public void setDirMap(Map dirMap) {
		this.dirMap = dirMap;
	}

	public long getMaxLogSize() {
		return maxLogSize;
	}

	public void setMaxLogSize(long maxLogSize) {
		this.maxLogSize = maxLogSize;
	}*/

}


