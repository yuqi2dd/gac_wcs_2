package workbench.utils;

import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;

/**
 * ExcelExportUtils使用示例
 * <p>
 * 展示如何使用ExcelExportUtils工具类进行Excel导出
 *
 * @author System Generated
 */
public class ExcelExportExample {

    /**
     * 最简使用示例（自动生成表头和列映射）
     */
    public static void simplestExample() {
        // 准备测试数据
        List<Map<String, Object>> dataList = new ArrayList<Map<String, Object>>();

        Map<String, Object> row1 = new HashMap<String, Object>();
        row1.put("USER_NAME", "张三");
        row1.put("USER_AGE", 25);
        row1.put("MONTHLY_SALARY", 5000.50);
        row1.put("JOIN_DATE", new Date());
        dataList.add(row1);

        Map<String, Object> row2 = new HashMap<String, Object>();
        row2.put("USER_NAME", "李四");
        row2.put("USER_AGE", 30);
        row2.put("MONTHLY_SALARY", 8000.00);
        row2.put("JOIN_DATE", new Date());
        dataList.add(row2);

        // 最简单的用法：只需指定工作表名称和数据，表头自动生成
        HSSFWorkbook wb = ExcelExportUtils.createWorkbook("员工信息", null, dataList, null, null);

        // 导出到文件
        try {
            FileOutputStream fos = new FileOutputStream("simplest_example.xls");
            ExcelExportUtils.exportToStream(wb, fos);
            fos.close();
            System.out.println("最简示例导出成功：simplest_example.xls");
            System.out.println("自动生成的表头：User name, User age, Monthly salary, Join date");
        } catch (IOException e) {
            System.err.println("导出失败：" + e.getMessage());
        }
    }

    /**
     * 多表单（多Sheet）导出示例
     */
    public static void multiSheetExample() {
        // Sheet1: 员工信息
        List<Map<String, Object>> empList = new ArrayList<Map<String, Object>>();
        Map<String, Object> emp1 = new HashMap<String, Object>();
        emp1.put("EMP_ID", "E001");
        emp1.put("EMP_NAME", "张三");
        emp1.put("DEPT", "技术部");
        emp1.put("AGE", 28);
        empList.add(emp1);

        Map<String, Object> emp2 = new HashMap<String, Object>();
        emp2.put("EMP_ID", "E002");
        emp2.put("EMP_NAME", "李四");
        emp2.put("DEPT", "市场部");
        emp2.put("AGE", 32);
        empList.add(emp2);

        String[] empHeaders = {"员工编号", "姓名", "部门", "年龄"};
        String[] empColumns = {"EMP_ID", "EMP_NAME", "DEPT", "AGE"};

        // Sheet2: 部门信息
        List<Map<String, Object>> deptList = new ArrayList<Map<String, Object>>();
        Map<String, Object> dept1 = new HashMap<String, Object>();
        dept1.put("DEPT_ID", "D01");
        dept1.put("DEPT_NAME", "技术部");
        dept1.put("MANAGER", "王五");
        deptList.add(dept1);

        Map<String, Object> dept2 = new HashMap<String, Object>();
        dept2.put("DEPT_ID", "D02");
        dept2.put("DEPT_NAME", "市场部");
        dept2.put("MANAGER", "赵六");
        deptList.add(dept2);

        String[] deptHeaders = {"部门编号", "部门名称", "负责人"};
        String[] deptColumns = {"DEPT_ID", "DEPT_NAME", "MANAGER"};

        // 创建工作簿并添加多个Sheet
        HSSFWorkbook wb = new HSSFWorkbook();
        ExcelExportUtils.addSheetToWorkbook(wb, "员工信息", empHeaders, empList, empColumns, null);
        ExcelExportUtils.addSheetToWorkbook(wb, "部门信息", deptHeaders, deptList, deptColumns, null);

        // 导出到文件
        try {
            FileOutputStream fos = new FileOutputStream("multi_sheet_example.xls");
            ExcelExportUtils.exportToStream(wb, fos);
            fos.close();
            System.out.println("多表单示例导出成功：multi_sheet_example.xls");
        } catch (IOException e) {
            System.err.println("导出失败：" + e.getMessage());
        }
    }

    /**
     * 基本使用示例（指定表头，自动生成列映射）
     */
    public static void basicExample() {
        // 准备测试数据
        List<Map<String, Object>> dataList = new ArrayList<Map<String, Object>>();

        Map<String, Object> row1 = new HashMap<String, Object>();
        row1.put("NAME", "张三");
        row1.put("AGE", 25);
        row1.put("SALARY", 5000.50);
        row1.put("CREATE_DATE", new Date());
        row1.put("STATUS", "A");
        dataList.add(row1);

        Map<String, Object> row2 = new HashMap<String, Object>();
        row2.put("NAME", "李四");
        row2.put("AGE", 30);
        row2.put("SALARY", 8000.00);
        row2.put("CREATE_DATE", new Date());
        row2.put("STATUS", "I");
        dataList.add(row2);

        // 只指定表头，列映射自动生成
        String[] headers = {"姓名", "年龄", "薪资", "创建日期", "状态"};

        // 创建工作簿（自动生成列映射）
        HSSFWorkbook wb = ExcelExportUtils.createWorkbook("员工信息", headers, dataList, null, null);

        // 导出到文件
        try {
            FileOutputStream fos = new FileOutputStream("basic_example.xls");
            ExcelExportUtils.exportToStream(wb, fos);
            fos.close();
            System.out.println("基本示例导出成功：basic_example.xls");
        } catch (IOException e) {
            System.err.println("导出失败：" + e.getMessage());
        }
    }

