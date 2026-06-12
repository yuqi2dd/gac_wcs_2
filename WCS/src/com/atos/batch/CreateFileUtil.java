
package com.atos.batch;

import java.io.File;
import java.io.IOException;
import java.util.Date;

import org.apache.log4j.Logger;

import workbench.utils.DateUtils;

import net.atos.wcs.batch.GacBatchConstants;
public class CreateFileUtil  implements GacBatchConstants {
	private static Logger logger = Logger.getLogger(CreateFileUtil.class);
	
	 //创建文件
    public static boolean createFile(String dirPath,String destFileName) {
    	if(!dirPath.endsWith(File.separator)){
    		dirPath = dirPath + File.separator;
    	}
    	String filePathName=dirPath+destFileName;
        File file = new File(filePathName);
        if(file.exists()) {
            logger.info("创建单个文件" + destFileName + "失败，目标文件已存在！");
            return true;
        }
        if (filePathName.endsWith(File.separator)) {
            logger.info("创建单个文件" + destFileName + "失败，目标文件不能为目录！");
            return false;
        }
       
        //创建目标文件
        try {
            if (file.createNewFile()) {
                logger.info("创建单个文件" + destFileName + "成功！");
                return true;
            } else {
                logger.info("创建单个文件" + destFileName + "失败！");
                return false;
            }
        } catch (IOException e) {
            e.printStackTrace();
            logger.info("创建单个文件" + destFileName + "失败！" + e.getMessage());
            return false;
        }
    }
   
   //创建目录
    public static String createDir(String destDirName) {
    	
    	String dirName=BATCH_FILE_PATH+File.separator+destDirName;
    	if (!dirName.endsWith(File.separator)) {
        	dirName = dirName + File.separator;
        }
        File dir = new File(dirName);
        if (dir.exists()) {
            logger.info("创建目录" + dirName + "失败，目标目录已经存在");
            return dirName;
        }
        
        //创建目录
        if (dir.mkdirs()) {
            logger.info("创建目录" + dirName + "成功！");
            return dirName;
        } else {
            logger.info("创建目录" + dirName + "失败！");
            return "fail";
        }
    }
    //将日期类型数据转变成yyyyMMdd形式字符串
   public static String dateCovertDirString(Date date){
	   String dateStr = DateUtils.format(date, DateUtils.DATE_PATTERN_INTERFACE);
	   return dateStr;
   }
   
   
   
    public static void main(String[] args) {
        //创建目录
    	Date date=new Date();
    	String dirPathName=CreateFileUtil.dateCovertDirString(date);
    	String dirPath=CreateFileUtil.createDir(dirPathName);
    	if(!"fail".equals(dirPath)){
    		boolean fileFlag=CreateFileUtil.createFile(dirPath,"20141211openBatch.running");
    		logger.info(fileFlag);
    	}
        
    }

}