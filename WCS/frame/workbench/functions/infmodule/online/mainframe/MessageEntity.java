package workbench.functions.infmodule.online.mainframe;

import java.util.ArrayList;
import java.util.HashMap;

import java.util.Map;


import workbench.functions.infmodule.online.query.OLQueryEntity;



public class MessageEntity extends OLQueryEntity{
	
	 protected String resultSetType="4";//4:online modify
	
	 protected byte data[];

	 public MessageEntity(){
		 inputList=new ArrayList();
		 fieldMetaMap=new HashMap();
		 fieldMetaList=new ArrayList();
	 }
	
	 public MessageEntity(MessageEntity ol,Map paras){
		 inputList=new ArrayList();
		 inputList.addAll(ol.getInputList());
		 fieldMetaMap=ol.getFieldMetaMap();
		 inputMap=ol.getInputMap();
		 fieldMetaList=ol.getFieldMetaList();
		 resultSetType=ol.getResultSetType();
		id=ol.getId();
		showName=ol.getShowName();
		detailLayout=ol.getDetailLayout();
	    listLayout=ol.getListLayout();
	    maxLength=ol.getMaxLength();
	    detailSize=ol.getDetailSize();
	    lineSize=ol.getLineSize();
	    String[] searchPartStr=(String[])paras.get("searchPart");
	    if(searchPartStr!=null)
	    	searchPartId=searchPartStr[0];
	    fillInputList(paras);
	 }

	public String getResultSetType() {
		return this.resultSetType;
	}

	public void setResultSetType(String resultSetType) {
		this.resultSetType = resultSetType;
	}

	
     
}
