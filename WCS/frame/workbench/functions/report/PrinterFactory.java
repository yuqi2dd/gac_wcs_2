package workbench.functions.report;

import net.sf.jasperreports.view.JasperViewer;
import workbench.functions.report.printer.JRPrinter;

/**
 * 打印器类厂
 *
 * @author $Author: wangtao $
 * @version $Revision: 1.1 $, $Date: 2011/03/04 10:31:02 $
 */
public class PrinterFactory {
    private PrinterFactory() {
    }

    /**
     * 获取 JasperReport 打印器
     *
     * @return JasperReport
     */
    public static JRPrinter getJRPrinter() {
        return JRPrinter.getInstance();
    }
    /**
     * 获取 JasperReport 预览器
     * 
     * @return JasperViewer
     */
    public static JasperViewer getJasperViewer(){
    	return null;
    	
    }
}
