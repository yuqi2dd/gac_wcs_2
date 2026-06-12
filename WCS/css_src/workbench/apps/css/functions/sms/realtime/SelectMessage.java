/**
 * SelectMessage.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package workbench.apps.css.functions.sms.realtime;

public class SelectMessage  extends AbstractMessage  implements java.io.Serializable {
    private java.lang.Object[] listSmsIds;

    private java.lang.String taskValue;

    public SelectMessage() {
    }

    public SelectMessage(
           int packetLength,
           java.lang.Object[] listSmsIds,
           java.lang.String taskValue) {
        super(
            packetLength);
        this.listSmsIds = listSmsIds;
        this.taskValue = taskValue;
    }


    /**
     * Gets the listSmsIds value for this SelectMessage.
     * 
     * @return listSmsIds
     */
    public java.lang.Object[] getListSmsIds() {
        return listSmsIds;
    }


    /**
     * Sets the listSmsIds value for this SelectMessage.
     * 
     * @param listSmsIds
     */
    public void setListSmsIds(java.lang.Object[] listSmsIds) {
        this.listSmsIds = listSmsIds;
    }


    /**
     * Gets the taskValue value for this SelectMessage.
     * 
     * @return taskValue
     */
    public java.lang.String getTaskValue() {
        return taskValue;
    }


    /**
     * Sets the taskValue value for this SelectMessage.
     * 
     * @param taskValue
     */
    public void setTaskValue(java.lang.String taskValue) {
        this.taskValue = taskValue;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof SelectMessage)) return false;
        SelectMessage other = (SelectMessage) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = super.equals(obj) && 
            ((this.listSmsIds==null && other.getListSmsIds()==null) || 
             (this.listSmsIds!=null &&
              java.util.Arrays.equals(this.listSmsIds, other.getListSmsIds()))) &&
            ((this.taskValue==null && other.getTaskValue()==null) || 
             (this.taskValue!=null &&
              this.taskValue.equals(other.getTaskValue())));
        __equalsCalc = null;
        return _equals;
    }

    private boolean __hashCodeCalc = false;
    public synchronized int hashCode() {
        if (__hashCodeCalc) {
            return 0;
        }
        __hashCodeCalc = true;
        int _hashCode = super.hashCode();
        if (getListSmsIds() != null) {
            for (int i=0;
                 i<java.lang.reflect.Array.getLength(getListSmsIds());
                 i++) {
                java.lang.Object obj = java.lang.reflect.Array.get(getListSmsIds(), i);
                if (obj != null &&
                    !obj.getClass().isArray()) {
                    _hashCode += obj.hashCode();
                }
            }
        }
        if (getTaskValue() != null) {
            _hashCode += getTaskValue().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(SelectMessage.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://messages.net.sms.wisdom.com", "SelectMessage"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("listSmsIds");
        elemField.setXmlName(new javax.xml.namespace.QName("", "listSmsIds"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "anyType"));
        elemField.setNillable(true);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("taskValue");
        elemField.setXmlName(new javax.xml.namespace.QName("", "taskValue"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setNillable(true);
        typeDesc.addFieldDesc(elemField);
    }

    /**
     * Return type metadata object
     */
    public static org.apache.axis.description.TypeDesc getTypeDesc() {
        return typeDesc;
    }

    /**
     * Get Custom Serializer
     */
    public static org.apache.axis.encoding.Serializer getSerializer(
           java.lang.String mechType, 
           java.lang.Class _javaType,  
           javax.xml.namespace.QName _xmlType) {
        return 
          new  org.apache.axis.encoding.ser.BeanSerializer(
            _javaType, _xmlType, typeDesc);
    }

    /**
     * Get Custom Deserializer
     */
    public static org.apache.axis.encoding.Deserializer getDeserializer(
           java.lang.String mechType, 
           java.lang.Class _javaType,  
           javax.xml.namespace.QName _xmlType) {
        return 
          new  org.apache.axis.encoding.ser.BeanDeserializer(
            _javaType, _xmlType, typeDesc);
    }

}
