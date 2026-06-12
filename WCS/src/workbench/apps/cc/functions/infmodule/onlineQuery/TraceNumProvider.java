package workbench.apps.cc.functions.infmodule.onlineQuery;

/**
 * @author = KevinWong
 * 
 */

public class TraceNumProvider {

	public static int i = 0;

	public static synchronized String getTraceNum() {
		return String.valueOf(i++);
	}

	/**
	 * @param args
	 */

	public static void toBeDel(String[] args) {
		// TODO Auto-generated method stub

	}

}
