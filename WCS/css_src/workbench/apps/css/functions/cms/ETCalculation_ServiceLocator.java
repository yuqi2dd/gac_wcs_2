/**
 * ETCalculation_ServiceLocator.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package workbench.apps.css.functions.cms;

public class ETCalculation_ServiceLocator extends org.apache.axis.client.Service implements ETCalculation_Service {

    public ETCalculation_ServiceLocator() {
    }


    public ETCalculation_ServiceLocator(org.apache.axis.EngineConfiguration config) {
        super(config);
    }

    public ETCalculation_ServiceLocator(java.lang.String wsdlLoc, javax.xml.namespace.QName sName) throws javax.xml.rpc.ServiceException {
        super(wsdlLoc, sName);
    }

    // Use to get a proxy class for ETCalculationHttpSoap11Endpoint
    private java.lang.String ETCalculationHttpSoap11Endpoint_address = "http://192.168.101.14:9080/CMSWS/services/ETCalculation.ETCalculationHttpSoap11Endpoint/";

    public java.lang.String getETCalculationHttpSoap11EndpointAddress() {
        return ETCalculationHttpSoap11Endpoint_address;
    }

    // The WSDD service name defaults to the port name.
    private java.lang.String ETCalculationHttpSoap11EndpointWSDDServiceName = "ETCalculationHttpSoap11Endpoint";

    public java.lang.String getETCalculationHttpSoap11EndpointWSDDServiceName() {
        return ETCalculationHttpSoap11EndpointWSDDServiceName;
    }

    public void setETCalculationHttpSoap11EndpointWSDDServiceName(java.lang.String name) {
        ETCalculationHttpSoap11EndpointWSDDServiceName = name;
    }

    public ETCalculationPortType getETCalculationHttpSoap11Endpoint() throws javax.xml.rpc.ServiceException {
       java.net.URL endpoint;
        try {
            endpoint = new java.net.URL(ETCalculationHttpSoap11Endpoint_address);
        }
        catch (java.net.MalformedURLException e) {
            throw new javax.xml.rpc.ServiceException(e);
        }
        return getETCalculationHttpSoap11Endpoint(endpoint);
    }

    public ETCalculationPortType getETCalculationHttpSoap11Endpoint(java.net.URL portAddress) throws javax.xml.rpc.ServiceException {
        try {
            ETCalculationSoap11BindingStub _stub = new ETCalculationSoap11BindingStub(portAddress, this);
            _stub.setPortName(getETCalculationHttpSoap11EndpointWSDDServiceName());
            return _stub;
        }
        catch (org.apache.axis.AxisFault e) {
            return null;
        }
    }

    public void setETCalculationHttpSoap11EndpointEndpointAddress(java.lang.String address) {
        ETCalculationHttpSoap11Endpoint_address = address;
    }


    // Use to get a proxy class for ETCalculationHttpSoap12Endpoint
    private java.lang.String ETCalculationHttpSoap12Endpoint_address = "http://192.168.101.14:9080/CMSWS/services/ETCalculation.ETCalculationHttpSoap12Endpoint/";

    public java.lang.String getETCalculationHttpSoap12EndpointAddress() {
        return ETCalculationHttpSoap12Endpoint_address;
    }

    // The WSDD service name defaults to the port name.
    private java.lang.String ETCalculationHttpSoap12EndpointWSDDServiceName = "ETCalculationHttpSoap12Endpoint";

    public java.lang.String getETCalculationHttpSoap12EndpointWSDDServiceName() {
        return ETCalculationHttpSoap12EndpointWSDDServiceName;
    }

    public void setETCalculationHttpSoap12EndpointWSDDServiceName(java.lang.String name) {
        ETCalculationHttpSoap12EndpointWSDDServiceName = name;
    }

    public ETCalculationPortType getETCalculationHttpSoap12Endpoint() throws javax.xml.rpc.ServiceException {
       java.net.URL endpoint;
        try {
            endpoint = new java.net.URL(ETCalculationHttpSoap12Endpoint_address);
        }
        catch (java.net.MalformedURLException e) {
            throw new javax.xml.rpc.ServiceException(e);
        }
        return getETCalculationHttpSoap12Endpoint(endpoint);
    }

    public ETCalculationPortType getETCalculationHttpSoap12Endpoint(java.net.URL portAddress) throws javax.xml.rpc.ServiceException {
        try {
            ETCalculationSoap12BindingStub _stub = new ETCalculationSoap12BindingStub(portAddress, this);
            _stub.setPortName(getETCalculationHttpSoap12EndpointWSDDServiceName());
            return _stub;
        }
        catch (org.apache.axis.AxisFault e) {
            return null;
        }
    }

    public void setETCalculationHttpSoap12EndpointEndpointAddress(java.lang.String address) {
        ETCalculationHttpSoap12Endpoint_address = address;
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
            if (ETCalculationPortType.class.isAssignableFrom(serviceEndpointInterface)) {
                ETCalculationSoap11BindingStub _stub = new ETCalculationSoap11BindingStub(new java.net.URL(ETCalculationHttpSoap11Endpoint_address), this);
                _stub.setPortName(getETCalculationHttpSoap11EndpointWSDDServiceName());
                return _stub;
            }
            if (ETCalculationPortType.class.isAssignableFrom(serviceEndpointInterface)) {
                ETCalculationSoap12BindingStub _stub = new ETCalculationSoap12BindingStub(new java.net.URL(ETCalculationHttpSoap12Endpoint_address), this);
                _stub.setPortName(getETCalculationHttpSoap12EndpointWSDDServiceName());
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
        if ("ETCalculationHttpSoap11Endpoint".equals(inputPortName)) {
            return getETCalculationHttpSoap11Endpoint();
        }
        else if ("ETCalculationHttpSoap12Endpoint".equals(inputPortName)) {
            return getETCalculationHttpSoap12Endpoint();
        }
        else  {
            java.rmi.Remote _stub = getPort(serviceEndpointInterface);
            ((org.apache.axis.client.Stub) _stub).setPortName(portName);
            return _stub;
        }
    }

    public javax.xml.namespace.QName getServiceName() {
        return new javax.xml.namespace.QName("http://inter.webservice.toyota.unisys.com", "ETCalculation");
    }

    private java.util.HashSet ports = null;

    public java.util.Iterator getPorts() {
        if (ports == null) {
            ports = new java.util.HashSet();
            ports.add(new javax.xml.namespace.QName("http://inter.webservice.toyota.unisys.com", "ETCalculationHttpSoap11Endpoint"));
            ports.add(new javax.xml.namespace.QName("http://inter.webservice.toyota.unisys.com", "ETCalculationHttpSoap12Endpoint"));
        }
        return ports.iterator();
    }

    /**
    * Set the endpoint address for the specified port name.
    */
    public void setEndpointAddress(java.lang.String portName, java.lang.String address) throws javax.xml.rpc.ServiceException {
        
if ("ETCalculationHttpSoap11Endpoint".equals(portName)) {
            setETCalculationHttpSoap11EndpointEndpointAddress(address);
        }
        else 
if ("ETCalculationHttpSoap12Endpoint".equals(portName)) {
            setETCalculationHttpSoap12EndpointEndpointAddress(address);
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
