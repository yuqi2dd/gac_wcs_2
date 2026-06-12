package workbench.functions.channel.services;

import java.io.Serializable;
import java.util.List;

import workbench.entities.constants.ChannelConstants;
import workbench.entities.constants.MapEntity;

public class LetterContent extends MapEntity implements Serializable, IContent {

	
	private static final long serialVersionUID = -4075291930058251831L;

	private String letterAddress = null;

	private String postcode = null;

	private String letterContent = null;
	
	private int channelType = ChannelConstants.VAR_CHANNELLOG_TYPE_LETTER;
	private int addrType = ChannelConstants.VAR_CHANNELLOG_ADDR_HOME;
	private String postmode = null;
	
	private List cards = null;
	private String city = null;
	private String templateId = null;
	
	//private String addressee = null;


	
	public String getCity() {
		return city;
	}

	public String getTemplateId() {
		return templateId;
	}

	public void setTemplateId(String templateId) {
		this.templateId = templateId;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public String getPostmode() {
		return postmode;
	}

	public void setPostmode(String postmode) {
		this.postmode = postmode;
	}

	public List getCards() {
		return cards;
	}

	public void setCards(List cards) {
		this.cards = cards;
	}

//	public String getPostcode() {
//		return postcode;
//	}
//
//	public void setPostcode(String postcode) {
//		this.postcode = postcode;
//	}

	public int getChannelType() {
		return channelType;
	}

	public void setChannelType(int channelType) {
		this.channelType = channelType;
	}

	public int getAddrType() {
		return addrType;
	}

	public void setAddrType(int addrType) {
		this.addrType = addrType;
	}

	public String getLetterAddress() {
		return this.letterAddress;
	}

	public void setLetterAddress(String address) {
		this.letterAddress = address;
	}

	public String getletterPost() {
		return this.postcode;
	}

	public void setLetterPost(String letter_postcode) {
		this.postcode = letter_postcode;
	}

	public String getLetterContent() {
		return this.letterContent;
	}

	public void setLetterContent(String content) {
		this.letterContent = content;
	}
    public String toString(){
    	return "address:"+this.letterAddress+"|postcode:"+this.postcode+"|content:"+this.letterContent;
    }
	/*public String getAddressee() {
		return this.addressee;
	}

	public void setAddressee(String recever) {
		this.addressee = recever;
	}*/
	
}
