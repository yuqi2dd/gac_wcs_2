/**
 * ODICalculation_ServiceLocator.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package workbench.apps.css.functions.cms;

public class ODICalculation_ServiceLocator extends org.apache.axis.client.Service implements ODICalculation_Service {

    public ODICalculation_ServiceLocator() {
    }


    public ODICalculation_ServiceLocator(org.apache.axis.EngineConfiguration config) {
        super(config);
    }

    public ODICalculation_ServiceLocator(java.lang.String wsdlLoc, javax.xml.namespace.QName sName) throws javax.xml.rpc.ServiceException {
        super(wsdlLoc, sName);
    }

    // Use to get a proxy class for ODICalculationHttpSoap11Endpoint
    private java.lang.String ODICalculationHttpSoap11Endpoint_address = "";

    public java.lang.String getODICalculationHttpSoap11EndpointAddress() {
        return ODICalculationHttpSoap11Endpoint_address;
    }

    // The WSDD service name defaults to the port name.
    private java.lang.String ODICalculationHttpSoap11EndpointWSDDServiceName = "ODICalculationHttpSoap11Endpoint";

    public java.lang.String getODICalculationHttpSoap11EndpointWSDDServiceName() {
        return ODICalculationHttpSoap11EndpointWSDDServiceName;
    }

    public void setODICalculationHttpSoap11EndpointWSDDServiceName(java.lang.String name) {
        ODICalculationHttpSoap11EndpointWSDDServiceName = name;
    }

    public ODICalculationPortType getODICalculationHttpSoap11Endpoint() throws javax.xml.rpc.ServiceException {
       java.net.URL endpoint;
        try {
            endpoint = new java.net.URL(ODICalculationHttpSoap11Endpoint_address);
        }
        catch (java.net.MalformedURLException e) {
            throw new javax.xml.rpc.ServiceException(e);
        }
        return getODICalculationHttpSoap11Endpoint(endpoint);
    }

    public ODICalculationPortType getODICalculationHttpSoap11Endpoint(java.net.URL portAddress) throws javax.xml.rpc.ServiceException {
        try {
            ODICalculationSoap11BindingStub _stub = new ODICalculationSoap11BindingStub(portAddress, this);
            _stub.setPortName(getODICalculationHttpSoap11EndpointWSDDServiceName());
            return _stub;
        }
        catch (org.apache.axis.AxisFault e) {
            return null;
        }
    }

    public void setODICalculationHttpSoap11EndpointEndpointAddress(java.lang.String address) {
        ODICalculationHttpSoap11Endpoint_address = address;
    }


    // Use to get a proxy class for ODICalculationHttpSoap12Endpoint
    private java.lang.String ODICalculationHttpSoap12Endpoint_address = "";

    public java.lang.String getODICalculationHttpSoap12EndpointAddress() {
        return ODICalculationHttpSoap12Endpoint_address;
    }

    // The WSDD service name defaults to the port name.
    private java.lang.String ODICalculationHttpSoap12EndpointWSDDServiceName = "ODICalculationHttpSoap12Endpoint";

    public java.lang.String getODICalculationHttpSoap12EndpointWSDDServiceName() {
        return ODICalculationHttpSoap12EndpointWSDDServiceName;
    }

    public void setODICalculationHttpSoap12EndpointWSDDServiceName(java.lang.String name) {
        ODICalculationHttpSoap12EndpointWSDDServiceName = name;
    }

    public ODICalculationPortType getODICalculationHttpSoap12Endpoint() throws javax.xml.rpc.ServiceException {
       java.net.URL endpoint;
        try {
            endpoint = new java.net.URL(ODICalculationHttpSoap12Endpoint_address);
        }
        catch (java.net.MalformedURLException e) {
            throw new javax.xml.rpc.ServiceException(e);
        }
        return getODICalculationHttpSoap12Endpoint(endpoint);
    }

    public ODICalculationPortType getODICalculationHttpSoap12Endpoint(java.net.URL portAddress) throws javax.xml.rpc.ServiceException {
        try {
            ODICalculationSoap12BindingStub _stub = new ODICalculationSoap12BindingStub(portAddress, this);
            _stub.setPortName(getODICalculationHttpSoap12EndpointWSDDServiceName());
            return _stub;
        }
        catch (org.apache.axis.AxisFault e) {
            return null;
        }
    }

    public void setODICalculationHttpSoap12EndpointEndpointAddress(java.lang.String address) {
        ODICalculationHttpSoap12Endpoint_address = address;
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
            if (ODICalculationPortType.class.isAssignableFrom(serviceEndpointInterface)) {
                ODICalculationSoap11BindingStub _stub = new ODICalculationSoap11BindingStub(new java.net.URL(ODICalculationHttpSoap11Endpoint_address), this);
                _stub.setPortName(getODICalculationHttpSoap11EndpointWSDDServiceName());
                return _stub;
            }
            if (ODICalculationPortType.class.isAssignableFrom(serviceEndpointInterface)) {
                ODICalculationSoap12BindingStub _stub = new ODICalculationSoap12BindingStub(new java.net.URL(ODICalculationHttpSoap12Endpoint_address), this);
                _stub.setPortName(getODICalculationHttpSoap12EndpointWSDDServiceName());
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
        if ("ODICalculationHttpSoap11Endpoint".equals(inputPortName)) {
            return getODICalculationHttpSoap11Endpoint();
        }
        else if ("ODICalculationHttpSoap12Endpoint".equals(inputPortName)) {
            return getODICalculationHttpSoap12Endpoint();
        }
        else  {
            java.rmi.Remote _stub = getPort(serviceEndpointInterface);
            ((org.apache.axis.client.Stub) _stub).setPortName(portName);
            return _stub;
        }
    }

    public javax.xml.namespace.QName getServiceName() {
        return new javax.xml.namespace.QName("http://inter.webservice.toyota.unisys.com", "ODICalculation");
    }

    private java.util.HashSet ports = null;

    public java.util.Iterator getPorts() {
        if (ports == null) {
            ports = new java.util.HashSet();
            ports.add(new javax.xml.namespace.QName("http://inter.webservice.toyota.unisys.com", "ODICalculationHttpSoap11Endpoint"));
            ports.add(new javax.xml.namespace.QName("http://inter.webservice.toyota.unisys.com", "ODICalculationHttpSoap12Endpoint"));
        }
        return ports.iterator();
    }

    /**
    * Set the endpoint address for the specified port name.
    */
    public void setEndpointAddress(java.lang.String portName, java.lang.String address) throws javax.xml.rpc.ServiceException {
        
if ("ODICalculationHttpSoap11Endpoint".equals(portName)) {
            setODICalculationHttpSoap11EndpointEndpointAddress(address);
        }
        else 
if ("ODICalculationHttpSoap12Endpoint".equals(portName)) {
            setODICalculationHttpSoap12EndpointEndpointAddress(address);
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
