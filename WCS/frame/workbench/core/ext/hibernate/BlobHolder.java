package workbench.core.ext.hibernate;

import java.io.Serializable;

public class BlobHolder implements Serializable{
	private static final long serialVersionUID = 7510290573519861692L;
	
	byte[] bytes;
	
	public BlobHolder(byte[] bytes){
		this.bytes = bytes;
	}
	
	public byte[] getBytes(){
		return bytes;
	}
}
