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
 *         &lt;element name=&quot;InLicense&quot; type=&quot;{http://www.w3.org/2001/XMLSchema}string&quot; minOccurs=&quot;0&quot;/&gt;
 *         &lt;element name=&quot;InSearchCondition&quot; type=&quot;{http://www.w3.org/2001/XMLSchema}string&quot; minOccurs=&quot;0&quot;/&gt;
 *       &lt;/sequence&gt;
 *     &lt;/restriction&gt;
 *   &lt;/complexContent&gt;
 * &lt;/complexType&gt;
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = { "inLicense", "inSearchCondition" })
@XmlRootElement(name = "PBOCAutoInquire")
public class PBOCAutoInquire {

	@XmlElement(name = "InLicense")
	protected String inLicense;
	@XmlElement(name = "InSearchCondition")
	protected String inSearchCondition;

	/**
	 * Gets the value of the inLicense property.
	 * 
	 * @return possible object is {@link String }
	 * 
	 */
	public String getInLicense() {
		return inLicense;
	}

	/**
	 * Sets the value of the inLicense property.
	 * 
	 * @param value
	 *            allowed object is {@link String }
	 * 
	 */
	public void setInLicense(String value) {
		this.inLicense = value;
	}

	/**
	 * Gets the value of the inSearchCondition property.
	 * 
	 * @return possible object is {@link String }
	 * 
	 */
	public String getInSearchCondition() {
		return inSearchCondition;
	}

	/**
	 * Sets the value of the inSearchCondition property.
	 * 
	 * @param value
	 *            allowed object is {@link String }
	 * 
	 */
	public void setInSearchCondition(String value) {
		this.inSearchCondition = value;
	}

}
