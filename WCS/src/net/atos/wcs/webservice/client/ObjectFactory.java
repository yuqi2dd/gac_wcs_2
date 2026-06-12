package net.atos.wcs.webservice.client;

import java.math.BigDecimal;
import java.math.BigInteger;
import javax.xml.bind.JAXBElement;
import javax.xml.bind.annotation.XmlElementDecl;
import javax.xml.bind.annotation.XmlRegistry;
import javax.xml.datatype.Duration;
import javax.xml.datatype.XMLGregorianCalendar;
import javax.xml.namespace.QName;

/**
 * This object contains factory methods for each Java content interface and Java
 * element interface generated in the net.atos.wcs.webservice.client package.
 * <p>
 * An ObjectFactory allows you to programatically construct new instances of the
 * Java representation for XML content. The Java representation of XML content
 * can consist of schema derived interfaces and classes representing the binding
 * of schema type definitions, element declarations and model groups. Factory
 * methods for each of these are provided in this class.
 * 
 */
@XmlRegistry
public class ObjectFactory {

	private final static QName _CMSBPCONTACTALTERResponseCMSBPCONTACTALTERResult_QNAME = new QName(
			"http://tempuri.org/", "CMS_BP_CONTACT_ALTERResult");
	private final static QName _CMSBPCONTACTALTERXmlString_QNAME = new QName(
			"http://tempuri.org/", "xmlString");
	private final static QName _CMSCURRENTDDACCOUNTResponseCMSCURRENTDDACCOUNTResult_QNAME = new QName(
			"http://tempuri.org/", "CMS_CURRENT_DDACCOUNTResult");
	private final static QName _CMSINTERESTCHARGEWAIVEResponseCMSINTERESTCHARGEWAIVEResult_QNAME = new QName(
			"http://tempuri.org/", "CMS_INTEREST_CHARGE_WAIVEResult");
	private final static QName _UnsignedInt_QNAME = new QName(
			"http://schemas.microsoft.com/2003/10/Serialization/",
			"unsignedInt");
	private final static QName _Long_QNAME = new QName(
			"http://schemas.microsoft.com/2003/10/Serialization/", "long");
	private final static QName _Float_QNAME = new QName(
			"http://schemas.microsoft.com/2003/10/Serialization/", "float");
	private final static QName _Double_QNAME = new QName(
			"http://schemas.microsoft.com/2003/10/Serialization/", "double");
	private final static QName _Decimal_QNAME = new QName(
			"http://schemas.microsoft.com/2003/10/Serialization/", "decimal");
	private final static QName _Boolean_QNAME = new QName(
			"http://schemas.microsoft.com/2003/10/Serialization/", "boolean");
	private final static QName _UnsignedShort_QNAME = new QName(
			"http://schemas.microsoft.com/2003/10/Serialization/",
			"unsignedShort");
	private final static QName _UnsignedByte_QNAME = new QName(
			"http://schemas.microsoft.com/2003/10/Serialization/",
			"unsignedByte");
	private final static QName _Short_QNAME = new QName(
			"http://schemas.microsoft.com/2003/10/Serialization/", "short");
	private final static QName _String_QNAME = new QName(
			"http://schemas.microsoft.com/2003/10/Serialization/", "string");
	private final static QName _AnyType_QNAME = new QName(
			"http://schemas.microsoft.com/2003/10/Serialization/", "anyType");
	private final static QName _Char_QNAME = new QName(
			"http://schemas.microsoft.com/2003/10/Serialization/", "char");
	private final static QName _Guid_QNAME = new QName(
			"http://schemas.microsoft.com/2003/10/Serialization/", "guid");
	private final static QName _AnyURI_QNAME = new QName(
			"http://schemas.microsoft.com/2003/10/Serialization/", "anyURI");
	private final static QName _Byte_QNAME = new QName(
			"http://schemas.microsoft.com/2003/10/Serialization/", "byte");
	private final static QName _DateTime_QNAME = new QName(
			"http://schemas.microsoft.com/2003/10/Serialization/", "dateTime");
	private final static QName _Int_QNAME = new QName(
			"http://schemas.microsoft.com/2003/10/Serialization/", "int");
	private final static QName _QName_QNAME = new QName(
			"http://schemas.microsoft.com/2003/10/Serialization/", "QName");
	private final static QName _Duration_QNAME = new QName(
			"http://schemas.microsoft.com/2003/10/Serialization/", "duration");
	private final static QName _UnsignedLong_QNAME = new QName(
			"http://schemas.microsoft.com/2003/10/Serialization/",
			"unsignedLong");
	private final static QName _Base64Binary_QNAME = new QName(
			"http://schemas.microsoft.com/2003/10/Serialization/",
			"base64Binary");
	private final static QName _CMSETQUOTATIONResponseCMSETQUOTATIONResult_QNAME = new QName(
			"http://tempuri.org/", "CMS_ETQUOTATIONResult");

