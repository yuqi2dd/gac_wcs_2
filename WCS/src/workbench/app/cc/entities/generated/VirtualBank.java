/*
 * Created Fri Jul 13 10:31:00 GMT+08:00 2007 by MyEclipse Hibernate Tool.
 */
package workbench.app.cc.entities.generated;

import java.io.Serializable;

/**
 * A class that represents a row in the 'CT_VIRTUAL_BANK' table. This class may
 * be customized as it is never re-generated after being created.
 */
public class VirtualBank implements Serializable {
	private VirtualBankKey id;

	private String virtualBankNbr;

	/**
	 * Simple constructor of CtVirtualBank instances.
	 */
	public VirtualBank() {
	}

	/**
	 * Constructor of CtVirtualBank instances given a composite primary key.
	 * 
	 * @param id
	 */
	public VirtualBank(VirtualBankKey id, String virtualBankNbr) {
		this.virtualBankNbr = virtualBankNbr;
		this.id = id;
	}

	public String getVirtualBankNbr() {
		return virtualBankNbr;
	}

	public void setVirtualBankNbr(String virtualBankNbr) {
		this.virtualBankNbr = virtualBankNbr;
	}

	public VirtualBankKey getId() {
		return id;
	}

	public void setId(VirtualBankKey id) {
		this.id = id;
	}

	public String getBankNbr(){
		if (id==null)
			return null;
		return id.getBankNbr();
		}
	
	public void setBankNbr(String bankNbr){
		if (id==null)
			id = new VirtualBankKey();
		id.setBankNbr(bankNbr);
	}

	public String getBranchNbr(){
		if (id==null)
			return null;
		return id.getBranchNbr();
	}
	
	public void setBranchNbr(String branchNbr){
		if (id==null)
			id = new VirtualBankKey();
		id.setBranchNbr(branchNbr);
	}
	/* Add customized code below */

}
