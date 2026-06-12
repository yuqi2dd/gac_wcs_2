/**
 * SendMessage.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package workbench.apps.css.functions.sms.realtime;

public class SendMessage  extends AbstractMessage  implements java.io.Serializable {
	//功能提供
    private java.lang.String contents;

    private java.lang.String endDate;

    private java.lang.String endTime;

    private java.lang.String extension;

    private java.lang.String extensionValue;

    private java.util.HashMap hashMap;

    private java.util.HashMap hashMapExten;

    private java.lang.String orgCode;
   //功能提供电话号码
    private java.lang.String receiver;

    private java.lang.String serviceType;

    private java.lang.String startDate;

    private java.lang.String startTime;

    private java.lang.String taskId;

    private java.lang.String taskValue;

    public SendMessage() {
    }

    public SendMessage(
           int packetLength,
           java.lang.String contents,
           java.lang.String endDate,
           java.lang.String endTime,
           java.lang.String extension,
           java.lang.String extensionValue,
           java.util.HashMap hashMap,
           java.util.HashMap hashMapExten,
           java.lang.String orgCode,
           java.lang.String receiver,
           java.lang.String serviceType,
           java.lang.String startDate,
           java.lang.String startTime,
           java.lang.String taskId,
           java.lang.String taskValue) {
        super(
            packetLength);
        this.contents = contents;
        this.endDate = endDate;
        this.endTime = endTime;
        this.extension = extension;
        this.extensionValue = extensionValue;
        this.hashMap = hashMap;
        this.hashMapExten = hashMapExten;
        this.orgCode = orgCode;
        this.receiver = receiver;
        this.serviceType = serviceType;
        this.startDate = startDate;
        this.startTime = startTime;
        this.taskId = taskId;
        this.taskValue = taskValue;
    }


    /**
     * Gets the contents value for this SendMessage.
     * 
     * @return contents
     */
    public java.lang.String getContents() {
        return contents;
    }


    /**
     * Sets the contents value for this SendMessage.
     * 
     * @param contents
     */
    public void setContents(java.lang.String contents) {
        this.contents = contents;
    }


    /**
     * Gets the endDate value for this SendMessage.
     * 
     * @return endDate
     */
    public java.lang.String getEndDate() {
        return endDate;
    }


    /**
     * Sets the endDate value for this SendMessage.
     * 
     * @param endDate
     */
    public void setEndDate(java.lang.String endDate) {
        this.endDate = endDate;
    }


    /**
     * Gets the endTime value for this SendMessage.
     * 
     * @return endTime
     */
    public java.lang.String getEndTime() {
        return endTime;
    }


    /**
     * Sets the endTime value for this SendMessage.
     * 
     * @param endTime
     */
    public void setEndTime(java.lang.String endTime) {
        this.endTime = endTime;
    }


    /**
     * Gets the extension value for this SendMessage.
     * 
     * @return extension
     */
    public java.lang.String getExtension() {
        return extension;
    }


    /**
     * Sets the extension value for this SendMessage.
     * 
     * @param extension
     */
    public void setExtension(java.lang.String extension) {
        this.extension = extension;
    }


    /**
     * Gets the extensionValue value for this SendMessage.
     * 
     * @return extensionValue
     */
    public java.lang.String getExtensionValue() {
        return extensionValue;
    }


    /**
     * Sets the extensionValue value for this SendMessage.
     * 
     * @param extensionValue
     */
    public void setExtensionValue(java.lang.String extensionValue) {
        this.extensionValue = extensionValue;
    }


    /**
     * Gets the hashMap value for this SendMessage.
     * 
     * @return hashMap
     */
    public java.util.HashMap getHashMap() {
        return hashMap;
    }


    /**
     * Sets the hashMap value for this SendMessage.
     * 
     * @param hashMap
     */
    public void setHashMap(java.util.HashMap hashMap) {
        this.hashMap = hashMap;
    }


    /**
     * Gets the hashMapExten value for this SendMessage.
     * 
     * @return hashMapExten
     */
    public java.util.HashMap getHashMapExten() {
        return hashMapExten;
    }


    /**
     * Sets the hashMapExten value for this SendMessage.
     * 
     * @param hashMapExten
     */
    public void setHashMapExten(java.util.HashMap hashMapExten) {
        this.hashMapExten = hashMapExten;
    }


    /**
     * Gets the orgCode value for this SendMessage.
     * 
     * @return orgCode
     */
    public java.lang.String getOrgCode() {
        return orgCode;
    }


    /**
     * Sets the orgCode value for this SendMessage.
     * 
     * @param orgCode
     */
    public void setOrgCode(java.lang.String orgCode) {
        this.orgCode = orgCode;
    }


    /**
     * Gets the receiver value for this SendMessage.
     * 
     * @return receiver
     */
    public java.lang.String getReceiver() {
        return receiver;
    }


    /**
     * Sets the receiver value for this SendMessage.
     * 
     * @param receiver
     */
    public void setReceiver(java.lang.String receiver) {
        this.receiver = receiver;
    }


    /**
     * Gets the serviceType value for this SendMessage.
     * 
     * @return serviceType
     */
    public java.lang.String getServiceType() {
        return serviceType;
    }


    /**
     * Sets the serviceType value for this SendMessage.
     * 
     * @param serviceType
     */
    public void setServiceType(java.lang.String serviceType) {
        this.serviceType = serviceType;
    }


    /**
     * Gets the startDate value for this SendMessage.
     * 
     * @return startDate
     */
    public java.lang.String getStartDate() {
        return startDate;
    }


    /**
     * Sets the startDate value for this SendMessage.
     * 
     * @param startDate
     */
    public void setStartDate(java.lang.String startDate) {
        this.startDate = startDate;
    }


    /**
     * Gets the startTime value for this SendMessage.
     * 
     * @return startTime
     */
    public java.lang.String getStartTime() {
        return startTime;
    }


    /**
     * Sets the startTime value for this SendMessage.
     * 
     * @param startTime
     */
    public void setStartTime(java.lang.String startTime) {
        this.startTime = startTime;
    }


    /**
     * Gets the taskId value for this SendMessage.
     * 
     * @return taskId
     */
    public java.lang.String getTaskId() {
        return taskId;
    }


    /**
     * Sets the taskId value for this SendMessage.
     * 
     * @param taskId
     */
    public void setTaskId(java.lang.String taskId) {
        this.taskId = taskId;
    }


    /**
     * Gets the taskValue value for this SendMessage.
     * 
     * @return taskValue
     */
    public java.lang.String getTaskValue() {
        return taskValue;
    }


    /**
     * Sets the taskValue value for this SendMessage.
     * 
     * @param taskValue
     */
    public void setTaskValue(java.lang.String taskValue) {
        this.taskValue = taskValue;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof SendMessage)) return false;
        SendMessage other = (SendMessage) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = super.equals(obj) && 
            ((this.contents==null && other.getContents()==null) || 
             (this.contents!=null &&
              this.contents.equals(other.getContents()))) &&
            ((this.endDate==null && other.getEndDate()==null) || 
             (this.endDate!=null &&
              this.endDate.equals(other.getEndDate()))) &&
            ((this.endTime==null && other.getEndTime()==null) || 
             (this.endTime!=null &&
              this.endTime.equals(other.getEndTime()))) &&
            ((this.extension==null && other.getExtension()==null) || 
             (this.extension!=null &&
              this.extension.equals(other.getExtension()))) &&
            ((this.extensionValue==null && other.getExtensionValue()==null) || 
             (this.extensionValue!=null &&
              this.extensionValue.equals(other.getExtensionValue()))) &&
            ((this.hashMap==null && other.getHashMap()==null) || 
             (this.hashMap!=null &&
              this.hashMap.equals(other.getHashMap()))) &&
            ((this.hashMapExten==null && other.getHashMapExten()==null) || 
             (this.hashMapExten!=null &&
              this.hashMapExten.equals(other.getHashMapExten()))) &&
            ((this.orgCode==null && other.getOrgCode()==null) || 
             (this.orgCode!=null &&
              this.orgCode.equals(other.getOrgCode()))) &&
            ((this.receiver==null && other.getReceiver()==null) || 
             (this.receiver!=null &&
              this.receiver.equals(other.getReceiver()))) &&
            ((this.serviceType==null && other.getServiceType()==null) || 
             (this.serviceType!=null &&
              this.serviceType.equals(other.getServiceType()))) &&
            ((this.startDate==null && other.getStartDate()==null) || 
             (this.startDate!=null &&
              this.startDate.equals(other.getStartDate()))) &&
            ((this.startTime==null && other.getStartTime()==null) || 
             (this.startTime!=null &&
              this.startTime.equals(other.getStartTime()))) &&
            ((this.taskId==null && other.getTaskId()==null) || 
             (this.taskId!=null &&
              this.taskId.equals(other.getTaskId()))) &&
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
        if (getContents() != null) {
            _hashCode += getContents().hashCode();
        }
        if (getEndDate() != null) {
            _hashCode += getEndDate().hashCode();
        }
        if (getEndTime() != null) {
            _hashCode += getEndTime().hashCode();
        }
        if (getExtension() != null) {
            _hashCode += getExtension().hashCode();
        }
        if (getExtensionValue() != null) {
            _hashCode += getExtensionValue().hashCode();
        }
        if (getHashMap() != null) {
            _hashCode += getHashMap().hashCode();
        }
        if (getHashMapExten() != null) {
            _hashCode += getHashMapExten().hashCode();
        }
        if (getOrgCode() != null) {
            _hashCode += getOrgCode().hashCode();
        }
        if (getReceiver() != null) {
            _hashCode += getReceiver().hashCode();
        }
        if (getServiceType() != null) {
            _hashCode += getServiceType().hashCode();
        }
        if (getStartDate() != null) {
            _hashCode += getStartDate().hashCode();
        }
        if (getStartTime() != null) {
            _hashCode += getStartTime().hashCode();
        }
        if (getTaskId() != null) {
            _hashCode += getTaskId().hashCode();
        }
        if (getTaskValue() != null) {
            _hashCode += getTaskValue().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(SendMessage.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://messages.net.sms.wisdom.com", "SendMessage"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("contents");
        elemField.setXmlName(new javax.xml.namespace.QName("", "contents"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setNillable(true);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("endDate");
        elemField.setXmlName(new javax.xml.namespace.QName("", "endDate"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setNillable(true);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("endTime");
        elemField.setXmlName(new javax.xml.namespace.QName("", "endTime"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setNillable(true);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("extension");
        elemField.setXmlName(new javax.xml.namespace.QName("", "extension"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setNillable(true);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("extensionValue");
        elemField.setXmlName(new javax.xml.namespace.QName("", "extensionValue"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setNillable(true);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("hashMap");
        elemField.setXmlName(new javax.xml.namespace.QName("", "hashMap"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://xml.apache.org/xml-soap", "Map"));
        elemField.setNillable(true);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("hashMapExten");
        elemField.setXmlName(new javax.xml.namespace.QName("", "hashMapExten"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://xml.apache.org/xml-soap", "Map"));
        elemField.setNillable(true);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("orgCode");
        elemField.setXmlName(new javax.xml.namespace.QName("", "orgCode"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setNillable(true);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("receiver");
        elemField.setXmlName(new javax.xml.namespace.QName("", "receiver"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setNillable(true);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("serviceType");
        elemField.setXmlName(new javax.xml.namespace.QName("", "serviceType"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setNillable(true);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("startDate");
        elemField.setXmlName(new javax.xml.namespace.QName("", "startDate"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setNillable(true);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("startTime");
        elemField.setXmlName(new javax.xml.namespace.QName("", "startTime"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setNillable(true);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("taskId");
        elemField.setXmlName(new javax.xml.namespace.QName("", "taskId"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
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
