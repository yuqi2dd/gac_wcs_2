package workbench.apps.css.functions.cms;

public class Transaction_ServiceLocator extends org.apache.axis.client.Service implements Transaction_Service {

    public Transaction_ServiceLocator() {
    }


    public Transaction_ServiceLocator(org.apache.axis.EngineConfiguration config) {
        super(config);
    }

    public Transaction_ServiceLocator(java.lang.String wsdlLoc, javax.xml.namespace.QName sName) throws javax.xml.rpc.ServiceException {
        super(wsdlLoc, sName);
    }

    // Use to get a proxy class for TransactionHttpSoap12Endpoint
    private java.lang.String TransactionHttpSoap12Endpoint_address = "http://192.168.101.14:9080/CMSWS/services/Transaction.TransactionHttpSoap12Endpoint/";

    public java.lang.String getTransactionHttpSoap12EndpointAddress() {
        return TransactionHttpSoap12Endpoint_address;
    }

    // The WSDD service name defaults to the port name.
    private java.lang.String TransactionHttpSoap12EndpointWSDDServiceName = "TransactionHttpSoap12Endpoint";

    public java.lang.String getTransactionHttpSoap12EndpointWSDDServiceName() {
        return TransactionHttpSoap12EndpointWSDDServiceName;
    }

    public void setTransactionHttpSoap12EndpointWSDDServiceName(java.lang.String name) {
        TransactionHttpSoap12EndpointWSDDServiceName = name;
    }

    public TransactionPortType getTransactionHttpSoap12Endpoint() throws javax.xml.rpc.ServiceException {
       java.net.URL endpoint;
        try {
            endpoint = new java.net.URL(TransactionHttpSoap12Endpoint_address);
        }
        catch (java.net.MalformedURLException e) {
            throw new javax.xml.rpc.ServiceException(e);
        }
        return getTransactionHttpSoap12Endpoint(endpoint);
    }

    public TransactionPortType getTransactionHttpSoap12Endpoint(java.net.URL portAddress) throws javax.xml.rpc.ServiceException {
        try {
            TransactionSoap12BindingStub _stub = new TransactionSoap12BindingStub(portAddress, this);
            _stub.setPortName(getTransactionHttpSoap12EndpointWSDDServiceName());
            return _stub;
        }
        catch (org.apache.axis.AxisFault e) {
            return null;
        }
    }

    public void setTransactionHttpSoap12EndpointEndpointAddress(java.lang.String address) {
        TransactionHttpSoap12Endpoint_address = address;
    }


    // Use to get a proxy class for TransactionHttpSoap11Endpoint
    private java.lang.String TransactionHttpSoap11Endpoint_address = "http://192.168.101.14:9080/CMSWS/services/Transaction.TransactionHttpSoap11Endpoint/";

    public java.lang.String getTransactionHttpSoap11EndpointAddress() {
        return TransactionHttpSoap11Endpoint_address;
    }

    // The WSDD service name defaults to the port name.
    private java.lang.String TransactionHttpSoap11EndpointWSDDServiceName = "TransactionHttpSoap11Endpoint";

    public java.lang.String getTransactionHttpSoap11EndpointWSDDServiceName() {
        return TransactionHttpSoap11EndpointWSDDServiceName;
    }

    public void setTransactionHttpSoap11EndpointWSDDServiceName(java.lang.String name) {
        TransactionHttpSoap11EndpointWSDDServiceName = name;
    }

    public TransactionPortType getTransactionHttpSoap11Endpoint() throws javax.xml.rpc.ServiceException {
       java.net.URL endpoint;
        try {
            endpoint = new java.net.URL(TransactionHttpSoap11Endpoint_address);
        }
        catch (java.net.MalformedURLException e) {
            throw new javax.xml.rpc.ServiceException(e);
        }
        return getTransactionHttpSoap11Endpoint(endpoint);
    }

    public TransactionPortType getTransactionHttpSoap11Endpoint(java.net.URL portAddress) throws javax.xml.rpc.ServiceException {
        try {
            TransactionSoap11BindingStub _stub = new TransactionSoap11BindingStub(portAddress, this);
            _stub.setPortName(getTransactionHttpSoap11EndpointWSDDServiceName());
            return _stub;
        }
        catch (org.apache.axis.AxisFault e) {
            return null;
        }
    }

