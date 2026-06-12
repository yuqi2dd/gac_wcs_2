<%@page contentType="text/html;charset=GBK" %>
<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>
 	var TABLE_NAME =  "<fmt:message key="commissionRate"/>";
 	
 	function showWait(show)
	{
		if(show)
		{
			//alert(show);
			document.getElementById("wait").style.visibility ="visible";
			document.getElementById("wait").style.cursor = "wait";
		}
		else
		{
			document.getElementById("wait").style.visibility = "hidden";
		}
	}
 	

 	function importFile(){
 		//var input = document.getElementsByName('fileName')[0].value;
 		//document.getElementsByName('fileName')[0].value = fileName;
 		var file = $("#file1").val();
 		if(file==null || file==""){
 			alert("<fmt:message key="Attachment.FileSelect"/>");
 		}else{
 			var str = file.lastIndexOf(".");
 			var newStr = file.substring(str);
 			if(newStr==".xls" || newStr==".xlsx"){
 				document.form2.action="<%=basePath%>collection/agentcommission/commissionRateImpResult.jsp?objectName=CommissionRate&objectEvent=ImportTemp";
 				showWait(true);
 				form2.submit();
 			}else{
 				alert("<fmt:message key="FileFormatError"/>");	
 			}
 		}
 	}


</script>
<table class="dataTable table-striped table-hover table-border">
	<tbody>
		<tr>
			<form name="form1" method="post"  action="commissionRateList.jsp?objectName=CommissionRate&objectEvent=Query">
			<td class="tdTitle"><fmt:message key="Agent"/></td>
			<td>
				<select name="agentId">
					<option value="">--</option>
					<c:forEach var="agent" items="${agentList}" varStatus="vt">
						<option value="<c:out value="${agent.id}"/>" <c:if test="${agent.id==agentId}">selected</c:if>><c:out value="${agent.value}"/></option>
					</c:forEach>
				</select>
			</td>
				<td class="tdTitle"><fmt:message key="AgentType"/></td>
				<td>
					<select name="placType">
						<option value="">--</option>
						<option value="A" <c:if test="${placType=='A'}">selected</c:if>>外包收全款</option>
						<option value="C" <c:if test="${placType=='C'}">selected</c:if>>外包收车</option>
						<option value="O" <c:if test="${placType=='O'}">selected</c:if>>外包收逾期款</option>
					</select>
				</td>
			<td>
				<input type="button" class="btn btnSmall colors" value="<fmt:message key='Query'/>" onclick="form1.submit();"/>
			</td>
			</form>
			<form name="form2" method="post" enctype="multipart/form-data" action="">
			<td class="tdTitle" colspan="5" align="right">
				<input id="file1" name="file1" type="file" size="40"/>
				<button type="button" onclick="importFile()" class="btn <%=TABLE_COLOR%>"><fmt:message key='import'/></button>
				<a href="<%=basePath%>base/blank.jsp?objectName=CommissionRate&objectEvent=DownloadTemp"><fmt:message key='downloadTemplate'/></a>&nbsp; 
			</td>
			</form>
		</tr>
	 
	</tbody>
	</table>
<table class="dataTable table-striped table-hover table-border">
	<thead>
	<th width="10%">
		<fmt:message key="Agent" />
	</th>
	<th width="8%">
		<fmt:message key="AgentType" />
	</th>
    <th width="8%">
   		<fmt:message key="CommissionRate.overdue" />
    </th>
    <th width="7%">
    	<fmt:message key="CommissionRate.reposs" />
    </th>
    <th width="8%">
    	<fmt:message key="AgentRate" />
    </th>
    <th width ="8%">
		    <a class="btn blue" href="commissionRateInfonew.jsp?objectName=CommissionRate&objectEvent=PreAdd"><span class="fa-plus"></span>New</a>
	</th>
	</thead>	
	<c:forEach var="commissionRate" items="${thisObj.pager.pageData}" varStatus="vt" >
    	
	 <tr  >
		 <td title="<c:out value="${commissionRate.agent_id}" />">
			 <c:out value="${commissionRate.agent_name}" />
		 </td>
       <td>
         <c:if test="${commissionRate.plac_Type eq 'A'}">外包收全款</c:if>
         <c:if test="${commissionRate.plac_Type eq 'C'}">外包收车</c:if>
		 <c:if test="${commissionRate.plac_Type eq 'O'}">外包收逾期款</c:if>
		
	   </td>
	   <td>
		 <c:out value="${commissionRate.overdue_Min}" />~<c:out value="${commissionRate.overdue_Max}" />
	   </td>
	   <td>
		 <c:out value="${commissionRate.reposs_Min}" />~<c:out value="${commissionRate.reposs_Max}" />
	   </td>
	   <td>
		 <c:out value="${commissionRate.commission_Rate}" />%
	   </td>							
       <td>
			<a href="<%=basePath %>collection/agentcommission/commissionRateInfoupdate.jsp?id=<c:out value="${commissionRate.id}"/>&objectName=CommissionRate&objectEvent=PreUpdate">      
			<fmt:message key="Edit" /></a>
			|
			<a href="<%=basePath %>collection/agentcommission/commissionRateList.jsp?id=<c:out value="${commissionRate.id}"/>&objectName=CommissionRate&objectEvent=Delete" onclick="return window.confirm('<fmt:message key="isDelete" />');">      
			<fmt:message key="delete" /></a>
			 
			</td>
      </tr>
	</c:forEach>			
</table>


<div id="wait" style="visibility:hidden;z-index:9;left:0px;width:100%;cursor:wait;position:absolute;top:0px;height:100%"> 
<table width="100%" height="100%"> 
 <tr align="center" valign="middle"> 
   <td> 
     <table width="169" height="62" bgcolor="#ffff80" style="FILTER: Alpha(Opacity=75);width: 169px; height: 62px"> 
       <tr align="center" valign="middle"> 
         <td><fmt:message key="PleaseWaiting"/></td> 
       </tr> 
     </table> 
    </td> 
 </tr> 
</table> 
</div> 		
<%@ include file="/basepage/module/datalist_footer.jsp" %>