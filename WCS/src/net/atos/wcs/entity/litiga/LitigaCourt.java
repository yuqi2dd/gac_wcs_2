package net.atos.wcs.entity.litiga;

import java.sql.Timestamp;

import net.atos.wcs.entity.cases.CaseSumNew;

public class LitigaCourt implements java.io.Serializable
{
	private static final long serialVersionUID = 8928230442465383543L;

	// Fields

	private String courtId;
	private CaseSumNew caseSumNew;
	private String contractNo;
	private String courtName;
	private String courtType;
	private String justice;
	private String phone;
	private String memo;
	private String judgesType;
	private String clerkName;
	private String courtAddress;
	private String city;
	private String district;
	private String enterUserId;
	private Timestamp enterTime;

	public String getCourtId()
	{
		return courtId;
	}

	public void setCourtId(String courtId)
	{
		this.courtId = courtId;
	}

	public CaseSumNew getCaseSumNew()
	{
		return caseSumNew;
	}

	public void setCaseSumNew(CaseSumNew caseSumNew)
	{
		this.caseSumNew = caseSumNew;
	}

	public String getContractNo()
	{
		return contractNo;
	}

	public void setContractNo(String contractNo)
	{
		this.contractNo = contractNo;
	}

	public String getCourtName()
	{
		return courtName;
	}

	public void setCourtName(String courtName)
	{
		this.courtName = courtName;
	}

	public String getCourtType()
	{
		return courtType;
	}

	public void setCourtType(String courtType)
	{
		this.courtType = courtType;
	}

	public String getJustice()
	{
		return justice;
	}

	public void setJustice(String justice)
	{
		this.justice = justice;
	}

	public String getPhone()
	{
		return phone;
	}

	public void setPhone(String phone)
	{
		this.phone = phone;
	}

	public String getCourtAddress()
	{
		return courtAddress;
	}

	public void setCourtAddress(String courtAddress)
	{
		this.courtAddress = courtAddress;
	}

	public String getCity()
	{
		return city;
	}

	public void setCity(String city)
	{
		this.city = city;
	}

	public String getDistrict()
	{
		return district;
	}

	public void setDistrict(String district)
	{
		this.district = district;
	}

	public String getEnterUserId()
	{
		return enterUserId;
	}

	public void setEnterUserId(String enterUserId)
	{
		this.enterUserId = enterUserId;
	}

	public Timestamp getEnterTime()
	{
		return enterTime;
	}

	public void setEnterTime(Timestamp enterTime)
	{
		this.enterTime = enterTime;
	}

	public String getMemo()
	{
		return memo;
	}

	public void setMemo(String memo)
	{
		this.memo = memo;
	}

	public String getJudgesType()
	{
		return judgesType;
	}

	public void setJudgesType(String judgesType)
	{
		this.judgesType = judgesType;
	}

	public String getClerkName()
	{
		return clerkName;
	}

	public void setClerkName(String clerkName)
	{
		this.clerkName = clerkName;
	}

}