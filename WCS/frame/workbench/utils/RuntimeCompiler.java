/**
 * 
 */
package workbench.utils;

import java.io.File;


/**
 * @author CN01396
 * 
 */
public class RuntimeCompiler {
	/*
	 * 编译目录下所有java文件。
	 */
	/*public static int doCompile() {
		int result;
		File f = new File(System.getProperty("user.dir") + File.separator
				+ "temp");
		File[] fList = f.listFiles();
		if (fList.length <= 0) {
			System.out.println("No file found");
			result = -1;
		} else {
			String[] temp = new String[fList.length + 2];
			String s = new String(System.getProperty("user.dir")
					+ File.separator + "bin");
			temp[0] = "-d";
			temp[1] = s;
			for (int i = 0; i < fList.length; i++) {
				temp[i + 2] = fList[i].toString();
			}
			// for (int i = 0; i < fList.length + 2; i++) {
			// System.out.println(temp[i]);
			// }
			result = Main.compile(temp);
			for (int i = 0; i < fList.length; i++) {
				fList[i].delete();
			}
		}
		return result;
	}*/

	/**
	 * @param args
	 *            被编译文件的类名，不包括后缀，也就是生成的类和接口的文件名
	 * 
	 */
	public static int doCompile(String entityClass) {
		int result = -1;
		String[] args = new String[2];
		args[0] = new String("entityDefinitions" + File.pathSeparator
				+ entityClass + ".xml");
		String[] temp = new String[4];
		String s = new String(System.getProperty("user.dir") + File.separator
				+ "bin");
		temp[0] = "-d";
		temp[1] = s;
		temp[2] = new String(System.getProperty("user.dir") + File.separator
				+ "temp"+ File.separator+entityClass+".java");
		temp[3] = new String(System.getProperty("user.dir") + File.separator
				+ "temp"+ File.separator+entityClass+"Interface.java");
//		result = Main.compile(temp);
		return result;
	}
}
