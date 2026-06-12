package workbench.functions.infmodule.online;



import java.util.Map;

import workbench.core.services.BeanLoader;
import workbench.functions.infmodule.MessageHeader;
import workbench.functions.infmodule.online.query.OLQueryEntity;
import workbench.functions.infmodule.online.query.OnlineQueryUtil;
import workbench.functions.infmodule.online.query.ResultSet;

public class OnlineSearchManager{
private static OnlineSearchManager _instance;
private static OnlineQueryUtil Loader= new OnlineQueryUtil();

private IOnlineQuery  onlineQuery;
private  IGenMessageParas msgParas;
private String rootPath="/resource/onlineQuery/";
public synchronized IOnlineQuery getOnlineQuery(){
	return (IOnlineQuery) BeanLoader.getBean("onlineQuery");
}
public void setOnlineQuery(IOnlineQuery olquery){
	onlineQuery=olquery;
}

public IGenMessageParas getMsgParas() {
	return msgParas;
}
public void setMsgParas(IGenMessageParas msgParas) {
	this.msgParas = msgParas;
}
/**
 * 获取在线查询管理器实例
 * @return
 */
public static OnlineSearchManager getInstance(){
  if(_instance==null)
  {
	  if(BeanLoader.containsBean(OnlineSearchManager.class)){
		  _instance=(OnlineSearchManager)BeanLoader.getBean(OnlineSearchManager.class);
	  }
	  else
		  _instance=new OnlineSearchManager();
	
  }
  return _instance;
}
/**
 * 获取在线查询根目录
 * @return
 */
public String getRootPath(){
	return rootPath;
}
/**
 * 设置在线查询根目录
 * @param path
 */
public void setRootPath(String path){
	this.rootPath=path;
}

//public ResultSet Query(String resultType,String queryId,List input,List fieldMetaList){
//	return onlineQuery.Query(resultType,queryId,input,fieldMetaList);
//}
public ResultSet Query(OLQueryEntity ol,MessageHeader mh){
	return getOnlineQuery().Query(ol,mh);
}
public OLQueryEntity getQueryByName(String name,Map paras){
	return getLoader().loadConfigByName(name,paras);
	//return null;
}
public OLQueryEntity getQueryByName(String name){
	return getLoader().loadConfigByName(name);
	//return null;
}
public MessageHeader getMessageHeaderByName(String name,Map paras){
//	if(paras!=null){
//		msgParas.generateMsgParas(paras);
//	}
	return getLoader().loadMessageHeaderByName(name,paras);
	
}
public  static OnlineQueryUtil getLoader() {
	return Loader;
}
public static void setLoader(OnlineQueryUtil loader) {
	Loader = loader;
}


}
