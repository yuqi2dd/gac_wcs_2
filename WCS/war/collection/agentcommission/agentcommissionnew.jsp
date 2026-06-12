<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<script>
 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}:${record[thisObj.dsMeta.nameField]}" />";
 	var formaction = 'agentcommissionlist.jsp?objectName=AgentCommission&objectEvent=AddCommission';
 	function validateFile(){
		 var isIE = /msie/i.test(navigator.userAgent) && !window.opera;
		var filePath = document.form1.file1.value;
		var companyId = document.form1.companyId.value;
		var settlementAmt = document.form1.settlementAmt.value;
		var settlementMonth = document.form1.settlementMonth.value;
		if(isNaN(parseFloat(settlementAmt))){
 			alert("<fmt:message key="settlementAmt"/><fmt:message key="MustIsDigit"/>");
 			return;
 		}
 		if(parseFloat(settlementAmt) < 0){
 			alert("<fmt:message key="settlementAmt"/><fmt:message key="MustOverZero"/>");
 			return;
 		}
		if(filePath==false) {
			alert('<fmt:message key="Attachment.Upload.FileValidMsg" />');
			return;
		}
		var fileSize = 0;
		if (isIE && !document.form1.file1.files) {  
			try{
	      		var fileSystem = new ActiveXObject("Scripting.FileSystemObject");
	      }catch(e){  
    			alert('<fmt:message key="addToTrustedSite" />!'); 
   			} 
	      var file = fileSystem.GetFile (filePath);
	      fileSize = file.Size;
	    } else {
	     fileSize = document.form1.file1.files[0].size;
	     }
	     var size = fileSize / 1024;
	     if(size>3500){
	      alert("File size more than 3.5 M");
	      return;
	     }
		form1.action = formaction + "&companyId=" + companyId + "&settlementAmt=" + settlementAmt+ "&settlementMonth=" + settlementMonth;
		
		var companyId = jQuery("#companyId").val();
		var settlementAmt = $("#settlementAmt").val();
		var settlementMonth = $("#settlementMonth").val();
		if(companyId == ''){
			alert('<fmt:message key="companyId"/><fmt:message key="NotNull"/>');
			return;
		}
		if(settlementAmt == ''){
			alert('<fmt:message key="settlementAmt"/><fmt:message key="NotNull"/>');
			return;
		}
		if(settlementMonth == ''){
			alert('<fmt:message key="settlementMonth"/><fmt:message key="NotNull"/>');
			return;
		}
		
		
		var confirmResult = window.confirm('<fmt:message key="Attachment.Upload.ConfirmMsg" />');
		if(confirmResult) {
			submitform();
		}
		//form1.reset();
	}
	function submitform()
{		
		var rules = {
 				  formName:'form1',
 				  settlementAmt:{minLength: 1,maxLength:13,type:"money"}
 				
			  };
		validateForm(rules,"","");  
	
}
</script>

<form name="form1" id="form1" enctype="multipart/form-data" action="" method="post">

<table class="dataTable table-border">
   <tbody>
      <tr>
		<td class="tdTitle"><font color="red">*</font><fmt:message key="companyId"/></td>
		<td>
			<select id="companyId" name="companyId" >
				<option value="">
				</option>
				<c:forEach items="${agentList}" var="row">
				<option value="<c:out value="${row['ID']}"/>">
				<c:out value="${row['VALUE']}" />
				</option>
				</c:forEach>
			</select>
		</td>
	</tr>
	   <tr>
		<td class="tdTitle"><font color="red">*</font><fmt:message key="settlementAmt"/></td>
		<td>
			<input type="text" value="" name="settlementAmt" id="settlementAmt">
		</td>
	</tr>
	<tr>
		<td class="tdTitle"><font color="red">*</font><fmt:message key="settlementMonth"/></td>
		<td>
			<input id="settlementMonth" name="settlementMonth" onfocus="WdatePicker({dateFmt:'yyyy-MM'})" class="Wdate" type="text" />
		</td>
	</tr>
	<tr>
		<td class="tdTitle"><font color="red">*</font><fmt:message key="Attachment.FileSelect"/></td>
		<td>
			<input id="file1" name="file1" type="file" size="40" /></br>
		</td>
	</tr>
   </tbody>
</table>
<div class="form-actions nobg fluid">
   <button type="button" onclick="validateFile()" class="btn <%=TABLE_COLOR%>"><fmt:message key="Save"/></button>
   <button type="button" onclick="window.location.href='agentcommissionlist.jsp?objectName=AgentCommission&objectEvent=Query'" class="btn default"><fmt:message key="Back"/></button>                              
</div>
</form>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>