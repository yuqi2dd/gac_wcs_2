package net.atos.wcs.webservice.client;

import javax.xml.bind.JAXBElement;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElementRef;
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
 *         &lt;element name=&quot;CMS_ETQUOTATIONResult&quot; type=&quot;{http://www.w3.org/2001/XMLSchema}string&quot; minOccurs=&quot;0&quot;/&gt;
 *       &lt;/sequence&gt;
 *     &lt;/restriction&gt;
 *   &lt;/complexContent&gt;
 * &lt;/complexType&gt;
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = { "cmsetquotationResult" })
@XmlRootElement(name = "CMS_ETQUOTATIONResponse")
public class CMSETQUOTATIONResponse {

	@XmlElementRef(name = "CMS_ETQUOTATIONResult", namespace = "http://tempuri.org/", type = JAXBElement.class)
	protected JAXBElement<String> cmsetquotationResult;

	/**
	 * Gets the value of the cmsetquotationResult property.
	 * 
	 * @return possible object is {@link JAXBElement }{@code <}{@link String }{@code >}
	 * 
	 */
	public JAXBElement<String> getCMSETQUOTATIONResult() {
		return cmsetquotationResult;
	}

	/**
	 * Sets the value of the cmsetquotationResult property.
	 * 
	 * @param value
	 *            allowed object is {@link JAXBElement }{@code <}{@link String }{@code >}
	 * 
	 */
	public void setCMSETQUOTATIONResult(JAXBElement<String> value) {
		this.cmsetquotationResult = ((JAXBElement<String>) value);
	}

}
