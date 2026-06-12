package workbench.apps.cc.functions.bulk;

import java.util.List;
import java.util.Map;

import workbench.exceptions.global.exceptions.OperationExecutionException;

public class SequentialOperationProcess implements ServiceOperationProcess {

    private List processList = null;
    
    public SequentialOperationProcess() {
        super();
        // TODO Auto-generated constructor stub
    }

    public List getProcessList() {
        return processList;
    }

    public void setProcessList(List processList) {
        this.processList = processList;
    }

    public void execute(Map context) throws OperationExecutionException {
        try
        {
            if (processList != null)
            {
                ServiceOperationProcess process = null;
                for (int i = 0; i < processList.size(); i++)
                {
                    process = (ServiceOperationProcess) processList.get(i);
                    process.execute(context);
                }
            }
        }
        catch (Exception exception)
        {
            throw new OperationExecutionException(exception.getMessage(), exception);
        }
    }
    
}