	/**
	 * Create a new ObjectFactory that can be used to create new instances of
	 * schema derived classes for package: net.atos.wcs.webservice.client
	 * 
	 */
	public ObjectFactory() {
	}

	/**
	 * Create an instance of {@link CMSBPCONTACTALTERResponse }
	 * 
	 */
	public CMSBPCONTACTALTERResponse createCMSBPCONTACTALTERResponse() {
		return new CMSBPCONTACTALTERResponse();
	}

	/**
	 * Create an instance of {@link CMSBPCONTACTALTER }
	 * 
	 */
	public CMSBPCONTACTALTER createCMSBPCONTACTALTER() {
		return new CMSBPCONTACTALTER();
	}

	/**
	 * Create an instance of {@link CMSCURRENTDDACCOUNTResponse }
	 * 
	 */
	public CMSCURRENTDDACCOUNTResponse createCMSCURRENTDDACCOUNTResponse() {
		return new CMSCURRENTDDACCOUNTResponse();
	}

	/**
	 * Create an instance of {@link CMSINTERESTCHARGEWAIVEResponse }
	 * 
	 */
	public CMSINTERESTCHARGEWAIVEResponse createCMSINTERESTCHARGEWAIVEResponse() {
		return new CMSINTERESTCHARGEWAIVEResponse();
	}

	/**
	 * Create an instance of {@link CMSCURRENTDDACCOUNT }
	 * 
	 */
	public CMSCURRENTDDACCOUNT createCMSCURRENTDDACCOUNT() {
		return new CMSCURRENTDDACCOUNT();
	}

	/**
	 * Create an instance of {@link CMSETQUOTATION }
	 * 
	 */
	public CMSETQUOTATION createCMSETQUOTATION() {
		return new CMSETQUOTATION();
	}

	/**
	 * Create an instance of {@link CMSETQUOTATIONResponse }
	 * 
	 */
	public CMSETQUOTATIONResponse createCMSETQUOTATIONResponse() {
		return new CMSETQUOTATIONResponse();
	}

	/**
	 * Create an instance of {@link CMSINTERESTCHARGEWAIVE }
	 * 
	 */
	public CMSINTERESTCHARGEWAIVE createCMSINTERESTCHARGEWAIVE() {
		return new CMSINTERESTCHARGEWAIVE();
	}

	/**
	 * Create an instance of {@link JAXBElement }{@code <}{@link String }{@code >}}
	 * 
	 */
	@XmlElementDecl(namespace = "http://tempuri.org/", name = "CMS_BP_CONTACT_ALTERResult", scope = CMSBPCONTACTALTERResponse.class)
	public JAXBElement<String> createCMSBPCONTACTALTERResponseCMSBPCONTACTALTERResult(
			String value) {
		return new JAXBElement<String>(
				_CMSBPCONTACTALTERResponseCMSBPCONTACTALTERResult_QNAME,
				String.class, CMSBPCONTACTALTERResponse.class, value);
	}

	/**
	 * Create an instance of {@link JAXBElement }{@code <}{@link String }{@code >}}
	 * 
	 */
	@XmlElementDecl(namespace = "http://tempuri.org/", name = "xmlString", scope = CMSBPCONTACTALTER.class)
	public JAXBElement<String> createCMSBPCONTACTALTERXmlString(String value) {
		return new JAXBElement<String>(_CMSBPCONTACTALTERXmlString_QNAME,
				String.class, CMSBPCONTACTALTER.class, value);
	}

