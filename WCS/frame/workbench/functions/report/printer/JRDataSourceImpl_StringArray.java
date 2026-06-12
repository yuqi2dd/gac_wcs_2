package workbench.functions.report.printer;

import java.util.Iterator;
import java.util.List;

import net.sf.jasperreports.engine.JRDataSource;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JRField;
import workbench.functions.report.ReportDetail;



/**
 * JRDataSource的实现
 *
 */
public class JRDataSourceImpl_StringArray implements JRDataSource {
    // 数据明细头
    private List meta;

    // 当前数据行
    private String[] line;

    // 数据明细
    private List lines;

    // 游标
    private Iterator index;
    
   

    /**
     * 创建 JRDataSource 数据源对象
     */
    public JRDataSourceImpl_StringArray(ReportDetail detail) {
        this.meta = detail.getMeta();
        this.lines = detail.getLines();
        this.index = this.lines.iterator();
    }
    public JRDataSourceImpl_StringArray(List datalist)
    {
    	this.lines = datalist;
    	this.index = this.lines.iterator();
    }

    /**
     * 存在下一条记录？
     *
     * 如果存在的话，则将游标移至下一条记录。
     *
     * @return 是/否
     *
     * @throws JRException
     */
    public boolean next() throws JRException {
    	
        if (this.index.hasNext()) {
            {
            	this.line = (String[]) this.index.next();
            }

            return true;
        }

        return false;
    }

    /**
     * 获取当前数据行的某数据列的值
     *
     * @param field 数据列
     *
     * @return 当前数据行指定数据列的值
     *
     * @throws JRException 如果指定的列名没有找到
     */
    public Object getFieldValue(JRField field) throws JRException {
    	return  StringArrayToString(this.line);
    	/*
    		
        final String name = field.getName();
        if(this.meta==null)
        	return null;
        final int i = this.meta.indexOf(name);

        if (i == -1) {
        	return null;
//            throw new JRException(
//                "Can't find the field name in the datasource." +
//                " [FieldName = " + name + " ] ");
        }

        return this.line[i];*/
    }
   public String StringArrayToString(String[] strArr)
   {
	   if(strArr==null)   
	       return null;
	   int len=strArr.length;
	   String result=null;
	   if(len>=1)
		   result=strArr[0];
	   else
		   return " ";
	   for(int i=1;i<len;i++)
		   result=result+" "+strArr[i];
	   return result;
	   
   }
}
