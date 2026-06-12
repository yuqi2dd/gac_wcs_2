package workbench.apps.cc.functions.bulk;

import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public abstract class AbstractIterationSource implements BulkOperationSource {

	protected static Log logger = LogFactory.getLog(AbstractIterationSource.class);
    protected BulkOperationProcess bulkOperationProcess;
    
    public AbstractIterationSource() {
        super();
    }

    public void setBulkOperationProcess(BulkOperationProcess bulkOperationProcess) {
        this.bulkOperationProcess = bulkOperationProcess;
    }

    public void startIteration(Map context) {
        try
        {
            bulkOperationProcess.onSourceStart(context);
            iteration(context);
        }
        catch(Exception exception)
        {
            bulkOperationProcess.onSourceError(context, exception);
        }
        finally
        {
            bulkOperationProcess.onSourceEnd(context);
        }
    }
    
    protected abstract void iteration(Map context) throws Exception;

}
