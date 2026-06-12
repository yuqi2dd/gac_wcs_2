/**
 * WaiveCollectionPenalty_ServiceLocator.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package workbench.apps.css.functions.cms;

public class WaiveCollectionPenalty_ServiceLocator extends org.apache.axis.client.Service implements WaiveCollectionPenalty_Service {

    public WaiveCollectionPenalty_ServiceLocator() {
    }


    public WaiveCollectionPenalty_ServiceLocator(org.apache.axis.EngineConfiguration config) {
        super(config);
    }

    public WaiveCollectionPenalty_ServiceLocator(java.lang.String wsdlLoc, javax.xml.namespace.QName sName) throws javax.xml.rpc.ServiceException {
        super(wsdlLoc, sName);
    }

    // Use to get a proxy class for WaiveCollectionPenaltyHttpSoap12Endpoint
    private java.lang.String WaiveCollectionPenaltyHttpSoap12Endpoint_address = "";

    public java.lang.String getWaiveCollectionPenaltyHttpSoap12EndpointAddress() {
        return WaiveCollectionPenaltyHttpSoap12Endpoint_address;
    }

    // The WSDD service name defaults to the port name.
    private java.lang.String WaiveCollectionPenaltyHttpSoap12EndpointWSDDServiceName = "WaiveCollectionPenaltyHttpSoap12Endpoint";

    public java.lang.String getWaiveCollectionPenaltyHttpSoap12EndpointWSDDServiceName() {
        return WaiveCollectionPenaltyHttpSoap12EndpointWSDDServiceName;
    }

    public void setWaiveCollectionPenaltyHttpSoap12EndpointWSDDServiceName(java.lang.String name) {
        WaiveCollectionPenaltyHttpSoap12EndpointWSDDServiceName = name;
    }

    public WaiveCollectionPenaltyPortType getWaiveCollectionPenaltyHttpSoap12Endpoint() throws javax.xml.rpc.ServiceException {
       java.net.URL endpoint;
        try {
            endpoint = new java.net.URL(WaiveCollectionPenaltyHttpSoap12Endpoint_address);
        }
        catch (java.net.MalformedURLException e) {
            throw new javax.xml.rpc.ServiceException(e);
        }
        return getWaiveCollectionPenaltyHttpSoap12Endpoint(endpoint);
    }

    public WaiveCollectionPenaltyPortType getWaiveCollectionPenaltyHttpSoap12Endpoint(java.net.URL portAddress) throws javax.xml.rpc.ServiceException {
        try {
            WaiveCollectionPenaltySoap12BindingStub _stub = new WaiveCollectionPenaltySoap12BindingStub(portAddress, this);
            _stub.setPortName(getWaiveCollectionPenaltyHttpSoap12EndpointWSDDServiceName());
            return _stub;
        }
        catch (org.apache.axis.AxisFault e) {
            return null;
        }
    }

    public void setWaiveCollectionPenaltyHttpSoap12EndpointEndpointAddress(java.lang.String address) {
        WaiveCollectionPenaltyHttpSoap12Endpoint_address = address;
    }


    // Use to get a proxy class for WaiveCollectionPenaltyHttpSoap11Endpoint
    private java.lang.String WaiveCollectionPenaltyHttpSoap11Endpoint_address = "";

    public java.lang.String getWaiveCollectionPenaltyHttpSoap11EndpointAddress() {
        return WaiveCollectionPenaltyHttpSoap11Endpoint_address;
    }

    // The WSDD service name defaults to the port name.
    private java.lang.String WaiveCollectionPenaltyHttpSoap11EndpointWSDDServiceName = "WaiveCollectionPenaltyHttpSoap11Endpoint";

    public java.lang.String getWaiveCollectionPenaltyHttpSoap11EndpointWSDDServiceName() {
        return WaiveCollectionPenaltyHttpSoap11EndpointWSDDServiceName;
    }

    public void setWaiveCollectionPenaltyHttpSoap11EndpointWSDDServiceName(java.lang.String name) {
        WaiveCollectionPenaltyHttpSoap11EndpointWSDDServiceName = name;
    }

    public WaiveCollectionPenaltyPortType getWaiveCollectionPenaltyHttpSoap11Endpoint() throws javax.xml.rpc.ServiceException {
       java.net.URL endpoint;
        try {
            endpoint = new java.net.URL(WaiveCollectionPenaltyHttpSoap11Endpoint_address);
        }
        catch (java.net.MalformedURLException e) {
            throw new javax.xml.rpc.ServiceException(e);
        }
        return getWaiveCollectionPenaltyHttpSoap11Endpoint(endpoint);
    }

    public WaiveCollectionPenaltyPortType getWaiveCollectionPenaltyHttpSoap11Endpoint(java.net.URL portAddress) throws javax.xml.rpc.ServiceException {
        try {
            WaiveCollectionPenaltySoap11BindingStub _stub = new WaiveCollectionPenaltySoap11BindingStub(portAddress, this);
            _stub.setPortName(getWaiveCollectionPenaltyHttpSoap11EndpointWSDDServiceName());
            return _stub;
        }
        catch (org.apache.axis.AxisFault e) {
            return null;
        }
    }

    public void setWaiveCollectionPenaltyHttpSoap11EndpointEndpointAddress(java.lang.String address) {
        WaiveCollectionPenaltyHttpSoap11Endpoint_address = address;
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
            if (WaiveCollectionPenaltyPortType.class.isAssignableFrom(serviceEndpointInterface)) {
                WaiveCollectionPenaltySoap12BindingStub _stub = new WaiveCollectionPenaltySoap12BindingStub(new java.net.URL(WaiveCollectionPenaltyHttpSoap12Endpoint_address), this);
                _stub.setPortName(getWaiveCollectionPenaltyHttpSoap12EndpointWSDDServiceName());
                return _stub;
            }
            if (WaiveCollectionPenaltyPortType.class.isAssignableFrom(serviceEndpointInterface)) {
                WaiveCollectionPenaltySoap11BindingStub _stub = new WaiveCollectionPenaltySoap11BindingStub(new java.net.URL(WaiveCollectionPenaltyHttpSoap11Endpoint_address), this);
                _stub.setPortName(getWaiveCollectionPenaltyHttpSoap11EndpointWSDDServiceName());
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
        if ("WaiveCollectionPenaltyHttpSoap12Endpoint".equals(inputPortName)) {
            return getWaiveCollectionPenaltyHttpSoap12Endpoint();
        }
        else if ("WaiveCollectionPenaltyHttpSoap11Endpoint".equals(inputPortName)) {
            return getWaiveCollectionPenaltyHttpSoap11Endpoint();
        }
        else  {
            java.rmi.Remote _stub = getPort(serviceEndpointInterface);
            ((org.apache.axis.client.Stub) _stub).setPortName(portName);
            return _stub;
        }
    }

    public javax.xml.namespace.QName getServiceName() {
        return new javax.xml.namespace.QName("http://inter.webservice.toyota.unisys.com", "WaiveCollectionPenalty");
    }

    private java.util.HashSet ports = null;

    public java.util.Iterator getPorts() {
        if (ports == null) {
            ports = new java.util.HashSet();
            ports.add(new javax.xml.namespace.QName("http://inter.webservice.toyota.unisys.com", "WaiveCollectionPenaltyHttpSoap12Endpoint"));
            ports.add(new javax.xml.namespace.QName("http://inter.webservice.toyota.unisys.com", "WaiveCollectionPenaltyHttpSoap11Endpoint"));
        }
        return ports.iterator();
    }

    /**
    * Set the endpoint address for the specified port name.
    */
    public void setEndpointAddress(java.lang.String portName, java.lang.String address) throws javax.xml.rpc.ServiceException {
        
if ("WaiveCollectionPenaltyHttpSoap12Endpoint".equals(portName)) {
            setWaiveCollectionPenaltyHttpSoap12EndpointEndpointAddress(address);
        }
        else 
if ("WaiveCollectionPenaltyHttpSoap11Endpoint".equals(portName)) {
            setWaiveCollectionPenaltyHttpSoap11EndpointEndpointAddress(address);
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
