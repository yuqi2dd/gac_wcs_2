package net.atos.wcs.entity.litiga;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.Date;

import net.atos.wcs.entity.cases.CaseSumNew;

public class LitigaEstimate implements java.io.Serializable
{
	private static final long serialVersionUID = 5368612977431463472L;

	// Fields

	private String estimateId;
	private CaseSumNew caseSumNew;
	private String contractNo;
	private String agencyProperty;
	private String orgName;
	private Long startingPrice;
	private Long auctionPrice;
	private String orgAddress;
	private String linkman;
	private String phone;
	private Date estimateTime;
	private BigDecimal estimateAmount;
	private String memo;
	private String enterUserId;
	private Timestamp enterTime;

	public String getEstimateId()
	{
		return estimateId;
	}

	public void setEstimateId(String estimateId)
	{
		this.estimateId = estimateId;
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

	public String getOrgName()
	{
		return orgName;
	}

	public void setOrgName(String orgName)
	{
		this.orgName = orgName;
	}

	public String getOrgAddress()
	{
		return orgAddress;
	}

	public void setOrgAddress(String orgAddress)
	{
		this.orgAddress = orgAddress;
	}

	public String getLinkman()
	{
		return linkman;
	}

	public void setLinkman(String linkman)
	{
		this.linkman = linkman;
	}

	public String getPhone()
	{
		return phone;
	}

	public void setPhone(String phone)
	{
		this.phone = phone;
	}

	public Date getEstimateTime()
	{
		return estimateTime;
	}

	public void setEstimateTime(Date estimateTime)
	{
		this.estimateTime = estimateTime;
	}

	public BigDecimal getEstimateAmount()
	{
		return estimateAmount;
	}

	public void setEstimateAmount(BigDecimal estimateAmount)
	{
		this.estimateAmount = estimateAmount;
	}

	public String getMemo()
	{
		return memo;
	}

	public void setMemo(String memo)
	{
		this.memo = memo;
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

	public String getAgencyProperty()
	{
		return agencyProperty;
	}

	public void setAgencyProperty(String agencyProperty)
	{
		this.agencyProperty = agencyProperty;
	}

	public Long getStartingPrice()
	{
		return startingPrice;
	}

	public void setStartingPrice(Long startingPrice)
	{
		this.startingPrice = startingPrice;
	}

	public Long getAuctionPrice()
	{
		return auctionPrice;
	}

	public void setAuctionPrice(Long auctionPrice)
	{
		this.auctionPrice = auctionPrice;
	}

}