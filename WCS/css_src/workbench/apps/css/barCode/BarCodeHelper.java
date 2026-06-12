package workbench.apps.css.barCode;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import org.krysalis.barcode4j.impl.code39.Code39Bean;
import org.krysalis.barcode4j.output.bitmap.BitmapCanvasProvider;
import org.krysalis.barcode4j.tools.UnitConv;
import org.springframework.core.io.FileSystemResource;

public class BarCodeHelper {
	
//	public static InputStream generateBarCodePic(String message,String fileName) throws IOException{
	public static void generateBarCodePic(String message,String fileName) throws IOException{
		 Code39Bean bean = new Code39Bean();
         
         final int dpi = 150;         
         //Configure the barcode generator
         bean.setModuleWidth(UnitConv.in2mm(1.0f / dpi)); //makes the narrow bar 
                                                          //width exactly one pixel
         bean.setWideFactor(3);
         bean.doQuietZone(false);         
         //Open output file
         File outputFile = new File(fileName);
         OutputStream out = new FileOutputStream(outputFile);
         try {
             //Set up the canvas provider for monochrome JPEG output 
             BitmapCanvasProvider canvas = new BitmapCanvasProvider(
                     out, "image/jpeg", dpi, BufferedImage.TYPE_BYTE_BINARY, false, 0);
         
             //Generate the barcode
             bean.generateBarcode(canvas, message);         
             //Signal end of generation
             canvas.finish();
         } finally {
             out.close();
         }
	}

}
