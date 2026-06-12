package workbench.apps.cc.functions.infmodule.message;

/**
 * @author = KevinWong
 * 
 * This thread will last for 10 seconds, if the invalid pacakge(s) reach after
 * that, it(they) will remain in the packMap until server reboot
 */

public class CleanPackMap extends Thread {
	String traceNumber;

	public CleanPackMap(String traceNumber) {
		super();
		this.traceNumber = traceNumber;
	}

	public void run() {
		int time = 10;
		for (int i = 0; i < time; i++) {
			QueryWorkingArea.packMap.remove(traceNumber);
			try {
				sleep(1000);
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
	}
}
