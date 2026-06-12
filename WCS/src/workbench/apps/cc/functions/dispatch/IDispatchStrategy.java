package workbench.apps.cc.functions.dispatch;

import java.util.List;

public interface IDispatchStrategy {
	
	public void dispatch(List list, IWeightCalcStrategy calcStrategy);
}
