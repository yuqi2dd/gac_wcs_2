package workbench.apps.cc.entity.constants;
/**
 * Constants for Avaya PDS system
 * @author Helen Jin
 * @Time Nov 28, 2008
 */
public interface PDSConstants {
	String PDS_IP = "172.16.237.48";
	int PDS_PORT = 21;
	String PDS_USER_NAME = "sysadm";
	String PDS_PASSWORD = "sysadm";
	String PDS_PATH = "/opt/avaya/pds/xfer/public/public";
	String UPLOAD_LOCAL_FILE_NAME = "D:\\Avaya\\rcvfile2.raw";
	String UPLOAD_REMOTE_FILE_NAME = "rcvfile2.raw";
	String DOWNLOAD_LOCAL_FILE_NAME = "D:\\Avaya\\xmtfile2.xfr";
	String DOWNLOAD_REMOTE_FILE_NAME = "xmtfile2.xfr";
	int UPLOAD_FILE_FIELD_LEN[] = { 20, 10, 10, 10, 40, 20, 1, 20, 20, 20, 20,
			20, 20, 20, 20, 4, 15, 15, 1, 10 };
	int DOWNLOAD_FILE_FIELD_LEN[] = { 20, 10, 10, 10, 40, 20, 1, 20, 20, 20,
			20, 20, 20, 20, 20, 4, 3, 1, 15, 1, 15, 1, 10, 8, 10, 8, 3, 12, 3,
			10, 8, 3, 20, 3, 10, 1, 30, 10, 8, 2, 12, 3, 6, 1, 1, 2, 2, 2, 9,
			9, 9, 9, 9, 1, 8, 20, 1, 12, 10, 10, 8, 3, 10, 8, 3, 10, 8, 3, 10,
			8, 3, 10, 8, 3, 10, 8, 3 };
}
