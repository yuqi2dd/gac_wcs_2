package workbench.functions.infmodule.fileserver;

/**
 * @author = KevinWong
 * 
 */

public interface IFileServer {

	public void startServer();

	public void stopServer() throws Exception;

	public boolean restartServer();
}
