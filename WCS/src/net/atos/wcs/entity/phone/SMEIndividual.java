package net.atos.wcs.entity.phone;

import java.util.Date;

/**
 * @author a613642
 */

public class SMEIndividual implements java.io.Serializable {

	// Fields

	private String application_number;
	private String identification_code;
	private String name_chinese;
	private Date date_of_birth;
	private String relationship;
	private String id_card_type;
	private String gender;
	private Date id_card_expiry_date;
	private String permanent_id_card;
	private String house_owner;
	private String occupation;
	private String id_number;

	private String ttype;
	
	// Constructors

	public String getTtype() {
		return ttype;
	}

	public void setTtype(String ttype) {
		this.ttype = ttype;
	}

	/** default constructor */
	public SMEIndividual() {
	}

	public String getId(){
		return application_number+"_"+identification_code;
	}

	public String getApplication_number() {
		return application_number;
	}

	public void setApplication_number(String application_number) {
		this.application_number = application_number;
	}

	public String getIdentification_code() {
		return identification_code;
	}

	public void setIdentification_code(String identification_code) {
		this.identification_code = identification_code;
	}


	public String getName_chinese() {
		return name_chinese;
	}


	public void setName_chinese(String name_chinese) {
		this.name_chinese = name_chinese;
	}



	public String getRelationship() {
		return relationship;
	}


	public void setRelationship(String relationship) {
		this.relationship = relationship;
	}


	public String getId_card_type() {
		return id_card_type;
	}


	public void setId_card_type(String id_card_type) {
		this.id_card_type = id_card_type;
	}


	public String getGender() {
		return gender;
	}


	public void setGender(String gender) {
		this.gender = gender;
	}




	public String getPermanent_id_card() {
		return permanent_id_card;
	}


	public void setPermanent_id_card(String permanent_id_card) {
		this.permanent_id_card = permanent_id_card;
	}


	public String getHouse_owner() {
		return house_owner;
	}


	public void setHouse_owner(String house_owner) {
		this.house_owner = house_owner;
	}


	public String getOccupation() {
		return occupation;
	}


	public void setOccupation(String occupation) {
		this.occupation = occupation;
	}


	public String getId_number() {
		return id_number;
	}


	public void setId_number(String id_number) {
		this.id_number = id_number;
	}


	public Date getDate_of_birth() {
		return date_of_birth;
	}


	public void setDate_of_birth(Date date_of_birth) {
		this.date_of_birth = date_of_birth;
	}


	public Date getId_card_expiry_date() {
		return id_card_expiry_date;
	}


	public void setId_card_expiry_date(Date id_card_expiry_date) {
		this.id_card_expiry_date = id_card_expiry_date;
	}


	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result
				+ ((date_of_birth == null) ? 0 : date_of_birth.hashCode());
		result = prime * result + ((gender == null) ? 0 : gender.hashCode());
		result = prime * result
				+ ((house_owner == null) ? 0 : house_owner.hashCode());
		result = prime
				* result
				+ ((id_card_expiry_date == null) ? 0 : id_card_expiry_date
						.hashCode());
		result = prime * result
				+ ((id_card_type == null) ? 0 : id_card_type.hashCode());
		result = prime * result
				+ ((id_number == null) ? 0 : id_number.hashCode());
		result = prime * result
				+ ((name_chinese == null) ? 0 : name_chinese.hashCode());
		result = prime * result
				+ ((occupation == null) ? 0 : occupation.hashCode());
		result = prime
				* result
				+ ((permanent_id_card == null) ? 0 : permanent_id_card
						.hashCode());
		result = prime * result
				+ ((relationship == null) ? 0 : relationship.hashCode());
		return result;
	}


	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		SMEIndividual other = (SMEIndividual) obj;
		if (date_of_birth == null) {
			if (other.date_of_birth != null)
				return false;
		} else if (!date_of_birth.equals(other.date_of_birth))
			return false;
		if (gender == null) {
			if (other.gender != null)
				return false;
		} else if (!gender.equals(other.gender))
			return false;
		if (house_owner == null) {
			if (other.house_owner != null)
				return false;
		} else if (!house_owner.equals(other.house_owner))
			return false;
		if (id_card_expiry_date == null) {
			if (other.id_card_expiry_date != null)
				return false;
		} else if (!id_card_expiry_date.equals(other.id_card_expiry_date))
			return false;
		if (id_card_type == null) {
			if (other.id_card_type != null)
				return false;
		} else if (!id_card_type.equals(other.id_card_type))
			return false;
		if (id_number == null) {
			if (other.id_number != null)
				return false;
		} else if (!id_number.equals(other.id_number))
			return false;
		if (name_chinese == null) {
			if (other.name_chinese != null)
				return false;
		} else if (!name_chinese.equals(other.name_chinese))
			return false;
		if (occupation == null) {
			if (other.occupation != null)
				return false;
		} else if (!occupation.equals(other.occupation))
			return false;
		if (permanent_id_card == null) {
			if (other.permanent_id_card != null)
				return false;
		} else if (!permanent_id_card.equals(other.permanent_id_card))
			return false;
		if (relationship == null) {
			if (other.relationship != null)
				return false;
		} else if (!relationship.equals(other.relationship))
			return false;
		return true;
	}




}