/**
 * SmsService_PortType.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package workbench.apps.css.functions.sms.realtime;

public interface SmsService_PortType extends java.rmi.Remote {
    public SendResponse sendSMS(java.lang.String userName, java.lang.String password, SendMessage msg) throws java.rmi.RemoteException;
    public SelectResponse selectSMS(java.lang.String userName, java.lang.String password, SelectMessage msg) throws java.rmi.RemoteException;
}
