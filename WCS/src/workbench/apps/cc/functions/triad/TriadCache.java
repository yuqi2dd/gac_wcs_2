package workbench.apps.cc.functions.triad;

import java.io.File;
import java.io.IOException;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import org.springframework.util.Assert;

import workbench.apps.cc.entity.constants.CCaseConstants;
import workbench.apps.cc.functions.conversion.one.ConversionHandler;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.utils.DateUtils;
import workbench.utils.PropertiesFileUtil;

public class TriadCache implements CCaseConstants {

	private String caseInfoSQL = "SELECT CC.CUSTBANK, CC.CUSTNBR, CS.CUST_ENTITY_ID, CS.CASE_ID, CASE WHEN TRD.CASE_ID IS NULL THEN 'N' ELSE 'Y' END AS DB_FLAG FROM CM_CASE_SUM CS LEFT JOIN CM_TRIAD_RECORD TRD ON CS.CASE_ID = TRD.CASE_ID, CM_CUSTOMER CC WHERE CS.CUST_ENTITY_ID = CC.CUST_ENTITY_ID";

	private String acctInfoSQL = "SELECT ACCTNBR, ACCT_ENTITY_ID FROM CM_ACCOUNT ORDER BY ACCT_ENTITY_ID";

	private HashMap<String, String> acctInfoMap;

	private HashMap<String, String> caseInfoMap;

	private final String propName = "Interface.properties";

	private String localDirPath;
	private String statusFileName;
	private String dataFileName;
	private int dataCols;

	private boolean isFtpMode = false;
	private String ipAddress;
	private int port;
	private String user;
	private String password;
	private String remoteDirPath;

	public TriadCache() {

		this.caseInfoMap = new HashMap<String, String>();

		this.acctInfoMap = new HashMap<String, String>();

		Properties props = PropertiesFileUtil.loadProperties(this.propName, 5);

		this.localDirPath = props.getProperty("TriadLocalPath");
		this.statusFileName = props.getProperty("TriadStatusFile");
		this.dataFileName = props.getProperty("TriadDataFile");
		this.dataCols = Integer.parseInt(props.getProperty("TriadDataCols"));

		String ftpModeValue = props.getProperty("TriadFtpMode");
		if (ftpModeValue != null)
			this.isFtpMode = Boolean.parseBoolean(ftpModeValue);

		if (this.isFtpMode) {
			this.ipAddress = props.getProperty("TriadFtpIpAddress");
			this.port = Integer.parseInt(props.getProperty("TriadFtpPort"));
			this.user = props.getProperty("TriadFtpUser");
			this.password = props.getProperty("TriadFtpPassword");
			this.remoteDirPath = props.getProperty("TriadRemotePath");
		}
	}

	@SuppressWarnings("unchecked")
	public void init() {
		
		List caseInfoList = JdbcTemplateEx.getInstance().find(new SQL(caseInfoSQL));

		for (Iterator iter = caseInfoList.iterator(); iter.hasNext();) {
			Map array = (Map) iter.next();
			String custbank = String.valueOf(array.get("CUSTBANK"));
			String custnbr = String.valueOf(array.get("CUSTNBR"));
			String custId = String.valueOf(array.get("CUST_ENTITY_ID"));
			String caseId = String.valueOf(array.get("CASE_ID"));
			String dbFlag = String.valueOf(array.get("DB_FLAG"));
			String key = this.generateKey(custbank, custnbr);
			String value = this.generateValue(custId, caseId, dbFlag);
			this.caseInfoMap.put(key, value);
		}

		caseInfoList.clear();
		
		List acctInfoList = JdbcTemplateEx.getInstance().find(new SQL(this.acctInfoSQL));

		for (Iterator iter = acctInfoList.iterator(); iter.hasNext();) {
			Map array = (Map) iter.next();
			String acctnbr = String.valueOf(array.get("ACCTNBR"));
			String acctId = String.valueOf(array.get("ACCT_ENTITY_ID"));
			this.acctInfoMap.put(acctnbr.trim(), acctId);
		}

		acctInfoList.clear();
	}

	public void clear() {
		this.caseInfoMap.clear();
		this.acctInfoMap.clear();
	}

	/**
	 * @return String[0] CustEntityId; String[1] CaseId; String[2] DBFLAG;
	 */
	public String[] getCaseInfo(String custbank, String custnbr) {
		String key = this.generateKey(custbank, custnbr);
		String value = this.caseInfoMap.get(key);
		return value == null ? null : value.split(";");
	}

	public synchronized void addRecord(String custbank, String custnbr) {

		String[] array = null;

		String message = "Case Not Found! CustNbr=" + custnbr;
		Assert.notNull(array = this.getCaseInfo(custbank, custnbr), message);

		String dbFlag = array[2];
		Assert.isTrue(!"U".equals(dbFlag), "Record Duplicate! " + custnbr);

		String custId = array[0];
		String caseId = array[1];

		String key = this.generateKey(custbank, custnbr);
		String value = this.generateValue(custId, caseId, "U");

		this.caseInfoMap.put(key, value);

	}

	public String getAcctEntityId(String acctnbr) {
		return this.acctInfoMap.get(acctnbr.trim());
	}

	private String generateKey(String custbank, String custnbr) {
		return custnbr.trim();
	}

	private String generateValue(String custId, String caseId, String dbFlag) {
		return custId + ";" + caseId + ";" + dbFlag;
	}

	public String getStatusFilePath() throws IOException {
		String filePath = localDirPath + File.separator + statusFileName;
		Calendar calendar = Calendar.getInstance();
		Date busnDate = DateUtils.getBusinessDate(CASE_TYPE_COLLECTION_CASE);
		calendar.setTime(busnDate);
		calendar.add(Calendar.DATE, -2);
		return ConversionHandler.getFullPath(filePath, false, true, calendar.getTime());
	}

	public String getDataFilePath() throws IOException {
		String filePath = localDirPath + File.separator + dataFileName;
		Calendar calendar = Calendar.getInstance();
		Date busnDate = DateUtils.getBusinessDate(CASE_TYPE_COLLECTION_CASE);
		calendar.setTime(busnDate);
		calendar.add(Calendar.DATE, -2);
		return ConversionHandler.getFullPath(filePath, false, true, calendar.getTime());
	}

	public boolean isFtpMode() {
		return isFtpMode;
	}

	public String getStatusFileName() {
		return statusFileName;
	}

	public String getDataFileName() {
		return dataFileName;
	}

	public int getDataCols() {
		return dataCols;
	}

	public String getIpAddress() {
		return ipAddress;
	}

	public int getPort() {
		return port;
	}

	public String getUser() {
		return user;
	}

	public String getPassword() {
		return password;
	}

	public String getRemoteDirPath() {
		return remoteDirPath;
	}

}
