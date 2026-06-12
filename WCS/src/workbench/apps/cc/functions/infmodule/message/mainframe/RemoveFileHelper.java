package workbench.apps.cc.functions.infmodule.message.mainframe;

import java.io.File;

/**
 * @author = KevinWong
 * 
 */

public class RemoveFileHelper extends Thread {
	private File file;

	public RemoveFileHelper(File file) {
		super();
		this.file = file;
	}

	public void run() {
		int maxTry = 10;
		int cur = 0;
		while (file.exists() || cur < maxTry) {
			file.delete();
			cur++;
			try {
				sleep(1000);
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
	}
}
