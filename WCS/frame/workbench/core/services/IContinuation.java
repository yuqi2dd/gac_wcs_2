package workbench.core.services;

import java.io.Serializable;

public interface IContinuation extends Serializable{
	public void continueWith(Object result);
}