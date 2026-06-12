package workbench.functions.content.services;

import java.util.HashMap;
import java.util.Map;

public class EditAuthEntity {
	private String userId;
    private Map map=new HashMap();
    
    public EditAuthEntity(String userId){
    	this.userId=userId;
    }
	public Map getMap() {
		return map;
	}
	public void setMap(Map map) {
		this.map = map;
	}
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
	public void addItem(String modelId,String auth){
		String[] authArray=auth.split(",");
		Map authmap=new HashMap(authArray.length);
		for(int i=0;i<authArray.length;i++){
			authmap.put(authArray[i],authArray[i]);
		}
		map.put(modelId,authmap);
		
	}
	public Map getItem(String modelId){
		return (Map)map.get(modelId);
	}
	
}
