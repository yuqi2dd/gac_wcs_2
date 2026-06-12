package net.atos.wcs.accountEvent.web;
/**
 * 会计事件功能编码常量
 * @author a574663
 *
 */
public class AccEventConstants {
	
	public static String CMS_PACKAGEPRINCIPAL = "CMSPACKAGEPRINCIPAL";  //CMS核销之后传给WCS的打包本金
	public static String CMS_PACKAGEINTEREST = "CMSPACKAGEINTEREST";   //CMS核销之后传给WCS的将打包利息
	public static String CMS_PACKAGECHARGE = "CMSPACKAGECHARGE";   //CMS核销之后传给WCS的将打包费用
	public static String PACKAGEPRINCIPAL = "PACKAGEPRINCIPAL";   //手工录入了收到的款后，先冲本金
	public static String OTHER = "OTHER";   //冲完费用后确认其他收入（如有）
	public static String PACKAGEINTEREST = "PACKAGEINTEREST";   //冲完本金后冲利息-打包利息
	public static String WCSINTEREST = "WCSINTEREST";   //冲完本金后冲利息-核销后利息
	public static String PACKAGECHARGE = "PACKAGECHARGE";   //冲完利息后冲费用-打包费用
	public static String WCSCHARGE = "WCSCHARGE";   //冲完利息后冲费用-核销后费用
//	public static String RECEIPTSREVERSAL_OTHER = "RECEIPTSREVERSALOTHER";   //其它收入撤销
	public static String RECEIPTSREVERSAL_BJ = "RECEIPTSREVERSALBJ";   //撤销本金
	public static String RECEIPTSREVERSAL_PLX = "RECEIPTSREVERSALPLX";//撤销利息-打包利息
	public static String RECEIPTSREVERSAL_HXLX = "RECEIPTSREVERSALHXLX";//撤销利息-核销后利息
	public static String RECEIPTSREVERSAL_PFEE = "RECEIPTSREVERSALPFEE";//撤销费用-打包费用
	public static String RECEIPTSREVERSAL_HXFEE = "RECEIPTSREVERSALHXFEE";//撤销费用-核销后费用
	public static String WRITEOFF_INTEREST = "WRITEOFFINTEREST";   //产生新利息时产生会计事件
	public static String WRITEOFF_INFEE_PENALTY = "WRITEOFFINFEEPENALTY";   //产生新利息时产生会计事件
	public static String WRITEOFF_INFEE_GBF = "WRITEOFFINFEEGBF";   //催收工本费（每次人民币200元）
	public static String WRITEOFF_INFEE_OTHER = "WRITEOFFINFEEOTHER";   //核销后产生的费用
	public static String WAIVEOFF_CANCEL_BJ = "WAIVEOFFCANCELBJ";   //当WCS系统发出本金减免撤销操作时，将本金减免撤销
	public static String WAIVEOFF_CANCEL_PLX = "WAIVEOFFCANCELPLX";   //当WCS发系统出利息减免撤销操作时，将利息进行减免撤销-撤销已减免的打包利息
	public static String WAIVEOFF_CANCEL_HXLX = "WAIVEOFFCANCELHXLX";   //当WCS发系统出利息减免撤销操作时，将利息进行减免撤销-撤销已减免的核销后利息
	public static String WAIVEOFF_CANCEL_PFEE = "WAIVEOFFCANCELPFEE";   //当WCS系统发出费用减免撤销操作时，将费用进行减免撤销-撤销已减免的打包利息
	public static String WAIVEOFF_CANCEL_HXFEE = "WAIVEOFFCANCELHXFEE";   //当WCS系统发出费用减免撤销操作时，将费用进行减免撤销-撤销已减免的核销后利息
	public static String WAIVEFEE_CODE_BJ = "WAIVEFEECODEBJ";   //当WCS系统发出本金减免操作时，将本金进行减免
	public static String WAIVEFEE_CMS_LX = "WAIVEFEECMSLX";   //当WCS发系统出利息减免操作时，将利息进行减免-减免打包利息
	public static String WAIVEFEE_WCS_LX = "WAIVEFEEWCSLX";   //当WCS发系统出利息减免操作时，将利息进行减免-减免核销后利息
	public static String WAIVEFEE_CMS_FEE = "WAIVEFEECMSFEE";   //减免打包利息
	public static String WAIVEFEE_WCS_FEE = "WAIVEFEEWCSFEE";   //减免打包利息
	
	public static String DEFAULT_BANK_ACCOUNT ="3602041729420666657";
	
}
