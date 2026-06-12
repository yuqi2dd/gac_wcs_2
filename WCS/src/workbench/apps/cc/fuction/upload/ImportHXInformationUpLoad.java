package workbench.apps.cc.fuction.upload;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.io.FileUtils;
import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;

import workbench.apps.cc.functions.agent.services.AgentConstant;
import workbench.apps.cc.functions.hx.HxConstants;
import workbench.core.java.util.WorkbenchConfig;

/**
 * 该类用于检查核销数据上载时候xls文件的内容格式是否符合要求. 检查内容包括
 * 1.文件是否为空
	 *          2.文件第5列(分行号)是否是数字 
	 *          3.文件第5列是否为空
	 *检查步骤:查看该文件第一行是否有内容,无则为空,有则查看该文件有没有第二行,如果有则从第二行开始检查分行号格式直到最后一行
 * 如果第二行为空则从第一行开始检查,直到最后一行 该类用于对上传文件进行存储上传
 * 
 * @author SongChaoqun
 * @since 27/11/08
	 */
public class ImportHXInformationUpLoad implements HxConstants{
	private HttpServletRequest request;
	String temporaryPath;

	public ImportHXInformationUpLoad(HttpServletRequest request) {
		this.request = request;
	}

	public void importHXInformationUpLoad(String path) throws IOException {
		this.temporaryPath=path;
		File file = new File(path);
		System.out.println("file's path=" + file.getPath());
		request.setAttribute("InfoError", "N");
		// String[] cellValue = null;
		// UpLoadBean bean=new UpLoadBean();
		FileInputStream fileStream = null;
		try {
			fileStream = new FileInputStream(file);
		} catch (FileNotFoundException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		HSSFWorkbook workbook = null;
		try{
			workbook = new HSSFWorkbook(fileStream);
		} catch (Exception e) {
			System.out
					.println("it is Message of Exception : " + e.getMessage());
			fileStream.close();
			file.delete();
			request.setAttribute("InfoError", "Y");
			request.setAttribute("infoErrorValue", "上传失败.原因:(上传文件发生异常!)");
			return;
		}
		
		int sheetNum = workbook.getNumberOfSheets();
		System.out.println("sheetNum=" + sheetNum);
		HSSFSheet firstSheet = workbook.getSheetAt(0);
		
		int lastRowNum=firstSheet.getLastRowNum();
		System.out.println("Last row is="+lastRowNum);
		if (lastRowNum == 0) {
			HSSFRow firstRowNum = firstSheet.getRow(0);
			try{
				short isNull=firstRowNum.getFirstCellNum();
				//若该文件为空,row0.getFirstCellNum()会抛空异常
			} catch (NullPointerException e) {
				System.out.println("Null exception!");
				fileStream.close();
				file.delete();
				request.setAttribute("InfoError", "Y");
				request.setAttribute("infoErrorValue", "上传失败.原因:(文件内容非法:空文件!)");
				System.out.println("空文件");
				return;
			}
		}
		// 检查表中的所有行中的第5列：BankID
		HSSFRow secondRow = firstSheet.getRow(1);
		int iValue = 0;
		try{
			secondRow.getFirstCellNum();
			iValue=1;
		} catch (NullPointerException e) {
			iValue=0;
			System.out.println("iValue=0");
		}
		for (int i = iValue; i < lastRowNum + 1; i++) {
			HSSFRow row = firstSheet.getRow(i);
			
			System.out.println("lastRowNum="+lastRowNum);
			System.out.println("now,row="+row.getRowNum());
			HSSFCell cell = row.getCell((short) 4);
			if (cell == null) {
				fileStream.close();
				file.delete();
				request.setAttribute("InfoError", "Y");
				request.setAttribute("infoErrorValue", "上传失败.原因:(文件内容非法:第"
						+ (i + 1) + "行 第5列,分行号不可为空!)");
				System.out.println("cellvalue.length is null");
				return;
			} else {
				System.out.println("it is cell.getCellType()="
						+ cell.getCellType());
				
				int cellType=cell.getCellType();
				if(cellType!=0){
					if(cellType==1){
						String cellString=cell.getStringCellValue().trim();
						System.out.println("it is cell value="
								+ cell.getStringCellValue());
						try{
							Integer cellInt=Integer.decode(cellString);
						} catch (NumberFormatException e) {
							System.out.println("分行号不是数字");
							fileStream.close();
							file.delete();
							request.setAttribute("InfoError", "Y");
							request.setAttribute("infoErrorValue",
									"上传失败.原因:(文件内容非法:第" + (i + 1)
											+ "行 第5列,分行号应为数字!)");
							System.out.println("it is not integer");
							return;
						}
					}
				}
			}
		}
		if(fileStream!=null){
			fileStream.close();
		}
		if("N".equals(request.getAttribute("InfoError"))){
			FileUtils fileUtils=new FileUtils();
			String savePath= WorkbenchConfig.getWorkbenchPath(PATH_HX  + "/" + PATH_CURRENT);
			File saveFile=new File(savePath);
			File temporaryFile=new File(temporaryPath);
			fileUtils.copyFileToDirectory(temporaryFile, saveFile);
			temporaryFile.delete();
		}
		return;
		
	}

}
