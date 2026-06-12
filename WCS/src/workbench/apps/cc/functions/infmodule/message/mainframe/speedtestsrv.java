package workbench.apps.cc.functions.infmodule.message.mainframe;


import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.net.ServerSocket;
import java.net.Socket;

public class speedtestsrv {
	public static void toBeDel(String[] string) throws IOException {
		ServerSocket server = new ServerSocket(6000);
		while (true) {
			Socket s = server.accept();
			new transfer(s).start();
		}
	}
}

class transfer extends Thread {
	public Socket s;

	public InputStream is;

	public OutputStream os;

	public transfer(Socket s) {
		this.s = s;
	}

	public void run() {
		try {
			is = new DataInputStream(
					new BufferedInputStream(s.getInputStream()));
			os = new DataOutputStream(new BufferedOutputStream(s
					.getOutputStream()));
			RandomAccessFile raf = new RandomAccessFile(
					"e:/sc_win_srv_2003_r2_enterprise_vl_cd2.iso", "rw");
			byte[] b = new byte[1024];
			int num = raf.read(b);
			while (num != -1) {
				os.write(b, 0, num);
				num = raf.read(b);
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} finally {
			try {
				is.close();
				os.close();
				s.close();
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
	}

}
