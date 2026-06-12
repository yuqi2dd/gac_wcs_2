<%@ include file="/basepage/module/datalist_header.jsp" %>
<%@page contentType="text/html;charset=GBK" %>
<script language="JavaScript" src="<%=basePath%>ui/scripts/validation/validateInput.js"></script>
<script>
 	var TABLE_NAME = "SME-核销复核列表";
 	var selectValue;
function selectAllCheckBox(obj){
     if(obj.checked){
          selectValue=obj.value;
          var checkboxObjs=document.getElementsByName("_check_box_");
	     for(var i=0;i<checkboxObjs.length;i++){
	         checkboxObjs[i].checked=true;
	        // form1.sendData.value=form1.sendData.value+obj.id+":"+obj.value;      
	    }
     }
}
function deSelectAllCheckBox(){
	selectValue=null;
       var checkboxObjs=document.getElementsByName("_check_box_");
	   for(var i=0;i<checkboxObjs.length;i++){
	         checkboxObjs[i].checked=false;
	    }
}



function setData(){
	
	   var checkboxObjs=document.getElementsByName("_check_box_");
	   
	   for(var i=0;i<checkboxObjs.length;i++){
	      var obj=checkboxObjs[i];
	      if(obj.checked)
	         form2.sendData.value=form2.sendData.value+obj.value+";";      
	   }
}

function showWait(show)
{
		if(show)
		{
			document.getElementById("wait").style.visibility ="visible";
			document.getElementById("wait").style.cursor = "wait";
		}
		else
		{
			document.getElementById("wait").style.visibility = "hidden";
		}
}
<%-- function formURLForExport(ExportType){
		 var url="<%=basePath%>writeoff/writeoffcheck.jsp?objectName=WriteOff&objectEvent=CheckReject";
		 return url;
} --%>

function checkReject(buttonObj){
	var rejectReason=document.getElementById("rejectReason").value;
	rejectReason=rejectReason.replace(/(\s*$)/g, "")
	if(rejectReason==null||rejectReason==""){
		alert("请录入核销复核拒绝原因");
		return;
	}
	if(rejectReason!=null&&rejectReason.length>250){
		alert("复核拒绝原因过长,请重新输入！");
		return;
	}
	
 	setData();
    var sendDataValue=form2.sendData.value;
    if(selectValue!='_page' && selectValue!='_all'&&(sendDataValue==null||sendDataValue==''))
           return ;
    showWait(true);
    buttonObj.disabled=true;
    var url="SMEwriteoffcheck.jsp?objectName=SMEWriteOff&objectEvent=CheckReject"+"&rejectReason="+escape(rejectReason);
  	var windowFeatures = "resizable=yes,width=450px,height=90px,toolbar=no,directies=no,location=no,menubar=no";
    if(sendDataValue!=null&&sendDataValue!=''&&selectValue!='_all'){
           url=url+"&sendData="+sendDataValue;
    }
    if(selectValue!=null){
         url=url+"&selectAll="+selectValue;
    }
   	form2.action=url;
   	form2.submit();
}	

function checkPass(buttonObj){
	setData();
    var sendDataValue=form2.sendData.value;
    if(selectValue!='_page' && selectValue!='_all'&&(sendDataValue==null||sendDataValue==''))
           return ;
    showWait(true);
    buttonObj.disabled=true;
    var url="SMEwriteoffcheck.jsp?objectName=SMEWriteOff&objectEvent=CheckPass";
 	var windowFeatures = "resizable=yes,width=450px,height=90px,toolbar=no,directies=no,location=no,menubar=no";
    if(sendDataValue!=null&&sendDataValue!=''&&selectValue!='_all'){
           url=url+"&sendData="+sendDataValue;
    }
    if(selectValue!=null){
         url=url+"&selectAll="+selectValue;
    }
   	form2.action=url;
	form2.submit(); 
}
</script>
<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>

<form name="form1" id="form1" action='SMEwriteoffcheck.jsp?objectName=SMEWriteOff&objectEvent=QueryCheck' method="post">
<c:if test="${not empty errorlist }">
</br>
<table class="dataTable table-striped table-hover table-border">
	<tr><fmt:message key='chechErrorInformation'/><c:forEach var="err" items="${errorlist}" varStatus="vt"><td><c:out value="${err}"/></td>
		</c:forEach>
	</tr>
