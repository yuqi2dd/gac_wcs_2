package workbench.apps.css.job;

import java.io.File;
import java.io.IOException;

import org.apache.commons.io.FileUtils;

import workbench.apps.css.InterfaceConstant;
import workbench.core.services.BeanLoader;

public class CssJobService {
	
	static CssJobService _instance;
	
	File srcFile = new File(InterfaceConstant.SMS_WRITE_PATH);
	
	File remoteFile = new File(InterfaceConstant.SMS_WRITE_REMOTE_PATH);
	
	File bakFile = new File(InterfaceConstant.SMS_WRITE_BAK_PATH);
	
    File ccsfile = new File(InterfaceConstant.CCS_PATH);
	
	File ccsRemoteFile = new File(InterfaceConstant.CCS_REMOTE_PATH);
	
	File ccsBakFile = new File(InterfaceConstant.CCS_BAK_PATH);
	
	public static synchronized CssJobService getInstance() {

		if (BeanLoader.containsBean(CssJobService.class))
			return (CssJobService) BeanLoader.getBean(CssJobService.class);
		else {
			_instance = new CssJobService();
			return _instance;
		}
	}
	
	public void handleSmsFiles() throws IOException{
		createPathNotExist(bakFile);
		FileUtils.copyDirectory(srcFile, remoteFile);
		File[] files = srcFile.listFiles();
		for (File f : files) {
			FileUtils.moveToDirectory(f, bakFile, false);
			f.delete();
		}
	}
	
	public void handleCcsFiles() throws IOException{
		createPathNotExist(ccsBakFile);
		FileUtils.copyDirectory(ccsfile, ccsRemoteFile);
		File[] files = ccsfile.listFiles();
		for (File f : files) {
			FileUtils.moveToDirectory(f, ccsBakFile, false);
			f.delete();
		}
	}
	
	public void createPathNotExist(File file){
		if (!file.exists()) {
			file.mkdirs();
		}
	}
	
}
