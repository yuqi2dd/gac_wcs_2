package workbench.functions.content.services;


import java.awt.Color;
import java.awt.Graphics;
import java.awt.GraphicsConfiguration;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Date;
import java.util.Iterator;
import java.util.Vector;

import javax.imageio.ImageIO;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import javax.print.Doc;
import javax.print.DocFlavor;
import javax.print.DocPrintJob;
import javax.print.PrintException;
import javax.print.PrintService;
import javax.print.PrintServiceLookup;
import javax.print.ServiceUI;
import javax.print.SimpleDoc;
import javax.print.attribute.HashPrintRequestAttributeSet;
import javax.print.attribute.PrintJobAttributeSet;
import javax.print.attribute.PrintRequestAttributeSet;
import javax.print.attribute.standard.Chromaticity;
import javax.print.attribute.standard.ColorSupported;
import javax.print.attribute.standard.JobHoldUntil;
import javax.print.attribute.standard.MediaPrintableArea;
import javax.print.attribute.standard.PrinterResolution;
import javax.print.event.PrintJobListener;
import javax.print.event.PrintServiceAttributeListener;
import javax.swing.JEditorPane;
import javax.swing.text.View;
import javax.swing.text.html.HTMLEditorKit;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import workbench.core.services.BeanLoader;
 
/**
 * Sets up to easily print HTML documents. It is not necessary to call any of the setter
 * methods as they all have default values, they are provided should you wish to change
 * any of the default values.
*/
public class HTMLPrintService  {
	protected Log logger = LogFactory.getLog(HTMLPrintService.class);
  public static int DEFAULT_DPI = 72;
  public static float DEFAULT_PAGE_WIDTH_INCH = 8.5f;
  public static float DEFAULT_PAGE_HEIGHT_INCH = 11f;
 
  private  static boolean isInit = false; 
  int x = 100;
  int y = 80;
 
  GraphicsConfiguration gc;
  PrintService[] services;
  PrintService defaultService;
  DocFlavor flavor;
  PrintRequestAttributeSet attributes;
  Vector pjlListeners = new Vector();
  Vector pjalListeners = new Vector();
  Vector psalListeners = new Vector();
 
  public HTMLPrintService() {
    gc = null;
    attributes = new HashPrintRequestAttributeSet();
    flavor = null;
    defaultService = PrintServiceLookup.lookupDefaultPrintService();
    services = PrintServiceLookup.lookupPrintServices(flavor, attributes);

    // do something with the supported docflavors
    if(defaultService==null){
    	isInit = false;
    }else{
    	isInit = true;
    	DocFlavor[] df = defaultService.getSupportedDocFlavors();
    	for (int i = 0; i < df.length; i++)
    		logger.info(df[i].getMimeType() + " " + df[i].getRepresentationClassName());
    	
    	
    	// if there is a default service, but no other services
    	if (defaultService != null && (services == null || services.length == 0)) {
    		services = new PrintService[1];
    		services[0] = defaultService;
    	}
    }
  }
  public static HTMLPrintService getInstance(){
  	if(BeanLoader.containsBean(HTMLPrintService.class))
  		return (HTMLPrintService)BeanLoader.getBean(HTMLPrintService.class);
  		return new HTMLPrintService();
  }
  /**
   * Set the GraphicsConfiguration to display the print dialog on.
   *
   * @param gc a GraphicsConfiguration object
  */
  public void setGraphicsConfiguration(GraphicsConfiguration gc) {
    this.gc = gc;
  }
 
  public void setServices(PrintService[] services) {
    this.services = services;
  }
 
  public void setDefaultService(PrintService service) {
    this.defaultService = service;
  }
 
  public void setDocFlavor(DocFlavor flavor) {
    this.flavor = flavor;
  }
 
  public void setPrintRequestAttributes(PrintRequestAttributeSet attributes) {
    this.attributes = attributes;
  }
 
  public static boolean isInit(){
	  return isInit;
  }
  public void setPrintDialogLocation(int x, int y) {
    this.x = x;
    this.y = y;
  }
 
  public void addPrintJobListener(PrintJobListener pjl) {
    pjlListeners.addElement(pjl);
  }
 
  public void removePrintJobListener(PrintJobListener pjl) {
    pjlListeners.removeElement(pjl);
  }
 