    public void setTransactionHttpSoap11EndpointEndpointAddress(java.lang.String address) {
        TransactionHttpSoap11Endpoint_address = address;
    }

    /**
     * For the given interface, get the stub implementation.
     * If this service has no port for the given interface,
     * then ServiceException is thrown.
     * This service has multiple ports for a given interface;
     * the proxy implementation returned may be indeterminate.
     */
    public java.rmi.Remote getPort(Class serviceEndpointInterface) throws javax.xml.rpc.ServiceException {
        try {
            if (TransactionPortType.class.isAssignableFrom(serviceEndpointInterface)) {
                TransactionSoap12BindingStub _stub = new TransactionSoap12BindingStub(new java.net.URL(TransactionHttpSoap12Endpoint_address), this);
                _stub.setPortName(getTransactionHttpSoap12EndpointWSDDServiceName());
                return _stub;
            }
            if (TransactionPortType.class.isAssignableFrom(serviceEndpointInterface)) {
                TransactionSoap11BindingStub _stub = new TransactionSoap11BindingStub(new java.net.URL(TransactionHttpSoap11Endpoint_address), this);
                _stub.setPortName(getTransactionHttpSoap11EndpointWSDDServiceName());
                return _stub;
            }
        }
        catch (java.lang.Throwable t) {
            throw new javax.xml.rpc.ServiceException(t);
        }
        throw new javax.xml.rpc.ServiceException("There is no stub implementation for the interface:  " + (serviceEndpointInterface == null ? "null" : serviceEndpointInterface.getName()));
    }

    /**
     * For the given interface, get the stub implementation.
     * If this service has no port for the given interface,
     * then ServiceException is thrown.
     */
    public java.rmi.Remote getPort(javax.xml.namespace.QName portName, Class serviceEndpointInterface) throws javax.xml.rpc.ServiceException {
        if (portName == null) {
            return getPort(serviceEndpointInterface);
        }
        java.lang.String inputPortName = portName.getLocalPart();
        if ("TransactionHttpSoap12Endpoint".equals(inputPortName)) {
            return getTransactionHttpSoap12Endpoint();
        }
        else if ("TransactionHttpSoap11Endpoint".equals(inputPortName)) {
            return getTransactionHttpSoap11Endpoint();
        }
        else  {
            java.rmi.Remote _stub = getPort(serviceEndpointInterface);
            ((org.apache.axis.client.Stub) _stub).setPortName(portName);
            return _stub;
        }
    }

    public javax.xml.namespace.QName getServiceName() {
        return new javax.xml.namespace.QName("http://inter.webservice.toyota.unisys.com", "Transaction");
    }

    private java.util.HashSet ports = null;

    public java.util.Iterator getPorts() {
        if (ports == null) {
            ports = new java.util.HashSet();
            ports.add(new javax.xml.namespace.QName("http://inter.webservice.toyota.unisys.com", "TransactionHttpSoap12Endpoint"));
            ports.add(new javax.xml.namespace.QName("http://inter.webservice.toyota.unisys.com", "TransactionHttpSoap11Endpoint"));
        }
        return ports.iterator();
    }

    /**
    * Set the endpoint address for the specified port name.
    */
    public void setEndpointAddress(java.lang.String portName, java.lang.String address) throws javax.xml.rpc.ServiceException {
        
if ("TransactionHttpSoap12Endpoint".equals(portName)) {
            setTransactionHttpSoap12EndpointEndpointAddress(address);
        }
        else 
if ("TransactionHttpSoap11Endpoint".equals(portName)) {
            setTransactionHttpSoap11EndpointEndpointAddress(address);
        }
        else 
{ // Unknown Port Name
            throw new javax.xml.rpc.ServiceException(" Cannot set Endpoint Address for Unknown Port" + portName);
        }
    }

    /**
    * Set the endpoint address for the specified port name.
    */
    public void setEndpointAddress(javax.xml.namespace.QName portName, java.lang.String address) throws javax.xml.rpc.ServiceException {
        setEndpointAddress(portName.getLocalPart(), address);
    }

}
