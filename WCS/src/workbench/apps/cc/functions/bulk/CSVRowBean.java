package workbench.apps.cc.functions.bulk;

import java.util.Map;

public class CSVRowBean {

    private String[] values;
    private Map keyMapping;

    public CSVRowBean() {
        super();
    }

    public void setKeyMapping(Map keyMapping) {
        this.keyMapping = keyMapping;
    }

    public String[] getValues() {
        return values;
    }
    
    public String getValue(String key)
    {
        try
        {
            int index = Integer.parseInt((String) keyMapping.get(key));
            return values[index];
        }
        catch (Exception exception)
        {
            return "";
        }
    }

    public void setValues(String[] values) {
        this.values = values;
    }

}
