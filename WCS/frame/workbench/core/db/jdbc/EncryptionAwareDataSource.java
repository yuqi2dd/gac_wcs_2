package workbench.core.db.jdbc;
import java.io.File;
import java.util.Properties;

import org.apache.commons.dbcp.BasicDataSource;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import workbench.utils.PropertiesFileUtil;

import com.citiccard.base.security.*;
public class EncryptionAwareDataSource extends BasicDataSource {
	@Override
    public synchronized void setPassword(String password) {     
		//解密后重新set密码
		String pwd="";
		File file = new File(password);
		if(file.exists())
		{
			Properties ptest = PropertiesFileUtil.loadProperties(file.getAbsolutePath(), 1);

			pwd = ptest.getProperty("password");
			String key = ptest.getProperty("key");
    	
			//解密
			pwd = ConfigPasswd.decryptPassword(pwd,key);
			
		}
		else
		{
			pwd = password;
		}
		super.setPassword(pwd);
      
    }
}
