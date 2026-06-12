package workbench.apps.cc.utils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;

import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;


/*
 * @author KevinWong
 */

public class KFileUtils extends FileUtils {
	/**
	 * 
	 * @param file
	 * @param encodeing
	 * @throws IOException
	 */
	@SuppressWarnings("unchecked")
	public static void trimFileLines(File file,String encodeing) throws IOException {
		List<String> lines = readLines(file,encodeing);
		Iterator<String> it = lines.iterator();
		List<String> trimLines = new ArrayList<String>(lines.size());
		while (it.hasNext()) {
			String line = (String) it.next();
			trimLines.add(line.trim());
		}
		writeLines(file, trimLines);
	}
	/**
	 * 
	 * @param file
	 * @param lines
	 * @param encodeing
	 * @param isAppend
	 */
	public static void writeLines(File file,Collection<?> lines,String encodeing, boolean isAppend) {
		FileOutputStream out = null;
		try {
			out = openOutputStream(file, isAppend);
			IOUtils.writeLines(lines, null, out, encodeing);
		} catch (IOException e) {
			e.printStackTrace();
		}finally {
			IOUtils.closeQuietly(out);
		}
	}
	
    public static FileOutputStream openOutputStream(File file, boolean isAppend) throws IOException {
    	if(!isAppend)
    		return openOutputStream(file);
    	else {
            if (file.exists()) {
                if (file.isDirectory()) {
                    throw new IOException("File '" + file + "' exists but is a directory");
                }
                if (file.canWrite() == false) {
                    throw new IOException("File '" + file + "' cannot be written to");
                }
            } else {
                File parent = file.getParentFile();
                if (parent != null && parent.exists() == false) {
                    if (parent.mkdirs() == false) {
                        throw new IOException("File '" + file + "' could not be created");
                    }
                }
            }
            return new FileOutputStream(file,isAppend);
    	}
    }
    
    public static boolean deleteFile(File dir, String name,
			boolean isDelInSubFloder) throws Exception {
		if (!isDelInSubFloder) {
			File[] matchFiles = dir.listFiles(new KFileNameFilter(name));
			delFiles(matchFiles);
		} else {

		}
		return false;
	}

	public static void delFiles(File[] files)  {
		for (File f : files) {
			try {
				forceDelete(f);
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
    }
	
	public static List<File> searchFileWithinSubFolder(File dir, String fileName) {
		List<File> fileList = new ArrayList<File>(100);
		return fileList;
	}
	
}