	/**
	 * Create an instance of {@link JAXBElement }{@code <}{@link String }{@code >}}
	 * 
	 */
	@XmlElementDecl(namespace = "http://tempuri.org/", name = "CMS_CURRENT_DDACCOUNTResult", scope = CMSCURRENTDDACCOUNTResponse.class)
	public JAXBElement<String> createCMSCURRENTDDACCOUNTResponseCMSCURRENTDDACCOUNTResult(
			String value) {
		return new JAXBElement<String>(
				_CMSCURRENTDDACCOUNTResponseCMSCURRENTDDACCOUNTResult_QNAME,
				String.class, CMSCURRENTDDACCOUNTResponse.class, value);
	}

	/**
	 * Create an instance of {@link JAXBElement }{@code <}{@link String }{@code >}}
	 * 
	 */
	@XmlElementDecl(namespace = "http://tempuri.org/", name = "CMS_INTEREST_CHARGE_WAIVEResult", scope = CMSINTERESTCHARGEWAIVEResponse.class)
	public JAXBElement<String> createCMSINTERESTCHARGEWAIVEResponseCMSINTERESTCHARGEWAIVEResult(
			String value) {
		return new JAXBElement<String>(
				_CMSINTERESTCHARGEWAIVEResponseCMSINTERESTCHARGEWAIVEResult_QNAME,
				String.class, CMSINTERESTCHARGEWAIVEResponse.class, value);
	}

	/**
	 * Create an instance of {@link JAXBElement }{@code <}{@link String }{@code >}}
	 * 
	 */
	@XmlElementDecl(namespace = "http://tempuri.org/", name = "xmlString", scope = CMSCURRENTDDACCOUNT.class)
	public JAXBElement<String> createCMSCURRENTDDACCOUNTXmlString(String value) {
		return new JAXBElement<String>(_CMSBPCONTACTALTERXmlString_QNAME,
				String.class, CMSCURRENTDDACCOUNT.class, value);
	}

	/**
	 * Create an instance of {@link JAXBElement }{@code <}{@link String }{@code >}}
	 * 
	 */
	@XmlElementDecl(namespace = "http://tempuri.org/", name = "xmlString", scope = CMSETQUOTATION.class)
	public JAXBElement<String> createCMSETQUOTATIONXmlString(String value) {
		return new JAXBElement<String>(_CMSBPCONTACTALTERXmlString_QNAME,
				String.class, CMSETQUOTATION.class, value);
	}

	/**
	 * Create an instance of {@link JAXBElement }{@code <}{@link Long }{@code >}}
	 * 
	 */
	@XmlElementDecl(namespace = "http://schemas.microsoft.com/2003/10/Serialization/", name = "unsignedInt")
	public JAXBElement<Long> createUnsignedInt(Long value) {
		return new JAXBElement<Long>(_UnsignedInt_QNAME, Long.class, null,
				value);
	}

	/**
	 * Create an instance of {@link JAXBElement }{@code <}{@link Long }{@code >}}
	 * 
	 */
	@XmlElementDecl(namespace = "http://schemas.microsoft.com/2003/10/Serialization/", name = "long")
	public JAXBElement<Long> createLong(Long value) {
		return new JAXBElement<Long>(_Long_QNAME, Long.class, null, value);
	}

	/**
	 * Create an instance of {@link JAXBElement }{@code <}{@link Float }{@code >}}
	 * 
	 */
	@XmlElementDecl(namespace = "http://schemas.microsoft.com/2003/10/Serialization/", name = "float")
	public JAXBElement<Float> createFloat(Float value) {
		return new JAXBElement<Float>(_Float_QNAME, Float.class, null, value);
	}

	/**
	 * Create an instance of {@link JAXBElement }{@code <}{@link Double }{@code >}}
	 * 
	 */
	@XmlElementDecl(namespace = "http://schemas.microsoft.com/2003/10/Serialization/", name = "double")
	public JAXBElement<Double> createDouble(Double value) {
		return new JAXBElement<Double>(_Double_QNAME, Double.class, null, value);
	}

