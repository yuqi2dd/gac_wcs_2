package workbench.functions.web.print;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.OutputStream;

import org.apache.commons.io.IOUtils;

import workbench.core.web.WebContext;
import workbench.exceptions.global.exceptions.Exceptions;

/**
 * As server side, Communicate with printer applet, provide printing info.
 * 
 * @author WangTao
 *
 */
public class PrinterWebAction extends WebContext {
	//TODO default root is just for test purpose, and should be deleted when the root file path confirmed.
	private static final String DEFAULT_PRINT_ROOT = "D:/eclipse-SDK-3.2.2-win32/eclipse/workspace/WHB_CC/war/base/print/applets/";
	
	private String printRoot=DEFAULT_PRINT_ROOT;
	

	public Object actGetPrintFile() {
		String fileName = request("printFile").stringValue();
		
		File file = new File(
				printRoot+fileName);
		InputStream fis = null;
		OutputStream out = null;
		this.setContentType("application/x-msdownload;charset=ISO8859-1");
		this.setHeader("Content-disposition", "attachment;filename="
				+ file.getName());
		try {
			out = getResponse().getOutputStream();
			fis = new FileInputStream(file);
			IOUtils.copy(fis, out);
		} catch (Exception e) {
			throw Exceptions.code("err_download_file").cause(e);
		} finally {
			IOUtils.closeQuietly(fis);
			IOUtils.closeQuietly(out);
		}
		return success();
	}
	
	public Object actPrePrint() {
		/*String[] printFiles = request("printList").stringArrayValue();
		if(printFiles==null||printFiles.length==0) {
			//do nothing ,no file 
		}else {
			StringBuffer printList = new StringBuffer(printFiles.length*10);
			for (int i = 0; i < printFiles.length; i++) {
				String file = printFiles[i];
				printList.append(file).append(";");
			}
			setTransientVar("printList", printList.toString());
		}*/
		String printList = request("printList").stringValue();
		setTransientVar("printList", printList);
		
		return success();
	}
	
	
	public String getPrintRoot() {
		return printRoot;
	}

	public void setPrintRoot(String printRoot) {
		this.printRoot = printRoot;
	}

}
