<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model Type";
 	
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

	var CATEGORY_T = "<c:out value="${thisObj.dsMeta.showName}" />";
 	var TABLE_NAME = "<fmt:message key="CreditRate"/>";
 	function checkp()
	{   
	 var cy = document.getElementById("cy").value;
    var cr = document.getElementById("cr").value;
	
     if(cy == "" || cr == ""){
        alert("is empty");
     	return false;
     }else{ 
     
     	 return true;}
    
	}
</script>

<form name="form1" action="creditrateview.jsp?objectName=CreditRate&objectEvent=Add" onsubmit="return checkp()" method="post">

<table class="dataTable table-border">
   <tbody>
   
      <tr>
		<td class="tdTitle"><fmt:message key="CreditYear"/></td>
		<td>
			<input type="text" name="creditYear" id="cy" value=""><span style="color: red;"> *</span>
		</td>
	  </tr>
	  <tr>
		<td class="tdTitle"><fmt:message key="CreditRate"/></td>
		<td>
			<input type="text" name="creditRate" id="cr" value="">%<span style="color: red;"> *</span>
		</td>
	  </tr>
   </tbody>
</table>
<div class="form-actions nobg fluid">
   <button type="submit"  class="btn  <%=TABLE_COLOR%>"><fmt:message key="Save"/></button>
   <button type="button" onclick="window.location.href='creditratelist.jsp?objectName=CreditRate&objectEvent=Query'" class="btn default"><fmt:message key="Back"/></button>                              
</div>
</form>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>

