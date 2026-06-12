package workbench.apps.css;
/*
 * 本类中的变量均在spring_interface_css.xml中配置
 * @CSS_PATH 生成CSS批量文件的路径
 * @SMS_WRITE_PATH 生成SMS批量发送短信文件的路径
 * @SMS_READ_PATH 读取SMS短信失败提醒文件的路径
 */
public class InterfaceConstant {
	public static String CCS_PATH;
	public static String CCS_REMOTE_PATH;
	public static String CCS_BAK_PATH;
	public static String SMS_WRITE_PATH;
	public static String SMS_READ_PATH;
	public static String SMS_WRITE_REMOTE_PATH;
	public static String SMS_WRITE_BAK_PATH;
	
	
	public String getCCS_PATH() {
		return CCS_PATH;
	}
	public void setCCS_PATH(String ccs_path) {
		CCS_PATH = ccs_path;
	}
	public String getSMS_WRITE_PATH() {
		return SMS_WRITE_PATH;
	}
	public void setSMS_WRITE_PATH(String sms_write_path) {
		SMS_WRITE_PATH = sms_write_path;
	}
	public String getSMS_READ_PATH() {
		return SMS_READ_PATH;
	}
	public void setSMS_READ_PATH(String sms_read_path) {
		SMS_READ_PATH = sms_read_path;
	}
	public  String getCCS_REMOTE_PATH() {
		return CCS_REMOTE_PATH;
	}
	public  void setCCS_REMOTE_PATH(String ccs_REMOTE_PATH) {
		CCS_REMOTE_PATH = ccs_REMOTE_PATH;
	}
	public  String getCCS_BAK_PATH() {
		return CCS_BAK_PATH;
	}
	public  void setCCS_BAK_PATH(String ccs_BAK_PATH) {
		CCS_BAK_PATH = ccs_BAK_PATH;
	}
	public  String getSMS_WRITE_REMOTE_PATH() {
		return SMS_WRITE_REMOTE_PATH;
	}
	public  void setSMS_WRITE_REMOTE_PATH(String sms_WRITE_REMOTE_PATH) {
		SMS_WRITE_REMOTE_PATH = sms_WRITE_REMOTE_PATH;
	}
	public  String getSMS_WRITE_BAK_PATH() {
		return SMS_WRITE_BAK_PATH;
	}
	public  void setSMS_WRITE_BAK_PATH(String sms_WRITE_BAK_PATH) {
		SMS_WRITE_BAK_PATH = sms_WRITE_BAK_PATH;
	}

}
