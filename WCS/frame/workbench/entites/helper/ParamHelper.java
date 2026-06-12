package workbench.entites.helper;

public class ParamHelper implements java.io.Serializable {
	private static final long serialVersionUID = 1L;
    private String paraName;
    private Object paraValue;
    private int tableIndex;
    private String extra;


    private String sign ;
    public ParamHelper() {
    }
    public ParamHelper(String paraName,Object paraValue)
    {
        this.paraName= paraName;
        this.paraValue= paraValue;

        this.sign = "=";
        this.extra = "and";
    }
    public ParamHelper(String paraName,Object paraValue,int tableIndex)
    {
        this.paraName= paraName;
        this.paraValue= paraValue;

        this.sign = "=";
        this.extra="and";
        this.tableIndex = tableIndex;
    }
    public ParamHelper(String paraName,Object paraValue,String sign)
    {
        this.paraName= paraName;
        this.paraValue= paraValue;
        this.sign=sign;
        this.extra = "and";
    }
    public ParamHelper(String paraName,Object paraValue,String sign,String extra)
    {
        this.paraName= paraName;
        this.paraValue= paraValue;
        this.sign=sign;
        this.extra = extra;
    }
    public ParamHelper(String paraName,Object paraValue,String sign,int tableIndex)
    {
        this.paraName= paraName;
        this.paraValue= paraValue;
        this.sign=sign;
        this.tableIndex=tableIndex;
    }


    public void setParaName(String paraName) {
        this.paraName = paraName;
    }

    public void setParaValue(Object paraValue) {
        this.paraValue = paraValue;
    }

    public void setSign(String sign) {
        this.sign = sign;
    }


    public String getParaName() {
        return paraName;
    }

    public Object getParaValue() {
        return paraValue;
    }



    public String getSign() {
        return sign;
    }

    public String toString()
    {
        return "ParamName is :" + getParaName() +
                "\nParamValue is:" + this.getParaValue()
               ;
    }
	/**
	 * @return 返回 tableIndex�?
	 */
	public int getTableIndex() {
		return tableIndex;
	}
	/**
	 * @param tableIndex 要设置的 tableIndex�?
	 */
	public void setTableIndex(int tableIndex) {
		this.tableIndex = tableIndex;
	}
	/**
	 * @return 返回 extra�?
	 */
	public String getExtra() {
		return extra;
	}
	/**
	 * @param extra 要设置的 extra�?
	 */
	public void setExtra(String extra) {
		this.extra = extra;
	}
}