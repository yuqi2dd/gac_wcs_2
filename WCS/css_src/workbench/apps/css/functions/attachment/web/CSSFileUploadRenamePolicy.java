package workbench.apps.css.functions.attachment.web;

import java.io.File;
import java.io.IOException;

import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang.StringUtils;

import com.oreilly.servlet.multipart.FileRenamePolicy;

public class CSSFileUploadRenamePolicy implements FileRenamePolicy {
	
	static private final String EXT_SEPERATOR = ".";
	static private final String DUP_FILE_COUNT_PREFIX = "_";
	static private final String DUP_FILE_COUNT_INIT = "0001";
	
	private String fileNameBody;

	public CSSFileUploadRenamePolicy(String fileNameBody)
    {
		this.fileNameBody = fileNameBody; 
    }
	
	public File rename(File f)
    {
		String ext = FilenameUtils.getExtension(f.getName());
		String newFullName = 
			this.fileNameBody + DUP_FILE_COUNT_PREFIX + DUP_FILE_COUNT_INIT + EXT_SEPERATOR + ext;
		
		String path = f.getParent();
		File newFile = new File(path, newFullName);		
		String newName = newFullName;
		
		for(int count = 2; newFile.exists() && count < 9999; count++) {
			String countStr = StringUtils.leftPad(Integer.toString(count), 4, '0');
			newName = this.fileNameBody + DUP_FILE_COUNT_PREFIX + countStr + EXT_SEPERATOR +ext;
			newFile = new File(path, newName);
		}
		
		try {
            newFile.createNewFile();
        } catch(IOException ignored) {
            return null;
        }     

        return newFile;
    }

  
}
