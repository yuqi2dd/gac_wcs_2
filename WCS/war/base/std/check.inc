<%
for(int i=0;i<tables.size();i++)
{ 
ArrayList table = (ArrayList)tables.get(i);
%>

<tr class="tableTitle1 "><td colspan="20">
		<img src="/workbench/images/common/titledot.gif" width="9" height="6" hspace="10" align="absmiddle">
	<%	String title = (String)table.get(0);
	     if(title==null)
	         out.print("");
	     else
	         out.print(title);
	 %>
	</td></tr>
<%
ArrayList rows = (ArrayList)table.get(1);
for(int j=0;j<rows.size();j++)
{
    ArrayList row=(ArrayList)rows.get(j);
%>
<tr class="tableContent">
<%
    for(int k =0;k<row.size();k=k+2)
{
    ArrayList column1 = (ArrayList)row.get(k);
    ArrayList column2 = (ArrayList)row.get(k+1);  
    %>
    <td align="center">
    <%
    String id=(String)column1.get(0);
    String value=(String)column1.get(1);
    if(value == null)
    out.print("");
    else{
    out.print(value);}
    %>
    </td>
    <td>
    <%
    String temp = (String)column2.get(0);
    if(temp == null||temp.equals("U")){
    %>
      	<input type="radio" name="<%=id%>"  value="Y" /><fmt:message key="actual"/>
      	<input type="radio" name="<%=id%>" value="N" /><fmt:message key="illusive"/>  
      	<input type="radio" name="<%=id%>" value="U" checked="checked"/><fmt:message key="unknown"/>
     <%
     }
     else
     {
       if(temp.equals("Y")){
       %>
      	<input type="radio" name="<%=id%>" value="Y" checked="checked" /><fmt:message key="actual"/>
      	<input type="radio" name="<%=id%>" value="N" /><fmt:message key="illusive"/>  
      	<input type="radio" name="<%=id%>" value="U" /><fmt:message key="unknown"/>
      <%
       }
      else
      {
      %>
      	<input type="radio" name="<%=id%>" value="Y" /><fmt:message key="actual"/>
      	<input type="radio" name="<%=id%>" value="N" checked="checked" /><fmt:message key="illusive"/>  
      	<input type="radio" name="<%=id%>" value="U" /><fmt:message key="unknown"/>
      <%
      }
     }
      %>
    </td>
<%
}
%>
</tr>  
<%  
}

}
%>