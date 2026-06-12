package workbench.apps.cc.utils;

import java.io.File;
import java.io.FilenameFilter;

public class KFileNameFilter implements FilenameFilter {
	String fileNamePatten = "";

	public KFileNameFilter(String fileNamePatten) throws Exception {
		super();
		this.fileNamePatten = fileNamePatten;
		if(fileNamePatten == null) throw new Exception();
	}

	public boolean accept(File dir, String name) {
		if (fileNamePatten.equals(name))
			return true;
		return false;
	}

}
