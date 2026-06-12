package workbench.apps.css.functions.cms;

public interface Transaction_Service extends javax.xml.rpc.Service {
    public java.lang.String getTransactionHttpSoap12EndpointAddress();

    public TransactionPortType getTransactionHttpSoap12Endpoint() throws javax.xml.rpc.ServiceException;

    public TransactionPortType getTransactionHttpSoap12Endpoint(java.net.URL portAddress) throws javax.xml.rpc.ServiceException;
    public java.lang.String getTransactionHttpSoap11EndpointAddress();

    public TransactionPortType getTransactionHttpSoap11Endpoint() throws javax.xml.rpc.ServiceException;

    public TransactionPortType getTransactionHttpSoap11Endpoint(java.net.URL portAddress) throws javax.xml.rpc.ServiceException;
}
