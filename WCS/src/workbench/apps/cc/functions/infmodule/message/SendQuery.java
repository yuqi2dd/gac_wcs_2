package workbench.apps.cc.functions.infmodule.message;

import java.net.SocketException;

/**
 * @author = KevinWong
 * 
 */

public class SendQuery extends Thread {
	private byte[] msg;

	private int maxTryTime = 2;

	private int curTryCounter = 0;

	private String TranceNumber;

	public SendQuery(byte[] msg, String tcn) {
		super();
		this.msg = msg;
		this.TranceNumber = tcn;
	}

	public void run() {
		try {
			SocketHelper.getInstance().sendWithLen(msg);
		} catch (SocketException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			SocketHelper.isConnected = false;
			if (curTryCounter < maxTryTime) {
				curTryCounter++;
				this.run();
			} else {
				QueryWorkingArea.resMap.remove(TranceNumber);
				QueryWorkingArea.resMap.put(TranceNumber, "99");
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
