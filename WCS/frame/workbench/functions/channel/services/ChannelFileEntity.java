package workbench.functions.channel.services;

import java.io.File;

import workbench.utils.FileFilterImp;

/**
 * @author = KevinWong
 * 
 */

public class ChannelFileEntity {
	private boolean isBatch;

	private boolean isFail;

	private File directory;

	/**
	 * fileArray:
	 */
	private File[] fileArray;

	private String channelName;

	public ChannelFileEntity(ChannelEntity signalEntity, File directory) {
		super();
		this.directory = directory;
		this.channelName = signalEntity.getChannelName();
		isBatch = false;
		fileArray = directory.listFiles(new FileFilterImp("dat"));
		int index;
		String tmpDir = directory.getPath();
		index = tmpDir.lastIndexOf('\\') + 1;
		if(0=="err".compareToIgnoreCase(tmpDir.substring(index)))
			isFail = true;
		else
			isFail = false;
	}

	public ChannelFileEntity(BatchChannelEntity batchEntity, File directory) {
		super();
		this.directory = directory;
		this.channelName = batchEntity.getChannelName();
		isBatch = true;
		fileArray = directory.listFiles(new FileFilterImp("dat"));
		int index;
		String tmpDir = directory.getPath();
		index = tmpDir.lastIndexOf('\\') + 1;
		if(0=="err".compareToIgnoreCase(tmpDir.substring(index)))
			isFail = true;
		else
			isFail = false;
	}

	public boolean isBatch() {
		if (isBatch)
			return true;
		else
			return false;
	}

	public boolean isFail() {
		if (isFail)
			return true;
		else
			return false;
	}

	public ChannelFileEntity(File f, String channelType) {
		super();
		this.directory = f;
		this.channelName = channelType;
	}

	public String getChannelName() {
		return channelName;
	}

	public void setChannelName(String channelType) {
		this.channelName = channelType;
	}

	public File getDir() {
		return directory;
	}

	public void setDir(File f) {
		this.directory = f;
	}

	public File[] getFileArray() {
		return fileArray;
	}

	public void setFileArray(File[] fileArray) {
		this.fileArray = fileArray;
	}
}
