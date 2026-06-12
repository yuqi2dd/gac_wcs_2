/**
 * CLMServiceForCssServiceLocator.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package workbench.apps.css.functions.eapp;

public class CLMServiceForCssServiceLocator extends org.apache.axis.client.Service implements CLMServiceForCssService {

    public CLMServiceForCssServiceLocator() {
    }


    public CLMServiceForCssServiceLocator(org.apache.axis.EngineConfiguration config) {
        super(config);
    }

    public CLMServiceForCssServiceLocator(java.lang.String wsdlLoc, javax.xml.namespace.QName sName) throws javax.xml.rpc.ServiceException {
        super(wsdlLoc, sName);
    }

    // Use to get a proxy class for ServiceEAPPPLAT
    private java.lang.String ServiceEAPPPLAT_address = "http://localhost:10000/eappplat/services/ServiceEAPPPLAT";

    public java.lang.String getServiceEAPPPLATAddress() {
        return ServiceEAPPPLAT_address;
    }

    // The WSDD service name defaults to the port name.
    private java.lang.String ServiceEAPPPLATWSDDServiceName = "ServiceEAPPPLAT";

    public java.lang.String getServiceEAPPPLATWSDDServiceName() {
        return ServiceEAPPPLATWSDDServiceName;
    }

    public void setServiceEAPPPLATWSDDServiceName(java.lang.String name) {
        ServiceEAPPPLATWSDDServiceName = name;
    }

    public CLMServiceForCss getServiceEAPPPLAT() throws javax.xml.rpc.ServiceException {
       java.net.URL endpoint;
        try {
            endpoint = new java.net.URL(ServiceEAPPPLAT_address);
        }
        catch (java.net.MalformedURLException e) {
            throw new javax.xml.rpc.ServiceException(e);
        }
        return getServiceEAPPPLAT(endpoint);
    }

    public CLMServiceForCss getServiceEAPPPLAT(java.net.URL portAddress) throws javax.xml.rpc.ServiceException {
        try {
            ServiceEAPPPLATSoapBindingStub _stub = new ServiceEAPPPLATSoapBindingStub(portAddress, this);
            _stub.setPortName(getServiceEAPPPLATWSDDServiceName());
            return _stub;
        }
        catch (org.apache.axis.AxisFault e) {
            return null;
        }
    }

    public void setServiceEAPPPLATEndpointAddress(java.lang.String address) {
        ServiceEAPPPLAT_address = address;
    }

    /**
     * For the given interface, get the stub implementation.
     * If this service has no port for the given interface,
     * then ServiceException is thrown.
     */
    public java.rmi.Remote getPort(Class serviceEndpointInterface) throws javax.xml.rpc.ServiceException {
        try {
            if (CLMServiceForCss.class.isAssignableFrom(serviceEndpointInterface)) {
                ServiceEAPPPLATSoapBindingStub _stub = new ServiceEAPPPLATSoapBindingStub(new java.net.URL(ServiceEAPPPLAT_address), this);
                _stub.setPortName(getServiceEAPPPLATWSDDServiceName());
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
        if ("ServiceEAPPPLAT".equals(inputPortName)) {
            return getServiceEAPPPLAT();
        }
        else  {
            java.rmi.Remote _stub = getPort(serviceEndpointInterface);
            ((org.apache.axis.client.Stub) _stub).setPortName(portName);
            return _stub;
        }
    }

    public javax.xml.namespace.QName getServiceName() {
        return new javax.xml.namespace.QName("http://localhost:10000/eappplat/services/ServiceEAPPPLAT", "CLMServiceForCssService");
    }

    private java.util.HashSet ports = null;

    public java.util.Iterator getPorts() {
        if (ports == null) {
            ports = new java.util.HashSet();
            ports.add(new javax.xml.namespace.QName("http://localhost:10000/eappplat/services/ServiceEAPPPLAT", "ServiceEAPPPLAT"));
        }
        return ports.iterator();
    }

    /**
    * Set the endpoint address for the specified port name.
    */
    public void setEndpointAddress(java.lang.String portName, java.lang.String address) throws javax.xml.rpc.ServiceException {
        
if ("ServiceEAPPPLAT".equals(portName)) {
            setServiceEAPPPLATEndpointAddress(address);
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
