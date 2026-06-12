package workbench.functions.web.print.applets;

/*
 * ============================================================================
 * GNU Lesser General Public License
 * ============================================================================
 *
 * JasperReports - Free Java report-generating library.
 * Copyright (C) 2001-2006 JasperSoft Corporation http://www.jaspersoft.com
 * 
 * This library is free software; you can redistribute it and/or
 * modify it under the terms of the GNU Lesser General Public
 * License as published by the Free Software Foundation; either
 * version 2.1 of the License, or (at your option) any later version.
 * 
 * This library is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 * Lesser General Public License for more details.
 * 
 * You should have received a copy of the GNU Lesser General Public
 * License along with this library; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA  02111-1307, USA.
 * 
 * JasperSoft Corporation
 * 303 Second Street, Suite 450 North
 * San Francisco, CA 94107
 * http://www.jaspersoft.com
 */

import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLEncoder;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Set;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperPrintManager;
import net.sf.jasperreports.engine.util.JRLoader;


/**
 * The applet is running on Clent browser for client printing.
 * 
 * @author WangTao
 * @since 2008-08-21
 */
public class PrinterApplet extends javax.swing.JApplet implements Runnable{
	
	private static final String PRINT_RESULT_ABNORMAL = "Abnormal";

	private static final String PRINT_RESULT_NORMAL = "Normal";

	private static final String PARAM_PRINT_LIST = "PRINT_LIST";

	private volatile boolean stopPrint=false;

	private LinkedHashSet printReport = new LinkedHashSet();
	
	private Set printedReport = new LinkedHashSet();
	
	private javax.swing.JTextArea printArea;
	
	private JButton printButton;
	
	private JButton stopButton;
	
	private Thread selfThread;
	
	private Object printTableContent[][];
	
	private final Object[] printTableTitle = {"File", "Print Message", "Abnormality Message"};

	private String report;
	
	private String printfile;
	
	private int currentRow;
	
	private int normalPrint;
	
	private int abnormalPrint;

	private JTable printTable;
	
	
	/*public PrinterApplet() {
		initComponents();
	}*/

	public void init() {
		String printList = getParameter(PARAM_PRINT_LIST);
		System.out.println(printList);
		if (printList!=null) {
		
			String[] printArray = printList.split(";");

			 //String[] printArray={"print1.1","print2.2","print3.3"};
			 
			 //System.out.println(printArray[1]);
			for (int i = 0; i < printArray.length; i++) {
				printfile = printArray[i].trim();
				//System.out.println("This is printfile"+i+"  "+printfile);
				if (!"".equals(printfile)) {
					printReport.add(printfile);
				}
			}
			if(printReport.size()==0)
				printTableContent = new Object[1][3];
			printTableContent = new Object[printReport.size()][3];
			int i = 0;
			for (Iterator iter = printReport.iterator(); iter.hasNext();) {
				String printFile = (String) iter.next();
				//System.out.println("This is printFile "+i+"  "+printFile);
				printTableContent[i++][0] = printFile;
			}
		} else {
			printTableContent = new Object[1][3];
		}
		initComponents();
	}
	
