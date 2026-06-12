package workbench.utils;

import java.io.IOException;
import java.io.InputStream;

import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.xmlbeans.XmlException;
import org.apache.xmlbeans.XmlToken;
import org.openxmlformats.schemas.drawingml.x2006.main.CTNonVisualDrawingProps;
import org.openxmlformats.schemas.drawingml.x2006.main.CTPositiveSize2D;
import org.openxmlformats.schemas.drawingml.x2006.wordprocessingDrawing.CTInline;


public class XWPFDocumentEX extends XWPFDocument {
	public XWPFDocumentEX(InputStream inputStream) throws IOException {
		// TODO Auto-generated constructor stub
		super(inputStream);
	}
	
	/*public void rewritePictureData(String relationId,InputStream pictureData) throws IOException {
		XWPFPictureData picData=(XWPFPictureData) getRelationById(relationId);
		byte[] data=IOUtils.toByteArray(pictureData);
		
		XWPFPictureData newPicData=new XWPFPictureData(picData.getPackagePart(), picData.getPackageRelationship());
		ZipPackagePart packagePart= (ZipPackagePart) picData.getPackagePart();
		newPicData.getPackagePart().getOutputStream().write(data);
		newPicData.getPackagePart().getOutputStream().flush();
		newPicData.getPackagePart().getOutputStream().close();
		newPicData.getPackagePart().getInputStream().reset();
		List<XWPFPictureData> list = packagePictures.get(newPicData.getChecksum());
        if (list == null) {
            list = new ArrayList<XWPFPictureData>(1);
            packagePictures.put(newPicData.getChecksum(), list);
        }
        if (!list.contains(newPicData))
        {
            list.add(newPicData);
        }
	}*/
	
	public void createPicture(int id, int width, int height, XWPFParagraph paragraph) {    
		final int EMU = 9525;     
		width *= EMU;       
		height *= EMU;  
		String blipId = getAllPictures().get(id).getPackageRelationship().getId();
		CTInline inline = paragraph.createRun().getCTR()
		.addNewDrawing().addNewInline(); 
		String picXml = "" 
			+ "<a:graphic xmlns:a=\"http://schemas.openxmlformats.org/drawingml/2006/main\">" 
			+ "   <a:graphicData uri=\"http://schemas.openxmlformats.org/drawingml/2006/picture\">"
			+ "      <pic:pic xmlns:pic=\"http://schemas.openxmlformats.org/drawingml/2006/picture\">" 
			+ "         <pic:nvPicPr>" + "            <pic:cNvPr id=\"" 
			+ id  + "\" name=\"Generated\"/>"      
			+ "            <pic:cNvPicPr/>"  
			+ "         </pic:nvPicPr>" 
			+ "         <pic:blipFill>" 
			+ "            <a:blip r:embed=\""  
			+ blipId 
			+ "\" xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\"/>" 
			+ "            <a:stretch>" 
			+ "               <a:fillRect/>"  
			+ "            </a:stretch>"  
			+ "         </pic:blipFill>" 
			+ "         <pic:spPr>" 
			+ "            <a:xfrm>" 
			+ "               <a:off x=\"0\" y=\"0\"/>" 
			+ "               <a:ext cx=\""  
			+ width 
			+ "\" cy=\""  
			+ height  + "\"/>"
			+ "            </a:xfrm>" 
			+ "            <a:prstGeom prst=\"rect\">" 
			+ "               <a:avLst/>" 
			+ "            </a:prstGeom>"  
			+ "         </pic:spPr>" 
			+ "      </pic:pic>"  
			+ "   </a:graphicData>" + "</a:graphic>";  
		// CTGraphicalObjectData graphicData = 
//		System.out.println(picXml);
		inline.addNewGraphic().addNewGraphicData(); 
		XmlToken xmlToken = null; 
		try { 
			xmlToken = XmlToken.Factory.parse(picXml); 
		} catch (XmlException xe) { 
			xe.printStackTrace(); 
		}  
		inline.set(xmlToken);  
		// graphicData.set(xmlToken); 

		inline.setDistT(0); 
		inline.setDistB(0); 
		inline.setDistL(0);  
		inline.setDistR(0);  
		CTPositiveSize2D extent = inline.addNewExtent();  
		extent.setCx(width); 
		extent.setCy(height);   
		CTNonVisualDrawingProps docPr = inline.addNewDocPr(); 
		docPr.setId(id); 
		docPr.setName("Picture" + id); 
		docPr.setDescr("BarCode Pictuer"); 
	}   
	
}
