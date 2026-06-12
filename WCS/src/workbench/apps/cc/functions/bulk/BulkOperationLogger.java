package workbench.apps.cc.functions.bulk;

public interface BulkOperationLogger {
    public void logException(Exception exception);
    public void logInfo(String message);
    public void logRedo(Object raw, Exception exception);
}
