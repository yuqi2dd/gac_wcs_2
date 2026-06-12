package workbench.functions.infmodule.online.query;


import java.util.List;
import java.util.Map;

public class ResultSet {
private String name;//查询结果名称 同queryId即交易代码
/**
 * result:数据元素类型Map
 * Map内容为
 * 字段名＋字段值
 * （其中字段值已经进行转码操作）
 * 如果setType是1，则result里面只有一个元素就是Map
 * 如果setType是2，则result里面的元素是detail中的值，其值类型为Map
 */
private List result;//查询结果集 for Detail
private Map nonDetailMap;//在多包交易中，非detail域的值放入到该Map中
/**
 * ListResult:数据元素类型Map
 * Map内容为
 * 字段名＋字段值
 * （其中字段值已经进行转码操作）
 * 如果setType是3,则listResult中记录的是显示在列表中的数据，其基本数据类型是Map,
 * 在记录在list中的顺序就是该明细在报文的顺序。
 */
private List listResult;//查询结果列表显示部分 for List

private int size=-1;//明细笔数，如果是单包交易则该值为1或者0

/**
 * 在线查询类型
 * setType:
 * 1:single   单包
 * 2:multitude&direct  多包全部显示
 * 3:multitude&indirect  多包键值显示，提供链接显示明细
 */
private String resultSetType;

public int getSize(){
	if(size!=-1)
		return size;
	
	size=(this.result!=null? result.size():0);
	return this.size;
}
public void setSize(int sz){
	this.size=sz;
}
public void setName(String nameStr){
	name=nameStr;
}
public String getName(){
	return name;
}
public void setResult(List list){
	result=list;
}
public List getResult(){
	return result;
}
public void setResultSetType(String type ){
	resultSetType=type;
}
public String getResultSetType(){
	return resultSetType;
}
public void setListResult(List listresult){
	listResult=listresult;
}
public List getListResult(){
	return listResult;
}
public Map getRecordById(int id){
  if(id>=0&&size>=0&&size>=id)
  {
	 return (Map)result.get(id);
  }
  return null;
}
public void setNonDetailMap(Map map){
	this.nonDetailMap=map;
}
public Map getNonDetailMap(){
	return this.nonDetailMap;
}
}
