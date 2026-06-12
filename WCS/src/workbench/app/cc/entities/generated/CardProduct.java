package workbench.app.cc.entities.generated;

public class CardProduct implements java.io.Serializable {
	/**
	 * 
	 */
	private static final long serialVersionUID = 8513988671631449430L;

	private String cardProductId;

	private String pdtDesc;

	private String isGold = "N";

	private String isPlatium = "N";

	public String getCardProductId() {
		return cardProductId;
	}

	public void setCardProductId(String cardProductId) {
		this.cardProductId = cardProductId;
	}

	public String getIsGold() {
		return isGold;
	}

	public void setIsGold(String isGold) {
		this.isGold = isGold;
	}

	public String getIsPlatium() {
		return isPlatium;
	}

	public void setIsPlatium(String isPlatium) {
		this.isPlatium = isPlatium;
	}

	public String getPdtDesc() {
		return pdtDesc;
	}

	public void setPdtDesc(String pdtDesc) {
		this.pdtDesc = pdtDesc;
	}

}
