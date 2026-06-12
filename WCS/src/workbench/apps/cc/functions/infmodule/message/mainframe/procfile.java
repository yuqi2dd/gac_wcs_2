package workbench.apps.cc.functions.infmodule.message.mainframe;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;

import workbench.functions.infmodule.message.Decoder;

/**
 * @author = KevinWong
 * 
 */

public class procfile extends Thread {

	private String sourceFile, tarFile;

	private long recLength;

	public procfile(String sourceFile, String tarFile, long recLength) {
		super();
		this.sourceFile = sourceFile;
		this.tarFile = tarFile;
		this.recLength = recLength;
	}
	
	public void run() {
		RandomAccessFile sour = null;
		RandomAccessFile tar = null;
		try {
			sour = new RandomAccessFile(sourceFile, "r");
			File f = new File(tarFile);
			if (f.exists()) {
				f.delete();
			}
			tar = new RandomAccessFile(tarFile, "rw");
			// if the file is too large, this convert will cause a problem
			byte[] b = new byte[(int) recLength];
			int num;
			num = sour.read(b);
			while (num != -1) {
				byte[] mid = new byte[num];
				System.arraycopy(b, 0, mid, 0, num);
				tar.write(Decoder.a2eBytetoByteArray(mid));
				sleep(10);
				num = sour.read(b);
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} finally {
			try {
				if(sour!=null)
					sour.close();
				if(tar!=null)
					tar.close();
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
	}
}
