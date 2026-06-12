/**
 * CCSCallListLocator.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package workbench.apps.css.functions.ccs.client;

public class CCSCallListLocator extends org.apache.axis.client.Service implements CCSCallList {

    public CCSCallListLocator() {
    }


    public CCSCallListLocator(org.apache.axis.EngineConfiguration config) {
        super(config);
    }

    public CCSCallListLocator(java.lang.String wsdlLoc, javax.xml.namespace.QName sName) throws javax.xml.rpc.ServiceException {
        super(wsdlLoc, sName);
    }

    // Use to get a proxy class for CCSCallListHttpSoap11Endpoint
    private java.lang.String CCSCallListHttpSoap11Endpoint_address = "http://192.168.100.16:9080/services/CCSCallList.CCSCallListHttpSoap11Endpoint/";

    public java.lang.String getCCSCallListHttpSoap11EndpointAddress() {
        return CCSCallListHttpSoap11Endpoint_address;
    }

    // The WSDD service name defaults to the port name.
    private java.lang.String CCSCallListHttpSoap11EndpointWSDDServiceName = "CCSCallListHttpSoap11Endpoint";

    public java.lang.String getCCSCallListHttpSoap11EndpointWSDDServiceName() {
        return CCSCallListHttpSoap11EndpointWSDDServiceName;
    }

    public void setCCSCallListHttpSoap11EndpointWSDDServiceName(java.lang.String name) {
        CCSCallListHttpSoap11EndpointWSDDServiceName = name;
    }

    public CCSCallListPortType getCCSCallListHttpSoap11Endpoint() throws javax.xml.rpc.ServiceException {
       java.net.URL endpoint;
        try {
            endpoint = new java.net.URL(CCSCallListHttpSoap11Endpoint_address);
        }
        catch (java.net.MalformedURLException e) {
            throw new javax.xml.rpc.ServiceException(e);
        }
        return getCCSCallListHttpSoap11Endpoint(endpoint);
    }

    public CCSCallListPortType getCCSCallListHttpSoap11Endpoint(java.net.URL portAddress) throws javax.xml.rpc.ServiceException {
        try {
            CCSCallListSoap11BindingStub _stub = new CCSCallListSoap11BindingStub(portAddress, this);
            _stub.setPortName(getCCSCallListHttpSoap11EndpointWSDDServiceName());
            return _stub;
        }
        catch (org.apache.axis.AxisFault e) {
            return null;
        }
    }

    public void setCCSCallListHttpSoap11EndpointEndpointAddress(java.lang.String address) {
        CCSCallListHttpSoap11Endpoint_address = address;
    }


    // Use to get a proxy class for CCSCallListHttpSoap12Endpoint
    private java.lang.String CCSCallListHttpSoap12Endpoint_address = "http://192.168.100.16:9080/services/CCSCallList.CCSCallListHttpSoap12Endpoint/";

    public java.lang.String getCCSCallListHttpSoap12EndpointAddress() {
        return CCSCallListHttpSoap12Endpoint_address;
    }

    // The WSDD service name defaults to the port name.
    private java.lang.String CCSCallListHttpSoap12EndpointWSDDServiceName = "CCSCallListHttpSoap12Endpoint";

    public java.lang.String getCCSCallListHttpSoap12EndpointWSDDServiceName() {
        return CCSCallListHttpSoap12EndpointWSDDServiceName;
    }

    public void setCCSCallListHttpSoap12EndpointWSDDServiceName(java.lang.String name) {
        CCSCallListHttpSoap12EndpointWSDDServiceName = name;
    }

    public CCSCallListPortType getCCSCallListHttpSoap12Endpoint() throws javax.xml.rpc.ServiceException {
       java.net.URL endpoint;
        try {
            endpoint = new java.net.URL(CCSCallListHttpSoap12Endpoint_address);
        }
        catch (java.net.MalformedURLException e) {
            throw new javax.xml.rpc.ServiceException(e);
        }
        return getCCSCallListHttpSoap12Endpoint(endpoint);
    }

    public CCSCallListPortType getCCSCallListHttpSoap12Endpoint(java.net.URL portAddress) throws javax.xml.rpc.ServiceException {
        try {
            CCSCallListSoap12BindingStub _stub = new CCSCallListSoap12BindingStub(portAddress, this);
            _stub.setPortName(getCCSCallListHttpSoap12EndpointWSDDServiceName());
            return _stub;
        }
        catch (org.apache.axis.AxisFault e) {
            return null;
        }
    }

    public void setCCSCallListHttpSoap12EndpointEndpointAddress(java.lang.String address) {
        CCSCallListHttpSoap12Endpoint_address = address;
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
            if (CCSCallListPortType.class.isAssignableFrom(serviceEndpointInterface)) {
                CCSCallListSoap11BindingStub _stub = new CCSCallListSoap11BindingStub(new java.net.URL(CCSCallListHttpSoap11Endpoint_address), this);
                _stub.setPortName(getCCSCallListHttpSoap11EndpointWSDDServiceName());
                return _stub;
            }
            if (CCSCallListPortType.class.isAssignableFrom(serviceEndpointInterface)) {
                CCSCallListSoap12BindingStub _stub = new CCSCallListSoap12BindingStub(new java.net.URL(CCSCallListHttpSoap12Endpoint_address), this);
                _stub.setPortName(getCCSCallListHttpSoap12EndpointWSDDServiceName());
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
        if ("CCSCallListHttpSoap11Endpoint".equals(inputPortName)) {
            return getCCSCallListHttpSoap11Endpoint();
        }
        else if ("CCSCallListHttpSoap12Endpoint".equals(inputPortName)) {
            return getCCSCallListHttpSoap12Endpoint();
        }
        else  {
            java.rmi.Remote _stub = getPort(serviceEndpointInterface);
            ((org.apache.axis.client.Stub) _stub).setPortName(portName);
            return _stub;
        }
    }

    public javax.xml.namespace.QName getServiceName() {
        return new javax.xml.namespace.QName("http://server.soap.ccs.unisys.com", "CCSCallList");
    }

    private java.util.HashSet ports = null;

    public java.util.Iterator getPorts() {
        if (ports == null) {
            ports = new java.util.HashSet();
            ports.add(new javax.xml.namespace.QName("http://server.soap.ccs.unisys.com", "CCSCallListHttpSoap11Endpoint"));
            ports.add(new javax.xml.namespace.QName("http://server.soap.ccs.unisys.com", "CCSCallListHttpSoap12Endpoint"));
        }
        return ports.iterator();
    }

    /**
    * Set the endpoint address for the specified port name.
    */
    public void setEndpointAddress(java.lang.String portName, java.lang.String address) throws javax.xml.rpc.ServiceException {
        
if ("CCSCallListHttpSoap11Endpoint".equals(portName)) {
            setCCSCallListHttpSoap11EndpointEndpointAddress(address);
        }
        else 
if ("CCSCallListHttpSoap12Endpoint".equals(portName)) {
            setCCSCallListHttpSoap12EndpointEndpointAddress(address);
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
