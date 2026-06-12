package workbench.utils;

import java.util.Arrays;

public class DataImportUtils
{
	public static String maxDelinquentAmount(Object[] d)
	{
		int[] dd = new int[d.length];
		for(int i=0;i<d.length;i++)
		{
			if(d[i]==null || d[i].equals(""))
				d[i]="0";
			else if(d[i].equals("Z"))
				d[i]="-2";
			else if(d[i].equals("O"))
				d[i]="-1";
			else if(d[i].equals("C"))
				d[i]="0";
			else if(d[i].equals("F"))
				d[i]="10";
			dd[i] = Integer.parseInt((String)d[i]);
		}
		Arrays.sort(dd);
		return dd[dd.length-1]+"";
	}
	public static void toBeDel(String[] args)
	{
		System.out.println(maxDelinquentAmount(new String[]{"Z","9","F"}));
	}
}
