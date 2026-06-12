/**
 * SelectResponse.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package workbench.apps.css.functions.sms.realtime;

public class SelectResponse  implements java.io.Serializable {
    private SMStatus[] SMStatusList;

    private int responseCode;

    private java.lang.String responseMessage;

    private int resultCount;

    public SelectResponse() {
    }

    public SelectResponse(
           SMStatus[] SMStatusList,
           int responseCode,
           java.lang.String responseMessage,
           int resultCount) {
           this.SMStatusList = SMStatusList;
           this.responseCode = responseCode;
           this.responseMessage = responseMessage;
           this.resultCount = resultCount;
    }


    /**
     * Gets the SMStatusList value for this SelectResponse.
     * 
     * @return SMStatusList
     */
    public SMStatus[] getSMStatusList() {
        return SMStatusList;
    }


    /**
     * Sets the SMStatusList value for this SelectResponse.
     * 
     * @param SMStatusList
     */
    public void setSMStatusList(SMStatus[] SMStatusList) {
        this.SMStatusList = SMStatusList;
    }


    /**
     * Gets the responseCode value for this SelectResponse.
     * 
     * @return responseCode
     */
    public int getResponseCode() {
        return responseCode;
    }


    /**
     * Sets the responseCode value for this SelectResponse.
     * 
     * @param responseCode
     */
    public void setResponseCode(int responseCode) {
        this.responseCode = responseCode;
    }


    /**
     * Gets the responseMessage value for this SelectResponse.
     * 
     * @return responseMessage
     */
    public java.lang.String getResponseMessage() {
        return responseMessage;
    }


    /**
     * Sets the responseMessage value for this SelectResponse.
     * 
     * @param responseMessage
     */
    public void setResponseMessage(java.lang.String responseMessage) {
        this.responseMessage = responseMessage;
    }


    /**
     * Gets the resultCount value for this SelectResponse.
     * 
     * @return resultCount
     */
    public int getResultCount() {
        return resultCount;
    }


    /**
     * Sets the resultCount value for this SelectResponse.
     * 
     * @param resultCount
     */
    public void setResultCount(int resultCount) {
        this.resultCount = resultCount;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof SelectResponse)) return false;
        SelectResponse other = (SelectResponse) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.SMStatusList==null && other.getSMStatusList()==null) || 
             (this.SMStatusList!=null &&
              java.util.Arrays.equals(this.SMStatusList, other.getSMStatusList()))) &&
            this.responseCode == other.getResponseCode() &&
            ((this.responseMessage==null && other.getResponseMessage()==null) || 
             (this.responseMessage!=null &&
              this.responseMessage.equals(other.getResponseMessage()))) &&
            this.resultCount == other.getResultCount();
        __equalsCalc = null;
        return _equals;
    }

    private boolean __hashCodeCalc = false;
    public synchronized int hashCode() {
        if (__hashCodeCalc) {
            return 0;
        }
        __hashCodeCalc = true;
        int _hashCode = 1;
        if (getSMStatusList() != null) {
            for (int i=0;
                 i<java.lang.reflect.Array.getLength(getSMStatusList());
                 i++) {
                java.lang.Object obj = java.lang.reflect.Array.get(getSMStatusList(), i);
                if (obj != null &&
                    !obj.getClass().isArray()) {
                    _hashCode += obj.hashCode();
                }
            }
        }
        _hashCode += getResponseCode();
        if (getResponseMessage() != null) {
            _hashCode += getResponseMessage().hashCode();
        }
        _hashCode += getResultCount();
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(SelectResponse.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://http.net.sms.wisdom.com", "SelectResponse"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("SMStatusList");
        elemField.setXmlName(new javax.xml.namespace.QName("", "SMStatusList"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://messages.net.sms.wisdom.com", "SMStatus"));
        elemField.setNillable(true);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("responseCode");
        elemField.setXmlName(new javax.xml.namespace.QName("", "responseCode"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "int"));
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("responseMessage");
        elemField.setXmlName(new javax.xml.namespace.QName("", "responseMessage"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setNillable(true);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("resultCount");
        elemField.setXmlName(new javax.xml.namespace.QName("", "resultCount"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "int"));
        elemField.setNillable(false);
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
