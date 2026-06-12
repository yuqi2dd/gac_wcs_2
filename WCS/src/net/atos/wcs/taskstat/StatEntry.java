package net.atos.wcs.taskstat;

import java.util.HashMap;
import java.util.Map;

public class StatEntry {
	private String key;
	private Integer count = 0;
	private Map<String, Integer> detailMap = new HashMap<String, Integer>();
	
	public String getKey() {
		return key;
	}
	public void setKey(String key) {
		this.key = key;
	}
	public Integer getCount() {
		return count;
	}
	public void setCount(Integer count) {
		this.count = count;
	}
	public Map<String, Integer> getDetailMap() {
		return detailMap;
	}
	public void setDetailMap(Map<String, Integer> detailMap) {
		this.detailMap = detailMap;
	}
	
	public void addCount(Integer c){
		this.count += c;
	}
	
	public void minusCount(Integer c){
		this.count -= c;
		if(this.count <0)
			this.count = 0;
	}
	
}
