package workbench.core.web;

import java.io.File;

import workbench.core.web.exception.DuplicateFileException;

import com.oreilly.servlet.multipart.DefaultFileRenamePolicy;

public class WBFileRenamePolicy extends DefaultFileRenamePolicy {

	boolean override = false;
	
	
	public WBFileRenamePolicy(boolean override) {
		super();
		this.override = override;
	}


	public File rename(File f) {
		
		if(!override){

			if (f.exists())
				throw new DuplicateFileException(f.getName());
			else
				return f;
			
		} else {
			
			return super.rename(f);
			
		}
			
	}
}
