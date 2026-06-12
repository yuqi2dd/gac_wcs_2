package workbench.app.cc.entities.generated;

import workbench.core.model.ds.AbstractCompositePK;

public class CustomerFieldId extends AbstractCompositePK  implements java.io.Serializable {
	private String custnbr;
	private String banknbr;
	
	public CustomerFieldId(){
		
	}
	
	public CustomerFieldId(String custnbr, String banknbr){
		this.custnbr = custnbr;
		this.banknbr = banknbr;
		
	}

	public String getCustnbr() {
		return custnbr;
	}
	public void setCustnbr(String custnbr) {
		this.custnbr = custnbr;
	}
	public String getBanknbr() {
		return banknbr;
	}
	public void setBanknbr(String banknbr) {
		this.banknbr = banknbr;
	}
	
	public boolean equals(Object other) {
        if ( (this == other ) ) return true;
		 if ( (other == null ) ) return false;
		 if ( !(other instanceof CustomerFieldId) ) return false;
		 CustomerFieldId castOther = ( CustomerFieldId ) other; 
        
		 return ( (this.getCustnbr()==castOther.getCustnbr()) || ( this.getCustnbr()!=null && castOther.getCustnbr()!=null && this.getCustnbr().equals(castOther.getCustnbr()) ) )
&& ( (this.getBanknbr()==castOther.getBanknbr()) || ( this.getBanknbr()!=null && castOther.getBanknbr()!=null && this.getBanknbr().equals(castOther.getBanknbr()) ) );
  }
  
  public int hashCode() {
        int result = 17;
        
        result = 37 * result + ( getCustnbr() == null ? 0 : this.getCustnbr().hashCode() );
        result = 37 * result + ( getBanknbr() == null ? 0 : this.getBanknbr().hashCode() );
        return result;
  }   
	
}
