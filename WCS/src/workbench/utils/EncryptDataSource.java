package workbench.utils;

import net.atos.wcs.app.common.utils.AESUtil;
import org.apache.commons.dbcp.BasicDataSource;

import javax.sql.DataSource;

public class EncryptDataSource extends BasicDataSource {


    public synchronized void setPassword(String password) {
        super.setPassword(password);
        try{
            this.password = AESUtil.decrypt(password);
//            this.password = "Atos_4321";
        }catch(Exception e){
            e.printStackTrace();
        }
    }

    public DataSource getDataSouce(){
        return this.dataSource;
    }
}
