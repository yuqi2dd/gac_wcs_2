package workbench.core.xml.dom4j;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.io.StringWriter;
import java.io.Writer;
import java.util.Arrays;
import java.util.List;
import java.util.StringTokenizer;

import org.apache.commons.lang.StringUtils;
import org.dom4j.Document;
import org.dom4j.DocumentHelper;
import org.dom4j.DocumentType;
import org.dom4j.Element;
import org.dom4j.io.OutputFormat;
import org.dom4j.io.SAXReader;
import org.dom4j.io.XMLWriter;
import org.xml.sax.InputSource;

import workbench.exceptions.global.exceptions.Exceptions;
import workbench.utils.IoUtils;

public class Dom4jUtils {
	public static Element load(InputSource is){
		SAXReader rd = new SAXReader();
		try{
			rd.setMergeAdjacentText(true);
			rd.setEncoding(null);
			rd.setStripWhitespaceText(true);
			rd.setValidation(false);
			rd.setIgnoreComments(true);
			rd.setEntityResolver(IgnoreEntityResolver.SINGLETON);
			Document doc = rd.read(is);
			doc.normalize();
			return doc.getRootElement();
		}catch(Exception e){
			System.out.println(e);
			throw Exceptions.source(e);
		}
	}	
	
	public static Element load(File file){
		SAXReader rd = new SAXReader();
		try{
			rd.setMergeAdjacentText(true);
			rd.setEncoding(null);
			rd.setStripWhitespaceText(true);
			rd.setValidation(false);
			rd.setIgnoreComments(true);
			rd.setEntityResolver(IgnoreEntityResolver.SINGLETON);
			Document doc = rd.read(file);
			doc.normalize();
			return doc.getRootElement();
		}catch(Exception e){
			throw Exceptions.source(e);
		}
	}
	
	public static Element load(String text){
		try{
			Document doc = DocumentHelper.parseText(text);
			doc.normalize();
			return doc.getRootElement();
		}catch(Exception e){
			throw Exceptions.source(e);
		}
	}
	
	public static Element loadFromClassPath(String path){
		InputStream is = Dom4jUtils.class.getResourceAsStream(path);
		try{
			return Dom4jUtils.load(new InputSource(is));
		}finally{
			IoUtils.safeClose(is);
		}		
	}
	
	public static Element load(String systemId, String text){
        Document result = null;

        SAXReader reader = new SAXReader();
        String encoding = getEncoding(text);

        InputSource source = new InputSource(new StringReader(text));
        source.setEncoding(encoding);
        source.setSystemId(systemId);

        try{
        	result = reader.read(source);
        }catch(Exception e){
        	throw Exceptions.source(e);
        }

        // if the XML parser doesn't provide a way to retrieve the encoding,
        // specify it manually
        if (result.getXMLEncoding() == null) {
            result.setXMLEncoding(encoding);
        }

        return result.getRootElement();		
	}
	
    public static String getEncoding(String text) {
        String result = null;

        String xml = text.trim();

        if (xml.startsWith("<?xml")) {
            int end = xml.indexOf("?>");
            String sub = xml.substring(0, end);
            StringTokenizer tokens = new StringTokenizer(sub, " =\"\'");

            while (tokens.hasMoreTokens()) {
                String token = tokens.nextToken();

                if ("encoding".equals(token)) {
                    if (tokens.hasMoreTokens()) {
                        result = tokens.nextToken();
                    }

                    break;
                }
            }
        }

        return result;
    }	
	
	public static String getDocTypeDeclaration(Element elm){
		Document doc = elm.getDocument();
		return getDocTypeDeclaration(doc);
	}
	
	public static String getDocTypeDeclaration(Document doc){
		DocumentType docType = doc.getDocType();
		return docType.asXML();
	}
	
	public static Element createElement(String name){
		return DocumentHelper.createElement(name);
	}
	
	public static void prettyPrint(Element elm, Writer out){
        try {
        	OutputFormat fmt = new OutputFormat();
        	fmt.setIndent(true);
        	fmt.setNewLineAfterDeclaration(true);
        	fmt.setIndentSize(2);
        	fmt.setNewlines(true);
            XMLWriter writer = new XMLWriter(out, fmt);
            
            writer.write(elm);
            
            writer.flush();
            
        } catch (IOException e) {
            throw Exceptions.source(e);
        }
	}
	
	public static String getPrettyXml(Element elm){
		StringWriter out = new StringWriter();
		prettyPrint(elm,out);
		return out.toString();
	}
	
	public static void saveTo(Element elm, File file){
		FileOutputStream out = null;
        try {
        	out = new FileOutputStream(file);
        	OutputFormat fmt = new OutputFormat();
        	fmt.setIndent(true);
        	//fmt.setEncoding("gb2312");
        	fmt.setEncoding("UTF-8");
        	fmt.setNewLineAfterDeclaration(true);
        	fmt.setIndentSize(2);
        	fmt.setNewlines(true);
            XMLWriter writer = new XMLWriter(out, fmt);
            
            writer.startDocument();
            writer.write(elm);
            writer.endDocument();
            
            writer.flush();
            
        } catch (Exception e) {
            throw Exceptions.source(e);
        }finally{
        	IoUtils.safeClose(out);
        }
	}
	
	public static List splitChildText(Element elm, String childName){
		String text = elm.elementText(childName);
		if(text == null)
			return null;
		String[] list = StringUtils.split(text,",");
		return Arrays.asList(list);
	}
	
	public static void setChildText(Element elm, String childName, String value){
		if(value == null)
			value = "";
		Element child = elm.element(childName);
		if(child == null)
			elm.addElement(childName);
		child.setText(value);
	}
}