	public void initComponents(){
		GridBagLayout gridbag = new GridBagLayout();
		GridBagConstraints constraints =new GridBagConstraints();
		
		JPanel panel=new JPanel();
		panel.setMinimumSize(new   Dimension(50,   30));
		panel.setLayout(gridbag);
		
		//table
		//System.out.println("Table's printTableContent"+printTableContent[2][0]);
		printTable=new JTable(printTableContent,printTableTitle);
		
		//printTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
		JScrollPane printScroll =new JScrollPane(printTable);
		buildCs(constraints,0,1,1,1,10,5);
		constraints.fill=GridBagConstraints.BOTH;
		constraints.anchor=GridBagConstraints.CENTER;
		gridbag.setConstraints(printScroll,constraints);
		
		//printbutton
		printButton=new JButton("Print");
		buildCs(constraints,0,0,1,1,1,2);
		constraints.fill=GridBagConstraints.NONE;
		constraints.anchor=GridBagConstraints.NORTHWEST;
		gridbag.setConstraints(printButton,constraints);
		
		printButton.addActionListener(new java.awt.event.ActionListener() {
			public void actionPerformed(java.awt.event.ActionEvent evt) {
				onPrint(evt);
			}
		});
		
		//stopbutton
		stopButton=new JButton("Stop");
		buildCs(constraints,0,0,1,1,0,2);
		constraints.fill=GridBagConstraints.NONE;
		constraints.anchor=GridBagConstraints.NORTHEAST;
		gridbag.setConstraints(stopButton,constraints);
		
		stopButton.addActionListener(new java.awt.event.ActionListener() {
			public void actionPerformed(java.awt.event.ActionEvent et) {
				onStopPrint(et);
			}
		});
		
		
		
		//area
		//printArea=new JTextArea(5,42);
		printArea=new JTextArea();
		printArea.setEditable(false);
		JScrollPane areaScroll=new JScrollPane(printArea);
		buildCs(constraints,0,2,2,1,20,5);
		constraints.fill=GridBagConstraints.BOTH;
		constraints.anchor=GridBagConstraints.NORTH;
		gridbag.setConstraints(areaScroll,constraints);
		
		
		panel.add(stopButton);
		panel.add(printButton);
		panel.add(printScroll);
		panel.add(areaScroll);

		getContentPane().add(panel, java.awt.BorderLayout.WEST);
		
		
	}
	public void buildCs(GridBagConstraints gba,int gx,int gy,int gw,int gh,int wx,int wy){
		gba.gridx=gx;
		gba.gridy=gy;
		gba.gridwidth=gw;
		gba.gridheight=gh;
		gba.weightx=wx;
		gba.weighty=wy;
	}
	protected void onPrint(java.awt.event.ActionEvent evt){
		printButton.setEnabled(false);
		stopPrint=false;
		printReport.removeAll(printedReport);// NOTE: remove the printedReport, then start the new printing thread.
		selfThread=new Thread(this);
		selfThread.start();
	}
	protected void onStopPrint(java.awt.event.ActionEvent et){
		//printReport.removeAll(printedReport);
		if(selfThread!=null&&selfThread.isAlive())
			stopPrint=true;
		//selfThread.stop();
		printButton.setEnabled(true);
		//printControl=!printControl;
		//selfThread.start();
	}
	
	/* Printing thread run.
	 * @see java.lang.Runnable#run()
	 */
	public void run(){
		print();
	}
	protected void print() {
		int exceptionCount=0;
		int successCount=0;
//		System.out.println(printReport);
		for (Iterator iter = printReport.iterator(); iter.hasNext();) {
			if (stopPrint == true) {
				break;
			}

			report = (String) iter.next();
//			System.out.println(report);
			boolean printResult = true;
			String exceptionReason = "";
			try {

				URL url = new URL(getCodeBase(),
						"blank.jsp?objectName=Printer&objectEvent=GetPrintFile&printFile="
								+ URLEncoder.encode(report.trim()));
				if (url != null) {
						//Thread.currentThread().sleep(1000l); //simulate printing process interval.
						JasperPrint jasperPrint = (JasperPrint) JRLoader
								.loadObject(url);
						if (jasperPrint != null) {
							printResult = true;
							JasperPrintManager.printReport(jasperPrint, false);
							successCount++;
							// normalPrint=j;
						} else {
							exceptionReason = "Empty report.";
							printResult = false;
							// JOptionPane.showMessageDialog(this, "Empty
							// report.");
						}
				} else {
					printResult = false;
					exceptionReason = "Source URL not specified";
					exceptionCount++;
				}

			} catch (MalformedURLException e) {// MalformedURL
				printResult = false;
				exceptionReason = "MalformedURL Exception:" + e;
				exceptionCount++;
			} catch (JRException e) {
				printResult = false;
				exceptionReason = "JasperReport Exception " + e;
				exceptionCount++;
			}catch (Exception e) {
				printResult = false;
				exceptionReason = "" + e;
				exceptionCount++;
			}
			
			printedReport.add(report);
			
			if (printResult == true) {
				printTableContent[currentRow][1] = PRINT_RESULT_NORMAL;
			} else {
				printTableContent[currentRow][1] = PRINT_RESULT_ABNORMAL;
				if (exceptionReason != null) {
					printTableContent[currentRow][2] = exceptionReason;
				}
			}
			currentRow++;
			normalPrint = successCount;
			abnormalPrint = exceptionCount;
			printTable.repaint();
		}
		printMessage();
}
	public void printMessage()
	{
		int printSum1=normalPrint+abnormalPrint;
		String printSum="Print sum£º";
		printSum=printSum+printSum1+"\n";
		
		String normalPrintSum="Normal print sum£º";
		normalPrintSum=normalPrintSum+normalPrint+"\n";
		
		String abnormalPrintSum="Abnormal print sum£º";
		abnormalPrintSum=abnormalPrintSum+abnormalPrint+"\n";

		//JTextArea Message
		String printMessageSum=printSum+normalPrintSum+abnormalPrintSum;
		
		printArea.append(printMessageSum);
	}
}
	