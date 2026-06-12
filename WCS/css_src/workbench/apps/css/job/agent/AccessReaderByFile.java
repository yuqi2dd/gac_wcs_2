package workbench.apps.css.job.agent;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.HashMap;
import java.util.regex.Pattern;

public class AccessReaderByFile implements AccessReader {

	private String userName = null, password = null, ipAddress = null, dbPort = null, dbName = null;

	final private String USERNAME = "username", PASSWORD = "password", ADDRESS = "ipaddress", PORT = "dbport", DBNAME = "dbname";

	private String filePath = "wcs_batch_cfg.properties";

	final String regex = ".*=.*", split = "=";

	public AccessReaderByFile() {
		super();
	}

	private HashMap getValueMap(String filePath) {
		BufferedReader reader = null;
		try {
			HashMap valueMap = new HashMap();
			reader = new BufferedReader(new FileReader(filePath));
			String line = null;
			while ((line = reader.readLine()) != null) {
				line = line.trim().replaceAll(" ", "");
				if (!Pattern.matches(regex, line)) continue;
				String key = line.substring(0, line.indexOf(split));
				String value = line.substring(line.indexOf(split) + split.length());
				valueMap.put(key.toLowerCase(), value);
			}
			return valueMap;
		} catch (Exception e) {
			throw new RuntimeException(e);
		} finally {
			try {
				if (reader != null)
					reader.close();
			} catch (Exception e) {
				throw new RuntimeException(e);
			}
		}
	}

	private void initialize() {
		if (!new File(filePath).isFile())
			throw new RuntimeException("ÅäÖÃÎÄ¼þ¶ªÊ§!" + filePath);
		HashMap valueMap = this.getValueMap(filePath);
		this.userName = (String) valueMap.get(USERNAME);
		this.password = (String) valueMap.get(PASSWORD);
		this.ipAddress = (String) valueMap.get(ADDRESS);
		this.dbPort = (String) valueMap.get(PORT);
		this.dbName = (String) valueMap.get(DBNAME);
	}

	public String getUserName() {
		return this.userName;
	}

	public String getPassword() {
		return this.password;
	}

	public String getIpAddress() {
		return this.ipAddress;
	}

	public String getDbPort() {
		return this.dbPort;
	}

	public String getDbName() {
		return this.dbName;
	}

	public void setFilePath(String filePath) {
		this.filePath = filePath;
	}

}
