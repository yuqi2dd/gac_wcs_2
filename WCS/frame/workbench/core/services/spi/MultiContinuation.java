package workbench.core.services.spi;

import java.util.List;

import workbench.core.services.IContinuation;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 * @since 2006-3-30
 */
public class MultiContinuation implements IContinuation{
	private static final long serialVersionUID = 6989061971496557307L;

	List continuations;
	
	public void setContinuations(List continuations){
		this.continuations = continuations;
	}
	
	public void continueWith(Object result){
		int i,n=continuations.size();
		for(i=0;i<n;i++){
			IContinuation jd = (IContinuation)continuations.get(i);
			jd.continueWith(result);
		}
	}
}
