package net.atos.wcs.pbocwebservice;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;

/**
 * <p>
 * Java class for anonymous complex type.
 * 
 * <p>
 * The following schema fragment specifies the expected content contained within
 * this class.
 * 
 * <pre>
 * &lt;complexType&gt;
 *   &lt;complexContent&gt;
 *     &lt;restriction base=&quot;{http://www.w3.org/2001/XMLSchema}anyType&quot;&gt;
 *       &lt;sequence&gt;
 *         &lt;element name=&quot;PBOCAutoInquireResult&quot; type=&quot;{http://www.w3.org/2001/XMLSchema}string&quot; minOccurs=&quot;0&quot;/&gt;
 *       &lt;/sequence&gt;
 *     &lt;/restriction&gt;
 *   &lt;/complexContent&gt;
 * &lt;/complexType&gt;
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = { "pbocAutoInquireResult" })
@XmlRootElement(name = "PBOCAutoInquireResponse")
public class PBOCAutoInquireResponse {

	@XmlElement(name = "PBOCAutoInquireResult")
	protected String pbocAutoInquireResult;

	/**
	 * Gets the value of the pbocAutoInquireResult property.
	 * 
	 * @return possible object is {@link String }
	 * 
	 */
	public String getPBOCAutoInquireResult() {
		return pbocAutoInquireResult;
	}

	/**
	 * Sets the value of the pbocAutoInquireResult property.
	 * 
	 * @param value
	 *            allowed object is {@link String }
	 * 
	 */
	public void setPBOCAutoInquireResult(String value) {
		this.pbocAutoInquireResult = value;
	}

}