	/**
	 * Create an instance of {@link JAXBElement }{@code <}{@link BigDecimal }{@code >}}
	 * 
	 */
	@XmlElementDecl(namespace = "http://schemas.microsoft.com/2003/10/Serialization/", name = "decimal")
	public JAXBElement<BigDecimal> createDecimal(BigDecimal value) {
		return new JAXBElement<BigDecimal>(_Decimal_QNAME, BigDecimal.class,
				null, value);
	}

	/**
	 * Create an instance of {@link JAXBElement }{@code <}{@link Boolean }{@code >}}
	 * 
	 */
	@XmlElementDecl(namespace = "http://schemas.microsoft.com/2003/10/Serialization/", name = "boolean")
	public JAXBElement<Boolean> createBoolean(Boolean value) {
		return new JAXBElement<Boolean>(_Boolean_QNAME, Boolean.class, null,
				value);
	}

	/**
	 * Create an instance of {@link JAXBElement }{@code <}{@link Integer }{@code >}}
	 * 
	 */
	@XmlElementDecl(namespace = "http://schemas.microsoft.com/2003/10/Serialization/", name = "unsignedShort")
	public JAXBElement<Integer> createUnsignedShort(Integer value) {
		return new JAXBElement<Integer>(_UnsignedShort_QNAME, Integer.class,
				null, value);
	}

	/**
	 * Create an instance of {@link JAXBElement }{@code <}{@link Short }{@code >}}
	 * 
	 */
	@XmlElementDecl(namespace = "http://schemas.microsoft.com/2003/10/Serialization/", name = "unsignedByte")
	public JAXBElement<Short> createUnsignedByte(Short value) {
		return new JAXBElement<Short>(_UnsignedByte_QNAME, Short.class, null,
				value);
	}

	/**
	 * Create an instance of {@link JAXBElement }{@code <}{@link Short }{@code >}}
	 * 
	 */
	@XmlElementDecl(namespace = "http://schemas.microsoft.com/2003/10/Serialization/", name = "short")
	public JAXBElement<Short> createShort(Short value) {
		return new JAXBElement<Short>(_Short_QNAME, Short.class, null, value);
	}

	/**
	 * Create an instance of {@link JAXBElement }{@code <}{@link String }{@code >}}
	 * 
	 */
	@XmlElementDecl(namespace = "http://schemas.microsoft.com/2003/10/Serialization/", name = "string")
	public JAXBElement<String> createString(String value) {
		return new JAXBElement<String>(_String_QNAME, String.class, null, value);
	}

	/**
	 * Create an instance of {@link JAXBElement }{@code <}{@link Object }{@code >}}
	 * 
	 */
	@XmlElementDecl(namespace = "http://schemas.microsoft.com/2003/10/Serialization/", name = "anyType")
	public JAXBElement<Object> createAnyType(Object value) {
		return new JAXBElement<Object>(_AnyType_QNAME, Object.class, null,
				value);
	}

	/**
	 * Create an instance of {@link JAXBElement }{@code <}{@link Integer }{@code >}}
	 * 
	 */
	@XmlElementDecl(namespace = "http://schemas.microsoft.com/2003/10/Serialization/", name = "char")
	public JAXBElement<Integer> createChar(Integer value) {
		return new JAXBElement<Integer>(_Char_QNAME, Integer.class, null, value);
	}

	/**
	 * Create an instance of {@link JAXBElement }{@code <}{@link String }{@code >}}
	 * 
	 */
	@XmlElementDecl(namespace = "http://schemas.microsoft.com/2003/10/Serialization/", name = "guid")
	public JAXBElement<String> createGuid(String value) {
		return new JAXBElement<String>(_Guid_QNAME, String.class, null, value);
	}

	/**
	 * Create an instance of {@link JAXBElement }{@code <}{@link String }{@code >}}
	 * 
	 */
	@XmlElementDecl(namespace = "http://schemas.microsoft.com/2003/10/Serialization/", name = "anyURI")
	public JAXBElement<String> createAnyURI(String value) {
		return new JAXBElement<String>(_AnyURI_QNAME, String.class, null, value);
	}

