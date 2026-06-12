package workbench.functions.report.printer;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import net.sf.jasperreports.engine.JRDataSource;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JRField;
import workbench.functions.report.ReportDetail;

/**
 * JRDataSource的实现
 *
 */
public class JRDataSourceImpl implements JRDataSource {
    // 数据明细头
    private List meta;

    // 当前数据行
    private List line;

    // 数据明细
    private List lines;
    
   //行记录类型
   
    private boolean isArrayType=false;
    
    // 游标
    private Iterator index;

    /**
     * 创建 JRDataSource 数据源对象
     */
    public JRDataSourceImpl(ReportDetail detail) {
        this.meta = detail.getMeta();
        this.lines = detail.getLines();
        this.index = this.lines.iterator();
    }
    
    public JRDataSourceImpl(List datalist)
    {
    	this.meta=new ArrayList(1);
    	meta.add("c1");
    	this.lines = datalist;
    	this.index = this.lines.iterator();
    }
    public JRDataSourceImpl(List datalist,Map titleMap)
    {
    	if(titleMap!=null)
    	  this.meta=new ArrayList(titleMap.keySet());
    	this.lines = datalist;
    	this.index = this.lines.iterator();
    }
    public JRDataSourceImpl(List datalist,boolean isArrayType)
    {
        this.isArrayType=isArrayType;
        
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
        	Object obj=this.index.next();
        	if(obj instanceof List)
        	{
        		this.line=(List)obj;
        	}
        	else if(obj instanceof String[])
        	{
                this.line=Arrays.asList((String[])obj);
        	}
        		
            //this.line = (List) this.index.next();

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
        final String name = field.getName();
        final int i = this.meta.indexOf(name);

        if (i == -1) {
        	return null;
//            throw new JRException(
//                "Can't find the field name in the datasource." +
//                " [FieldName = " + name + " ] ");
        }

        return this.line.get(i);
    }
}
