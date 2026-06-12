package workbench.functions.infmodule.batch;

public interface IFileTransfer {
	public boolean getFileFromHost(String fileName, String targetDir,
			String userName, String password) throws Exception;

	public boolean transferFile(String fileName, String path, String userName,
			String password, long recordLength) throws Exception;
	public boolean transferFile(String fileName, String path,long recordLength) throws Exception;
}
