/**
 * 
 */
package workbench.apps.cc.entity.help;

import org.springframework.util.Assert;

/**
 * DOCUMENT ME!
 * 
 * @author <a href="mailto:wangtao.pkuss@gmail.com">Wang Tao</a> 2007-3-22
 */
public class CardInfo {
	public static final int CRDNBR_FIELD_LENGTH= 19;
	
	public static String formatCrdnbr(String crdnbr) {
		Assert.notNull(crdnbr);
		if(crdnbr.length()<CRDNBR_FIELD_LENGTH) {
			StringBuffer sb = new StringBuffer(crdnbr);
			for (int i = 0; i < (CRDNBR_FIELD_LENGTH-crdnbr.length()); i++) {
				sb.append(" ");
			}
			return sb.toString();
		}else if (crdnbr.length()>CRDNBR_FIELD_LENGTH) {
			throw new IllegalArgumentException("card number over length"+CRDNBR_FIELD_LENGTH + " :"+crdnbr);
		}
		return crdnbr;
	}

}
