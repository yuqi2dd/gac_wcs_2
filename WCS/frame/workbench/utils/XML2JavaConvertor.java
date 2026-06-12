package workbench.utils;

import java.io.File;

import javax.xml.transform.Source;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;

/*
 * XML文件转换器，xml文件转换成java 代码
 */
public class XML2JavaConvertor {

	// * 转换目录下所有xml文件，生成java文件	 * 	 */
	/*
	 * public static boolean doConvertEntity() { boolean result = false; String
	 * xml; File f = new File(System.getProperty("user.dir") + File.separator +
	 * "entityDefinitions"); File[] fList = f.listFiles(); if (fList.length <=
	 * 0) { System.out.println("No file found"); result = true; } try {
	 * javax.xml.transform.Source xslSource =
	 * 
	 * new javax.xml.transform.stream.StreamSource("xsl" + File.separator +
	 * "myMain.xsl");
	 * 
	 * javax.xml.transform.Result resultOut =
	 * 
	 * new javax.xml.transform.stream.StreamResult(System.out);
	 * 
	 * TransformerFactory factory = TransformerFactory.newInstance();
	 * 
	 * Transformer transformer = factory.newTransformer(xslSource);
	 * 
	 * for (int i = 0; i < fList.length; i++) { if
	 * (fList[i].toString().endsWith(".xml")) { xml = fList[i].toString();
	 * Source xmlSource =
	 * 
	 * new javax.xml.transform.stream.StreamSource( new File("entityDefinitions" +
	 * File.separator + xml + ".xml")); transformer.transform(xmlSource,
	 * resultOut); } } return true; } catch (Exception e) {
	 * 
	 * e.printStackTrace(); return false; } }
	 */
	/**
	 * 转换特定xml文件，
	 * 
	 * @param args
	 *            被转换文件的名字，不包括后缀，也就是生成的类文件名
	 * 
	 */
	public static boolean doConvertEntity(String entityClass) {
		/*
		 * boolean result = false; String[] args = new String[2]; args[0] = new
		 * String("entityDefinitions" + File.separator + entityClass + ".xml"); //
		 * xml file to be transfer
		 * 
		 * args[1] = new String("xsl" + File.separator + "myMain.xsl");//xsl
		 * template try {
		 * 
		 * StyleSheet.main(args); result = true; } catch (Exception e) {
		 * e.printStackTrace(); result = false; } return result; }
		 */
		try {

			Source xmlSource =

			new javax.xml.transform.stream.StreamSource(
					new File("entityDefinitions" + File.separator + entityClass
							+ ".xml"));// xml源文件

			javax.xml.transform.Source xslSource =

			new javax.xml.transform.stream.StreamSource("xsl" + File.separator
					+ "ClassTemplate.xsl");// xsl模板文件

			TransformerFactory factory = TransformerFactory.newInstance();

			Transformer transformer = factory.newTransformer(xslSource);

			javax.xml.transform.Result result =

			new javax.xml.transform.stream.StreamResult(new File(System
					.getProperty("user.dir")
					+ File.separator
					+ "temp"
					+ File.separator
					+ entityClass
					+ ".java"));// 生成结果文件-java 源文件
			transformer.transform(xmlSource, result); // 转换

			xslSource =

			new javax.xml.transform.stream.StreamSource(new File("xsl"
					+ File.separator + "InterfaceTemplate.xsl"));// xsl模板
			transformer = factory.newTransformer(xslSource);// 重新生成
			result = new javax.xml.transform.stream.StreamResult(new File(
					System.getProperty("user.dir") + File.separator + "temp"
							+ File.separator + entityClass + "Interface.java"));// 目标文件
			transformer.transform(xmlSource, result);//

			return true;
		} catch (Exception e) {

			e.printStackTrace();
			return false;
		}
	}
}
