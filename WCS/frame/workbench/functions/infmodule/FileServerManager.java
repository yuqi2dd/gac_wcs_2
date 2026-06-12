package workbench.functions.infmodule;

import java.util.Map;

import workbench.core.services.BeanLoader;
import workbench.functions.infmodule.fileserver.IFileServer;
import workbench.functions.infmodule.fileserver.IResponse;
import workbench.functions.infmodule.online.query.OnlineQueryUtil;

/**
 * @author = KevinWong
 * 
 */

public class FileServerManager {
	private static FileServerManager _instance;

	public static FileServerManager getInstance() {
		if (_instance == null) {
			if (BeanLoader.containsBean(FileServerManager.class))
				_instance = (FileServerManager) BeanLoader
						.getBean(FileServerManager.class);
			else
				_instance = new FileServerManager();
		}
		return _instance;
	}

	private IFileServer ifileserver;

	private IResponse iresponse;

	private OnlineQueryUtil mLoader = new OnlineQueryUtil();

	public MessageHeader getBodyByName(String filename, Map paras) {
		return mLoader.loadBodyByName(filename, paras);
	}

	public IFileServer getIfileserver() {
		return ifileserver;
	}

	public IResponse getIresponse() {
		return iresponse;
	}

	public MessageHeader getMessageHeadByName(String filename, Map paras) {
		return mLoader.loadMessageHeaderByName(filename, paras);
	}

	public OnlineQueryUtil getMLoader() {
		return mLoader;
	}

	public void setIfileserver(IFileServer ifileserver) {
		this.ifileserver = ifileserver;
	}

	public void setIresponse(IResponse iresponse) {
		this.iresponse = iresponse;
	}

	public void setMLoader(OnlineQueryUtil loader) {
		mLoader = loader;
	}

	public void startServer() {
		getIfileserver().startServer();
	}

}
