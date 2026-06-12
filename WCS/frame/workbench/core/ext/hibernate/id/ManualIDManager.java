package workbench.core.ext.hibernate.id;

import java.util.HashMap;
import java.util.Map;

import org.hibernate.type.Type;

public class ManualIDManager {
 private static Map idGenMap=new HashMap();
private static ManualIDManager _instance=null;
public static ManualIDManager getInstance(){
	if(_instance==null){
		_instance=new ManualIDManager();
	}
	return _instance;
}
public void addIdGen(String seqName,Type type){
	synchronized (idGenMap) {
		if(!idGenMap.containsKey(seqName)){
			ManualCommonIDGenerator mcd=new ManualCommonIDGenerator(type,seqName);
			idGenMap.put(seqName,mcd);
		}
	}
}
public Object get(String seqName,Type type){
	if(!idGenMap.containsKey(seqName)){
		addIdGen(seqName,type);
	}
	return ((ManualCommonIDGenerator)idGenMap.get(seqName)).generate();
}
 
}
