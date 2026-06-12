package workbench.functions.infmodule.batch;

import java.io.File;
import java.sql.Timestamp;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.dom4j.Element;

import workbench.core.java.util.WorkbenchConfig;
import workbench.core.services.BeanLoader;
import workbench.core.xml.dom4j.Dom4jUtils;

public class InterfaceFileLoader {
	private Map interfaceFileFormater = new HashMap(0);

	private static InterfaceFileLoader _instance = null;

	private Map interfaceFileMap = new HashMap(0);

	private Map registerFileXML = new HashMap(0);

	private String interfaceFileXMLRootPath = "/resource/InterfaceFile/";
	
	private String rootPath=WorkbenchConfig.getWorkbenchPath();

	public String getInterfaceFileXMLRootPath() {
		return interfaceFileXMLRootPath;
	}

	public void setInterfaceFileXMLRootPath(String interfaceFileRootPath) {
		this.interfaceFileXMLRootPath = interfaceFileRootPath;
	}

	public static InterfaceFileLoader getInstance() {
		if (_instance == null) {
			if (BeanLoader.containsBean(InterfaceFileLoader.class)) {
				{
					_instance = (InterfaceFileLoader) BeanLoader
							.getBean(InterfaceFileLoader.class);
					_instance.loadAllInstance();
				}
			} else {
				_instance = new InterfaceFileLoader();
				_instance.loadAllInstance();
			}
		}
		return _instance;
	}

	private void loadAllInstance() {
		Iterator it = this.registerFileXML.keySet().iterator();
		while (it.hasNext()) {
			String key = (String) it.next();
			getFileByName((String) registerFileXML.get(key));
		}
	}

	// 获取接口文件定义模板
	public InterfaceFile getFileByName(String name) {

		if (interfaceFileMap.containsKey(name)) {
			InterfaceFile fi=(InterfaceFile) interfaceFileMap.get(name);
			return deepCopyInstance(fi);
		}
		String filepath = interfaceFileXMLRootPath + name + ".xml";
		// File file=new File();
		Element root = Dom4jUtils.loadFromClassPath(filepath);
		InterfaceFile model = parseInterface(root);

		interfaceFileMap.put(name, model);

		return deepCopyInstance(model);
	}
   private InterfaceFile deepCopyInstance(InterfaceFile fi){
	  // InterfaceFile newIns=new InterfaceFile(fi);
       return new InterfaceFile(fi);
   }
	private InterfaceFile parseInterface(Element root) {
		if (root == null)
			return null;
		String id = root.attributeValue("id");
		String recordLength = root.attributeValue("recordLength");
		String fileType = root.attributeValue("fileType");// 文件类型
		String outputpath = root.attributeValue("outputpath");// 文件路径
		if(rootPath!=null&&rootPath.endsWith(File.pathSeparator)){
			outputpath=this.rootPath+File.pathSeparator+outputpath;
		}
		else{
			outputpath=this.rootPath+outputpath;
		}

		String outputFilePath = root.attributeValue("outFileName");// 接口文件类型
		List fields = root.elements("Field");
		InterfaceFile file = new InterfaceFile(id, fileType, outputpath);
		file.setOutPutFileName(outputFilePath);
		file.setRecordLength(recordLength);
		Iterator it = fields.iterator();
		while (it.hasNext()) {
			Element fieldItem = (Element) it.next();
			String fieldname = fieldItem.attributeValue("name");
			String fieldtype = fieldItem.attributeValue("type");
			String length = fieldItem.attributeValue("length");
			String altername = fieldItem.elementText("AlterName");
			String description = fieldItem.elementText("Description");
			String defaultValue = fieldItem.elementText("DefaultValue");
			String fillType=fieldItem.attributeValue("fillType");
			Field field=new Field(fieldname, fieldtype, description, altername, length);
			field.setDefaultValue(defaultValue);
			if(fillType!=null)
				field.setFillType(fillType);
			file.addField(fieldname,field);
		}
		return file;
	}

	// 生成接口文件，内容为contentlist，发送时间为ts
	public InterfaceFile GenerateInterfaceFile(List contentlist, String name,
			Timestamp ts) {
		IBatchFileFormat formatter = this.getBatchFileInstanceByName(name);
		InterfaceFile interfacefile = formatter.generateFile(contentlist, name,
				ts);
		return interfacefile;
	}

	// public InterfaceFile GenerateInterfaceFile(String name){
	// if(this.interfaceFileMap.containsKey(name)){
	// return (InterfaceFile)this.interfaceFileMap.get(name);
	// }else
	// {
	//		  
	// }
	//		
	// IBatchFileFormat formatter=this.getBatchFileInstanceByName(name);
	// InterfaceFile interfacefile=formatter.generateFile(name);
	// return interfacefile;
	// }
	public IBatchFileFormat getBatchFileInstanceByName(String name) {
		return (IBatchFileFormat) interfaceFileFormater.get(name);
	}

	public Map getInterfaceFileFormater() {
		return interfaceFileFormater;
	}

	public void setInterfaceFileFormater(Map batchFileFormater) {
		interfaceFileFormater = batchFileFormater;
	}

	public Map getInterfaceFileMap() {
		return interfaceFileMap;
	}

	public void setInterfaceFileMap(Map interfaceFileMap) {
		this.interfaceFileMap = interfaceFileMap;
	}

	public Map getRegisterFileXML() {
		return registerFileXML;
	}

	public void setRegisterFileXML(Map registerFileXML) {
		this.registerFileXML = registerFileXML;
	}

	// public Map getPathList(){
	// Map result=new HashMap(this.interfaceFileMap.size());
	// Iterator it=interfaceFileMap.entrySet().iterator();
	// while(it.hasNext()){
	// Map.Entry entry=(Map.Entry)it.next();
	// String key=entry.getKey().toString();
	// InterfaceFile value=(InterfaceFile)entry.getValue();
	// result.put(key,value.getFilePath());
	// }
	// return null;
	// }
	// public static void toBeDel(String[]agrs){
	// Map t=new HashMap();
	// t.put("1","1");
	// String[] s=new String[t.size()];
	// t.keySet().toArray(s);
	// List list=new ArrayList();
	// list.addAll(t.keySet());
	// System.out.println(s);
	// }

}
