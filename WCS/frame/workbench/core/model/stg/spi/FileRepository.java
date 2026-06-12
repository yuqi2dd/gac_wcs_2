package workbench.core.model.stg.spi;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

import workbench.core.model.stg.IRepository;
import workbench.exceptions.Debug;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.utils.FileUtils;

public class FileRepository implements IRepository{
	File rootPath;
	String fileExt;
	
	public FileRepository(){}
	
	public FileRepository(File rootPath){
		Debug.check(rootPath);
		this.rootPath = rootPath;
	}
	
	public String getFileExt() {
		return fileExt;
	}

	public void setFileExt(String fileExt) {
		this.fileExt = fileExt;
	}

	public File getRootPath() {
		return rootPath;
	}

	public void setRootPath(File rootPath) {
		this.rootPath = rootPath;
	}
	
	public File getFile(String id){
		Debug.check(id);
		File file = new File(rootPath,fileExt == null ? id:id+fileExt);
		return file;
	}	
	
	public InputStream getInputStream(String id){
		try{
			return new FileInputStream(getFile(id));
		}catch(IOException e){
			throw Exceptions.source(e);
		}
	}
	
	public boolean exists(String id) {
		return getFile(id).exists();
	}

	public Object load(String id) {
		return FileUtils.loadObject(getFile(id));
	}

	public boolean remove(String id) {
		return getFile(id).delete();
	}

	public void save(String id, Object o) {
		FileUtils.saveObject(getFile(id),o);		
	}

}
