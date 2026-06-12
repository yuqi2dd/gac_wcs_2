package workbench.functions.cases.services;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import workbench.functions.common.WorkbenchCommonDAO;


public class AssignCase extends Thread {
	private long sleepHour;
	private int iCount = 0;
	private WorkbenchCommonDAO workbenchCommonDAO = null;
	public AssignCase() {
		super();
		// TODO Auto-generated constructor stub
		//sleepHour = Integer.parseInt(getSchedule("autonotify"));
		sleepHour = 2;
		System.out.println(sleepHour);
		
		sleepHour = sleepHour*1000;
	}
	
	public AssignCase(WorkbenchCommonDAO workbenchCommonDAO) {
		super();
		// TODO Auto-generated constructor stub
		this.workbenchCommonDAO = workbenchCommonDAO;
		sleepHour = Integer.parseInt(getSchedule("autonotify"));
		System.out.println(sleepHour);
		
		sleepHour = sleepHour*1000;
	}
	
	

	public void run() 
	{
		while ((true) && (iCount < 1))
		//while ((true))
		{
			try 
			{
				if (iCount > 0)
				{
					System.out.println("Ok, I am reassign case " + iCount);
				}
				iCount++;
				sleep(sleepHour);
				//sleep(5000);
				if (iCount == 10){
					System.out.println("Ok, over");
					//yield();
					//interrupt();
					//Thread.currentThread().destroy();
				}
		    } catch (InterruptedException e){}
		}
		// TODO Auto-generated method stub

	}
	
	private String getSchedule(String scheduleName)
    {
    	String strSQL = "select schedule_length from ct_schedule where schedule_name='"
    		 + scheduleName + "'";
    	System.out.println(strSQL);
    	try {
			List l = workbenchCommonDAO.executeQuery(strSQL);
			System.out.println("OK");
			if (l.size() > 0)
			{
				System.out.println(l.toString());
				System.out.println(l.get(0));
				Map m = (Map)l.get(0);
				Iterator it = m.values().iterator();
				
				System.out.println(it.toString());
				return (String)it.next();
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
    	
    	return "1000";
    }
	

	/**
	 * @param args
	 */
	public static void toBeDel(String[] args) {
		// TODO Auto-generated method stub
		ArrayList al = new ArrayList();
		ArrayList al2 = new ArrayList();
		al.add("String1");
		al.add("String2");
		al.add("String3");
		al2 = (ArrayList)al.clone();
		al.remove(0);
		System.out.println("al=" + al.toString());
		System.out.println("al2=" + al2.toString());

	}

}
