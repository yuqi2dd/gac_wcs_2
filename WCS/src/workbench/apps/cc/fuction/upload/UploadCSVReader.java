package workbench.apps.cc.fuction.upload;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

 
	/**
	 * 用于上传文件时读CSV文件
	 * 若被读取CSV文件超过或等于两行则只读第二行
	 * 否则若被读取文件为一行则读第一行.
 * 
 * @author SongChaoqun
 * @since 27/11/08
	 */

public class UploadCSVReader {
	private File file;
	private char separator;//按separator分割字符串
	private BufferedReader reader;
	private int rowNum;//行数
	private int s;
	private String row;//CSV文件中的整行(读CSV时是整行读取的)
	List cellList;
	public UploadCSVReader(File file,char separator){
		this.file=file;
		this.separator=separator;
	}
	//按传过来的参数separator读CSV行中的数据
	public String[] readLine() throws IOException{
		try {
			reader=new BufferedReader(new FileReader(file));
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		}
		String rowValue=null;
		while((row=reader.readLine())!=null){
			//读第二行
			rowValue=row;
			if(rowNum==1){
				String cell;
				cellList=new ArrayList();
				char[] rowChar=row.toCharArray();
				for(int i=0;i<rowChar.length;i++){
					if(rowChar[i]==separator){
						cell=row.substring(s, i);
						cellList.add(cell);
						s=i+1;
					}
				}
				cell=row.substring(s,rowChar.length);
				cellList.add(cell);
			}
			rowNum++;
		}
		if(rowNum==0){
			return null;
		}
		if(rowNum==1){
			String cell;
			cellList=new ArrayList();
			char[] rowChar=rowValue.toCharArray();
			for(int i=0;i<rowChar.length;i++){
				if(rowChar[i]==separator){
					cell=rowValue.substring(s, i);
					cellList.add(cell);
					s=i+1;
				}
			}
			cell=rowValue.substring(s,rowChar.length);
			cellList.add(cell);
		}
		String[] cellValue;
		cellValue=(String[]) cellList.toArray(new String[0]);
		return cellValue;
	}
	public void close(){
 		try {
			if (reader != null)
				reader.close();
		} catch (IOException e) {
			e.printStackTrace();
		}
 	}
}