</table>
</br>
</c:if>
 <table>
   	<tr>
		<td><fmt:message key='contractNo' /><input type="text" name="contractNo" id="contractNo" value="<c:out value="${contractNo}"/>" maxlength="10" onblur="validInput_CharAndNum(this)"/></td>
		<td><fmt:message key='CaseSumNew.businessPartnerName' /><input type="text" name="customName" id="customName" value="<c:out value="${customName}"/>" maxlength="20" onblur="validInput_GbkAndChar(this)"/></td>
		<td><fmt:message key='CaseSumNew.writeOffReason' /><input type="text" name="writeoffReason" id="writeoffReason" value="<c:out value="${writeoffReason}"/>"/></td>
		<td> <input type="submit" value="<fmt:message key='Search'/>"/></td>
			</tr>
</table>
</form>
<form name="form2" id="form2" method="post">
 <table width="100%">
   	   <tr>
   	   <td><input type="radio" class="noBorder" name="selectAll" value="_page" onclick="selectAllCheckBox(this)"/><fmt:message key='SelectAll'/>
   	   <!-- <input type="radio" class="noBorder" name="selectAll" value="_all" onclick="selectAllCheckBox(this)"/><fmt:message key='SelectAll'/> -->
   	   <input type="radio" class="noBorder" name="selectAll" value="_cancel" onclick="deSelectAllCheckBox()"/><fmt:message key='Cancel'/><fmt:message key='SelectAll'/>
   	   <input type="hidden" name="sendData" value=""></td>
   	   <td align="right" width="70%">
   	   复核拒绝原因
   	   <textarea name="rejectReason" id="rejectReason" rows="5" cols="40"  ></textarea>
   	   </td>
   	   <td align="right"><input type="button" id="reject" value="<fmt:message key='Reject'/>" class="Button" onclick="checkReject(this)"/>
   	    &nbsp;
   	   <input type="button" id="pass" value="<fmt:message key='pass'/>" class="Button" onclick="checkPass(this)"/>
   	    </td>
   	   </tr>
</table>
</form>
<table class="dataTable table-striped table-hover table-border">
	<thead>
		<th></th>
		<th><fmt:message key='contractNo' /></th>
		<th><fmt:message key='CaseSumNew.businessPartnerName' /></th>
		<th><fmt:message key='Principal' /></th>
		<th><fmt:message key='Interest' /></th>
		<th><fmt:message key='etPenaltyET' /></th>
		<th><fmt:message key='Charge' /></th>
		<th><fmt:message key='applyMan' /></th>
		<th><fmt:message key='CaseSumNew.writeOffReason' /></th>
		<th><fmt:message key='ncaWriteoffFlag' /></th>
		<th><fmt:message key='CaseSumNew.overdueDD' /></th>
		<th><fmt:message key='applyTime' /></th>
		<th><fmt:message key='FiveLevel' /></th>
		<th><fmt:message key='absFlag' /></th>
	</thead>
	<tbody>
    	<c:forEach var="_row" items="${checkList}" varStatus="vt">
    	<tr>
    		<td><input type="checkbox" name="_check_box_" id="<c:out value="${_row['writeoffId']}"/>" value="<c:out value="${_row['writeoffId']}"/>" class="noBorder" /></td>
			<td><a href="../caseinfo/contractInfo.jsp?objectName=ContractDetail&objectEvent=ViewDetail&caseId=<c:out value="${_row['caseId']}" />"><c:out value="${_row['contractNo']}" /></a></td>
			<td><c:out value="${_row['customername']}"/></td>
			<td><c:out value="${_row['applyPricipal']}" /></td>
			<td><c:out value="${_row['applyInterest']}" /></td>
			<td><c:out value="${_row['applyPenalty']}"/></td>
			<td><c:out value="${_row['applyCharge']}"/></td>
			<td><c:out value="${_row['userId']}"/></td>
			<td><c:out value="${_row['writeoffReason']}"/></td>
			<td><c:out value="${_row['ncaWriteoffFlag']}"/></td>
			<td><c:out value="${_row['overdueDD']}"/></td>
			<td><fmt:formatDate value="${_row['approvedDate']}"	pattern="yyyy-MM-dd" /></td>
			<td><c:out value="${_row['loanClassificationDsc']}"/></td>
			<td><c:out value="${_row['absFlag']}"/></td>
    	</tr>
    	</c:forEach>
</tbody>
</table>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>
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