    /**
     * 高级使用示例（带数据转换）
     */
    public static void advancedExample() {
        // 准备测试数据
        List<Map<String, Object>> dataList = new ArrayList<Map<String, Object>>();

        Map<String, Object> row1 = new HashMap<String, Object>();
        row1.put("NAME", "王五");
        row1.put("BIRTH_DATE", new Date(System.currentTimeMillis() - 365L * 24 * 60 * 60 * 1000 * 25)); // 25年前
        row1.put("GENDER", "M");
        row1.put("DEPT_CODE", "IT");
        row1.put("JOIN_TIME", new Date());
        dataList.add(row1);

        Map<String, Object> row2 = new HashMap<String, Object>();
        row2.put("NAME", "赵六");
        row2.put("BIRTH_DATE", new Date(System.currentTimeMillis() - 365L * 24 * 60 * 60 * 1000 * 28)); // 28年前
        row2.put("GENDER", "F");
        row2.put("DEPT_CODE", "HR");
        row2.put("JOIN_TIME", new Date());
        dataList.add(row2);

        // 定义表头
        String[] headers = {"姓名", "出生日期", "性别", "部门", "入职时间"};

        // 定义列映射
        String[] columnMappings = {"NAME", "BIRTH_DATE", "GENDER", "DEPT_CODE", "JOIN_TIME"};

        // 创建数据转换器
        ExcelExportUtils.SimpleDataConverter converter = new ExcelExportUtils.SimpleDataConverter();

        // 设置日期格式映射
        Map<String, String> dateFormatMap = new HashMap<String, String>();
        dateFormatMap.put("BIRTH_DATE", "yyyy-MM-dd");  // 出生日期只显示日期
        dateFormatMap.put("JOIN_TIME", "yyyy-MM-dd HH:mm:ss");  // 入职时间显示完整时间
        converter.setDateFormatMap(dateFormatMap);

        // 设置枚举映射
        Map<String, Map<String, String>> enumMappings = new HashMap<String, Map<String, String>>();

        // 性别映射
        Map<String, String> genderMap = new HashMap<String, String>();
        genderMap.put("M", "男");
        genderMap.put("F", "女");
        enumMappings.put("GENDER", genderMap);

        // 部门映射
        Map<String, String> deptMap = new HashMap<String, String>();
        deptMap.put("IT", "信息技术部");
        deptMap.put("HR", "人力资源部");
        deptMap.put("FIN", "财务部");
        enumMappings.put("DEPT_CODE", deptMap);

        converter.setEnumMappings(enumMappings);

        // 创建带转换器的工作簿
        HSSFWorkbook wb = ExcelExportUtils.createWorkbook("员工详情", headers, dataList, columnMappings, converter);

        // 导出到文件
        try {
            FileOutputStream fos = new FileOutputStream("advanced_example.xls");
            ExcelExportUtils.exportToStream(wb, fos);
            fos.close();
            System.out.println("高级示例导出成功：advanced_example.xls");
        } catch (IOException e) {
            System.err.println("导出失败：" + e.getMessage());
        }
    }

    /**
     * 自定义数据转换器示例
     */
    public static void customConverterExample() {
        // 准备测试数据
        List<Map<String, Object>> dataList = new ArrayList<Map<String, Object>>();

        Map<String, Object> row1 = new HashMap<String, Object>();
        row1.put("PRODUCT_NAME", "笔记本电脑");
        row1.put("PRICE", 5999.99);
        row1.put("QUANTITY", 10);
        dataList.add(row1);

        // 定义表头
        String[] headers = {"产品名称", "单价", "数量", "总价"};

        // 定义列映射
        String[] columnMappings = {"PRODUCT_NAME", "PRICE", "QUANTITY", "TOTAL_AMOUNT"};

        // 创建自定义转换器
        ExcelExportUtils.DataConverter customConverter = new ExcelExportUtils.DataConverter() {
            @Override
            public Object convert(String columnName, Object originalValue) {
                if ("TOTAL_AMOUNT".equals(columnName)) {
                    // 计算总价（这是一个虚拟字段，在数据库中不存在）
                    return "计算字段：需要在实际使用中根据PRICE和QUANTITY计算";
                } else if ("PRICE".equals(columnName) && originalValue instanceof Number) {
                    // 格式化价格
                    return "?" + String.format("%.2f", ((Number) originalValue).doubleValue());
                }
                return originalValue;
            }
        };

        // 创建工作簿
        HSSFWorkbook wb = ExcelExportUtils.createWorkbook("产品信息", headers, dataList, columnMappings, customConverter);

        // 导出到文件
        try {
            FileOutputStream fos = new FileOutputStream("custom_converter_example.xls");
            ExcelExportUtils.exportToStream(wb, fos);
            fos.close();
            System.out.println("自定义转换器示例导出成功：custom_converter_example.xls");
        } catch (IOException e) {
            System.err.println("导出失败：" + e.getMessage());
        }
    }

    /**
     * 运行所有示例
     */
    public static void main(String[] args) {
        System.out.println("=== ExcelExportUtils 使用示例 ===");

        simplestExample();
        basicExample();
        advancedExample();
        customConverterExample();
        multiSheetExample();

        System.out.println("=== 所有示例运行完成 ===");
        System.out.println("\n=== 重载方法体系说明 ===");
        System.out.println("1. 最简版本：createWorkbook(sheetName, dataList) - 表头和列映射自动生成");
        System.out.println("2. 指定表头：createWorkbook(sheetName, headers, dataList) - 列映射自动生成");
        System.out.println("3. 完整配置：createWorkbook(sheetName, headers, dataList, columnMappings)");
        System.out.println("4. 带转换器：createWorkbook(sheetName, headers, dataList, columnMappings, converter)");
        System.out.println("5. 多Sheet导出：multiSheetExample() - 一个Excel文件包含多个Sheet");
    }
}
