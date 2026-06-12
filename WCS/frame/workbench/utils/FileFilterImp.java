package workbench.utils;
import java.io.File;
import java.io.FileFilter;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * @author = KevinWong
 * 
 */

public class FileFilterImp implements FileFilter {

	/**
	 * extList: File extern name list, with String vars
	 */
	public List extList = new ArrayList();

	String extName;

	public FileFilterImp(List ext) {
		extList = ext;
	}
	public FileFilterImp(String ext){
		extList.add(ext);
	}
	public boolean accept(File pathname) {
		// TODO Auto-generated method stub
		return filter(getExtName(pathname));
	}

	private boolean filter(String ext) {
		Iterator it = extList.iterator();
		while (it.hasNext()) {
			extName = (String) it.next();
			if(extName.equalsIgnoreCase(ext))
				return true;
		}
		return false;

	}
	private String getExtName(File f){
		return f.getName().substring(f.getName().lastIndexOf('.')+1, f.getName().length());
	}
}