	/**
	 * Create an instance of {@link JAXBElement }{@code <}{@link Byte }{@code >}}
	 * 
	 */
	@XmlElementDecl(namespace = "http://schemas.microsoft.com/2003/10/Serialization/", name = "byte")
	public JAXBElement<Byte> createByte(Byte value) {
		return new JAXBElement<Byte>(_Byte_QNAME, Byte.class, null, value);
	}

	/**
	 * Create an instance of {@link JAXBElement }{@code <}{@link XMLGregorianCalendar }{@code >}}
	 * 
	 */
	@XmlElementDecl(namespace = "http://schemas.microsoft.com/2003/10/Serialization/", name = "dateTime")
	public JAXBElement<XMLGregorianCalendar> createDateTime(
			XMLGregorianCalendar value) {
		return new JAXBElement<XMLGregorianCalendar>(_DateTime_QNAME,
				XMLGregorianCalendar.class, null, value);
	}

	/**
	 * Create an instance of {@link JAXBElement }{@code <}{@link Integer }{@code >}}
	 * 
	 */
	@XmlElementDecl(namespace = "http://schemas.microsoft.com/2003/10/Serialization/", name = "int")
	public JAXBElement<Integer> createInt(Integer value) {
		return new JAXBElement<Integer>(_Int_QNAME, Integer.class, null, value);
	}

	/**
	 * Create an instance of {@link JAXBElement }{@code <}{@link QName }{@code >}}
	 * 
	 */
	@XmlElementDecl(namespace = "http://schemas.microsoft.com/2003/10/Serialization/", name = "QName")
	public JAXBElement<QName> createQName(QName value) {
		return new JAXBElement<QName>(_QName_QNAME, QName.class, null, value);
	}

	/**
	 * Create an instance of {@link JAXBElement }{@code <}{@link Duration }{@code >}}
	 * 
	 */
	@XmlElementDecl(namespace = "http://schemas.microsoft.com/2003/10/Serialization/", name = "duration")
	public JAXBElement<Duration> createDuration(Duration value) {
		return new JAXBElement<Duration>(_Duration_QNAME, Duration.class, null,
				value);
	}

	/**
	 * Create an instance of {@link JAXBElement }{@code <}{@link BigInteger }{@code >}}
	 * 
	 */
	@XmlElementDecl(namespace = "http://schemas.microsoft.com/2003/10/Serialization/", name = "unsignedLong")
	public JAXBElement<BigInteger> createUnsignedLong(BigInteger value) {
		return new JAXBElement<BigInteger>(_UnsignedLong_QNAME,
				BigInteger.class, null, value);
	}

	/**
	 * Create an instance of {@link JAXBElement }{@code <}{@link byte[]}{@code >}}
	 * 
	 */
	@XmlElementDecl(namespace = "http://schemas.microsoft.com/2003/10/Serialization/", name = "base64Binary")
	public JAXBElement<byte[]> createBase64Binary(byte[] value) {
		return new JAXBElement<byte[]>(_Base64Binary_QNAME, byte[].class, null,
				((byte[]) value));
	}

	/**
	 * Create an instance of {@link JAXBElement }{@code <}{@link String }{@code >}}
	 * 
	 */
	@XmlElementDecl(namespace = "http://tempuri.org/", name = "CMS_ETQUOTATIONResult", scope = CMSETQUOTATIONResponse.class)
	public JAXBElement<String> createCMSETQUOTATIONResponseCMSETQUOTATIONResult(
			String value) {
		return new JAXBElement<String>(
				_CMSETQUOTATIONResponseCMSETQUOTATIONResult_QNAME,
				String.class, CMSETQUOTATIONResponse.class, value);
	}

	/**
	 * Create an instance of {@link JAXBElement }{@code <}{@link String }{@code >}}
	 * 
	 */
	@XmlElementDecl(namespace = "http://tempuri.org/", name = "xmlString", scope = CMSINTERESTCHARGEWAIVE.class)
	public JAXBElement<String> createCMSINTERESTCHARGEWAIVEXmlString(
			String value) {
		return new JAXBElement<String>(_CMSBPCONTACTALTERXmlString_QNAME,
				String.class, CMSINTERESTCHARGEWAIVE.class, value);
	}

}