  public void addPrintServiceAttributeListener(PrintServiceAttributeListener psal) {
    psalListeners.addElement(psal);
  }
 
  public void removePrintServiceAttributeListener(PrintServiceAttributeListener psal) {
    psalListeners.removeElement(psal);
  }
 
  private boolean printJEditorPane(JEditorPane jep, PrintService ps, PrintRequestAttributeSet jobRequestAttributes) {
    if (ps == null || jep == null) {
      logger.info("printJEditorPane: jep or ps is NULL, aborting...");
      return false;
    }
 
    // get the root view of the preview pane
    View rv = jep.getUI().getRootView(jep);
 
    // get the size of the view (hopefully the total size of the page to be printed
    int x = (int) rv.getPreferredSpan(View.X_AXIS);
    int y = (int) rv.getPreferredSpan(View.Y_AXIS);
 
    // find out if the print has been set to colour mode
    DocPrintJob dpj = ps.createPrintJob();
    PrintJobAttributeSet pjas = dpj.getAttributes();
 
    // get the DPI and printable area of the page. use default values if not available
    // use this to get the maximum number of pixels on the vertical axis
 
    PrinterResolution pr = (PrinterResolution) pjas.get(PrinterResolution.class);
 
    int dpi;
    float pageX, pageY;
    if (pr != null)
      dpi = pr.getFeedResolution(PrinterResolution.DPI);
    else
      dpi = DEFAULT_DPI;
    MediaPrintableArea mpa = (MediaPrintableArea) pjas.get(MediaPrintableArea.class);
    if (mpa != null) {
      pageX = mpa.getX(MediaPrintableArea.INCH);
      pageY = mpa.getX(MediaPrintableArea.INCH);
    } else {
      pageX = DEFAULT_PAGE_WIDTH_INCH;
      pageY = DEFAULT_PAGE_HEIGHT_INCH;
    }
    int pixelsPerPageY = (int) (dpi * pageY);
 
    // mod: Add 'pixelsPerPageX' and 'minY'; used in place of 'x' and 'y', respectively, in the remainder of the method
    int pixelsPerPageX = (int) (dpi * pageX); // mod: needed to correctly scale images with lines pre-wrapped longer than page width
    int minY = Math.max(pixelsPerPageY, y); // mod: needed to print one page documents
    
    // make colour true if the user has selected colour, and the PrintService can support colour
    boolean colour = pjas.containsValue(Chromaticity.COLOR);
    colour = colour & (ps.getAttribute(ColorSupported.class) == ColorSupported.SUPPORTED);
 
    // create a BufferedImage to draw on
    int imgMode;
    if (colour)
      imgMode = BufferedImage.TYPE_3BYTE_BGR;
    else
      imgMode = BufferedImage.TYPE_BYTE_GRAY;
    BufferedImage img = new BufferedImage(pixelsPerPageX, minY, imgMode);
    Graphics myGraphics = img.getGraphics();
    myGraphics.setClip(0, 0, pixelsPerPageX, minY);
    myGraphics.setColor(Color.WHITE);
    myGraphics.fillRect(0, 0, pixelsPerPageX, minY);
 
    // call rootView.paint( myGraphics, rect ) to paint the whole image on myGraphics
    rv.paint(myGraphics, new Rectangle(0, 0, pixelsPerPageX, minY));
    
    try {
      // write the image as a JPEG to the ByteArray so it can be printed 
      Iterator writers = ImageIO.getImageWritersByFormatName("jpeg");
      ImageWriter writer = (ImageWriter) writers.next();
      ByteArrayOutputStream out = new ByteArrayOutputStream();
      ImageOutputStream ios = ImageIO.createImageOutputStream(out);
      writer.setOutput(ios);
 
      // get the number of pages we need to print this image
      int imageHeight = img.getHeight();
 
      // mod: corrected to calculate true number of pages
      int numberOfPages = (int) Math.ceil(minY / (double) pixelsPerPageY);
 
      // print each page
      for (int i = 0; i < numberOfPages; i++) {
        int startY = i * pixelsPerPageY;
 
        // get a subimage which is exactly the size of one page
        BufferedImage subImg = img.getSubimage(0, startY, pixelsPerPageX, Math.max(y - startY, pixelsPerPageY));  // mod: changed to correctly calculate the 'subImg' crop
        writer.write(subImg);
 
        SimpleDoc sd = new SimpleDoc(out.toByteArray(), DocFlavor.BYTE_ARRAY.JPEG, null);
        printDocument(sd, ps, jobRequestAttributes);
 
        // reset the ByteArray so we can start the next page
        out.reset();
      }
    } catch (PrintException e) {
      logger.error("Error printing document:" + e.getMessage(), e);
      return false;
    } catch (IOException e) {
      logger.error("Error creating ImageOutputStream or writing to it:" + e.getMessage(), e);
      return false;
    }
 
    // uncomment this code and comment out the 'try-catch' block above
    // to print to a JFrame instead of to the printer
    /*    JFrame jf = new JFrame();
        PaintableJPanel jp = new PaintableJPanel();
        jp.setImage( img );
        JScrollPane jsp = new JScrollPane( jp );
        jf.getContentPane().add( jsp );
        Insets i = jf.getInsets();
        jf.setBounds( 0, 0, newX, y );
        jf.setDefaultCloseOperation( JFrame.DISPOSE_ON_CLOSE );
        jf.setVisible( true );*/
 
    return true;
  }
 
