package workbench.apps.cc.functions.dispatch;

import java.util.List;

public class DispatchService {

	public void dispatch(List dispatchRangeList, IDispatchStrategy dispatchStrategy, IWeightCalcStrategy weightCalcStrategy ){
		
		dispatchStrategy.dispatch(dispatchRangeList, weightCalcStrategy);
		
	}
	
}