  /**
   * Print the document to the specified PrintService.
   * This method cannot tell if the printing was successful. You must register
   * a PrintJobListener 
   *
   * @return false if no PrintService is selected in the dialog, true otherwise
  */
  private boolean printDocument(Doc doc, PrintService ps, PrintRequestAttributeSet jobRequestAttributes) throws PrintException {
    if (ps == null)
      return false;
 
    addAllPrintServiceAttributeListeners(ps);
 
    DocPrintJob dpj = ps.createPrintJob();
    addAllPrintJobListeners(dpj);
 
    dpj.print(doc, jobRequestAttributes);
    return true;
  }
 
  public PrintService showPrintDialog() {
    return ServiceUI.printDialog(gc, x, y, services, defaultService, flavor, attributes);
  }
 
  private void addAllPrintServiceAttributeListeners(PrintService ps) {
    // add all listeners that are currently added to this object 
    for (int i = 0; i < psalListeners.size(); i++) {
      PrintServiceAttributeListener p = (PrintServiceAttributeListener) psalListeners.get(i);
      ps.addPrintServiceAttributeListener(p);
    }
  }
 
  private void addAllPrintJobListeners(DocPrintJob dpj) {
    // add all listeners that are currently added to this object 
    for (int i = 0; i < pjlListeners.size(); i++) {
      PrintJobListener p = (PrintJobListener) pjlListeners.get(i);
      dpj.addPrintJobListener(p);
    }
  }
 
  public boolean printHTMLFile(String filename) {
    try {
        JEditorPane editorPane = new JEditorPane();
        editorPane.setEditorKit(new HTMLEditorKit());
        String text = getFileContents(filename);
        if (text != null) {
            editorPane.setText(text);               
        } else {
            return false;
        }
        printJEditorPane(editorPane, this.defaultService, this.attributes);
        return true;
    } catch (Exception tce) {
        logger.error(tce.getMessage(), tce);
    }
    return false;
  }
 
  public boolean printHTMLFileWithSchedule(String filename, Date scheduleTime) {
      try {
          JEditorPane editorPane = new JEditorPane();
          editorPane.setEditorKit(new HTMLEditorKit());
          String text = getFileContents(filename);
          if (text != null) {
              editorPane.setText(text);               
          } else {
              return false;
          }
          
          PrintRequestAttributeSet jobRequestAttributes = this.attributes;
          jobRequestAttributes.add(new JobHoldUntil(scheduleTime));
          printJEditorPane(editorPane, this.defaultService, jobRequestAttributes);
          return true;
      } catch (Exception tce) {
          logger.error(tce.getMessage(), tce);
      }
      return false;
  }
  
  private String getFileContents(String filename) {
        try {
            File file = new File(filename);
//            BufferedReader br = new BufferedReader(new FileReader(file));
            BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(file), "GBK"));
//            BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(file), "UTF-8"));
            String line;
            StringBuffer sb = new StringBuffer();
            while ((line = br.readLine()) != null) {
                sb.append(line);
            }
            br.close();
            return sb.toString();
        } catch (Exception tce) {
            logger.error(tce.getMessage(), tce);
        }
        return null;
    }
}

