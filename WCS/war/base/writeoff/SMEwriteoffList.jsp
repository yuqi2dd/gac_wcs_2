<%@ include file="/basepage/module/datalist_header.jsp" %>
<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<%@page contentType="text/html;charset=GBK" %>
<script language="JavaScript" src="<%=basePath%>ui/scripts/validation/validateInput.js"></script>
<script>
 	var TABLE_NAME = "SME-<fmt:message key="${thisObj.dsMeta.showName}" />";
 	
</script>
<script>
	$(document).ready(function () {
		$("#uploadFile").click(function() {
			var caseid = $('input[name="caseid"]:checked').val();
			var contractNo = $('input[name="caseid"]:checked').parents("tr").find("[name=contractNo]").val();
			if(caseid==null || caseid==""){
				alert("<fmt:message key='Please_select_one_case'/>");
				return;
			}
			if(contractNo==null || contractNo==""){
				contractNo = "";
			}
			var url = "<%=basePath%>collection/cases/actions/AttachmentInfo.jsp?objectName=Attachment&objectEvent=PreUpload&caseId="+caseid+"&contractNo="+contractNo;
			openWin("<fmt:message key='Attachment_Upload'/>",url);
		});
		$("#exportFile").click(function() {
			var caseid = $('input[name="caseid"]:checked').val();
			var contractNo = $('input[name="caseid"]:checked').parents("tr").find("[name=contractNo]").val();
			if(caseid==null || caseid==""){
				alert("<fmt:message key='Please_select_one_case'/>");
				return;
			}
			if(contractNo==null || contractNo==""){
				contractNo = "";
			}
			var params = "&caseId="+caseid+"&contractNo="+contractNo;
			openWin("<fmt:message key='writeoff.doc'/>","base/writeoff/WriteoffDocList.jsp?objectName=WriteoffExport&objectEvent=DocList"+params);
		});
		$("#exportWriteOff").click(function() {
			var contractNo = $("#contractNo").val();
			var customName = $("#customName").val();
			var writeOffFlag = $("#writeOffFlag").val();
			var cityRegion = $("#cityRegion").val();
			var stateNme = $("#stateNme").val();
			var cityNme = $("#cityNme").val();
			var lnclsOverdue = $("#lnclsOverdue").val();
			var lnclsOperator = $("#lnclsOperator").val();
			var createDateOperator = $("#createDateOperator").val();
			var writeOffCreateDate = $("#writeOffCreateDate").val();
			customName=escape(encodeURIComponent(customName));
			stateNme=escape(encodeURIComponent(stateNme));
			cityNme=escape(encodeURIComponent(cityNme));
			var params = "&contractNo="+contractNo+"&customName="+customName+"&writeOffFlag="+writeOffFlag+"&cityRegion="+cityRegion+"&stateNme="+stateNme+"&cityNme="+cityNme+
			"&lnclsOverdue="+lnclsOverdue+"&lnclsOperator="+lnclsOperator+"&createDateOperator="+createDateOperator+"&writeOffCreateDate="+writeOffCreateDate;
			var url = "<%=basePath%>base/blank.jsp?objectName=SMEWriteOff&objectEvent=ExportWriteOff"+params;
			window.open(url);
		});
		$("#exportList").click(function() {

		});
		$("#actionWriteOff").click(function() {
			var caseid = $('input[name="caseid"]:checked').val();
			var writeOffFlag = null;
			if(caseid==null || caseid==""){
				alert("<fmt:message key='Please_select_one_case'/>");
				return;
			}else{
				writeOffFlag = $("#"+caseid).val();
				if(writeOffFlag=="B"||writeOffFlag=="P"){
					alert("<fmt:message key='writeoffIng_not_Repeat_apply'/>");
					return;
				}
			}
			var contractNo = $('input[name="caseid"]:checked').parents("tr").find("[name=contractNo]").val();
			if(contractNo==null || contractNo==""){
				contractNo = "";
			}
			var u ="<%=basePath%>base/ajaxpage.jsp?objectName=SMEWriteOff&objectEvent=FindUpload";
			var url = u  + "&caseId=" + caseid + "&contractNo=" + contractNo + "&r="+Math.random();
    		$.get(url, function(data){
    			if($.trim(data)=='true'){
    				var params = "&caseid="+caseid+"&contractNo="+contractNo;
    				openWin("<fmt:message key='CMS_writeoff_apply'/>","base/writeoff/SMEwriteoffinitiate.jsp?objectName=SMEWriteOff&objectEvent=CmsWriterOff"+params);
    			}else{
    				alert("<fmt:message key='not_uploaded_file'/>");
    			}
    		});
		});
})

function openWin(name,url){
	parent.showDialog(window,700,400,name,url);
}

function exportDDpayment(){
	var caseid = $('input[name="caseid"]:checked').val();
	if(caseid==null || caseid==""){
		alert("<fmt:message key='Please_select_one_case'/>");
		return;
	}
	var contractNo = $('input[name="caseid"]:checked').parents("tr").find("[name=contractNo]").val();
	if(contractNo==null || contractNo==""){
		contractNo = "";
	}
	var url ="<%=basePath%>base/blank.jsp?objectName=WriteoffExport&objectEvent=SMEExportDDpayment&caseId="+caseid+"&contractNo="+contractNo;
	window.open(url);
}
function exportExcel(){
	var caseid = $('input[name="caseid"]:checked').val();
	if(caseid==null || caseid==""){
		alert("<fmt:message key='Please_select_one_case'/>");
		return;
	}
	var contractNo = $('input[name="caseid"]:checked').parents("tr").find("[name=contractNo]").val();
	if(contractNo==null || contractNo==""){
		contractNo = "";
	}
	var url = "<%=basePath%>base/blank.jsp?objectName=SMEWriteOff&objectEvent=ExportRecords&caseId="+caseid+"&contractNo="+contractNo;
	window.open(url);
}
function viewCaseInfo(caseId,contractNo){
	  	var url = "<%=basePath%>base/collectionCaseQuery/caseview.jsp?objectName=SMECase&objectEvent=CaseView";
		url = url + "&caseId="+caseId +"&contractNo="+contractNo;
 		parent.parent.showDialog(window,1300,600,"案件信息",url);
	}
	
function search(){

var rules = {
 				  formName:'form1',
				  lnclsOverdue:{minLength:0,maxLength:10,type:"int"},
				 
			  };	
		validateForm(rules);
}
</script>

<form name="form1" id="form1" action="SMEwriteoffList.jsp?objectName=SMEWriteOff&objectEvent=Query" method="post">
<table class="dataTable table-striped table-hover table-border" >
	<tr>
		<td><fmt:message key="CaseSum.contractNo"/><input type="text" name="contractNo" id="contractNo" value="<c:out value="${param.contractNo}"/>" maxlength="10" onblur="validInput_CharAndNum(this)"/></td>
		<td><fmt:message key="customName"/><input type="text" name="customName" id="customName" value="<c:out value="${param.customName}"/>" maxlength="20" onblur="validInput_GbkAndChar(this)"/></td>
		<td><fmt:message key="CaseSumNew.writeOffFlag"/>
		<select name="writeOffFlag" id="writeOffFlag">
			<c:choose>
				<c:when test="${empty param.writeOffFlag}">
					<option value="" selected="selected"></option>
					<option value="P"><fmt:message key="pendingDoubleCheck"/></option>
					<option value="R"><fmt:message key="BokenDoubleCheck"/></option>
    				<option value="W"><fmt:message key="pendingwriteOff"/></option>
					<option value="B"><fmt:message key="ApplyWriteoff"/></option>
					<option value="E"><fmt:message key="CMSWriteoffNoPass"/></option>
    			</c:when>
    			<c:when test="${param.writeOffFlag=='P'}">
    				<option value="" selected="selected"></option>
    				<option value="P" selected="selected"><fmt:message key="pendingDoubleCheck"/></option>
					<option value="R"><fmt:message key="BokenDoubleCheck"/></option>
    				<option value="W"><fmt:message key="pendingwriteOff"/></option>
					<option value="B"><fmt:message key="ApplyWriteoff"/></option>
					<option value="E"><fmt:message key="CMSWriteoffNoPass"/></option>
    			</c:when>
    			<c:when test="${param.writeOffFlag=='R'}">
    				<option value="" selected="selected"></option>
    				<option value="P"><fmt:message key="pendingDoubleCheck"/></option>
					<option value="R" selected="selected"><fmt:message key="BokenDoubleCheck"/></option>
    				<option value="W"><fmt:message key="pendingwriteOff"/></option>
					<option value="B"><fmt:message key="ApplyWriteoff"/></option>
					<option value="E"><fmt:message key="CMSWriteoffNoPass"/></option>
    			</c:when>
    			<c:when test="${param.writeOffFlag=='W'}">
    				<option value="" selected="selected"></option>
    				<option value="P"><fmt:message key="pendingDoubleCheck"/></option>
					<option value="R"><fmt:message key="BokenDoubleCheck"/></option>
    				<option value="W" selected="selected"><fmt:message key="pendingwriteOff"/></option>
					<option value="B"><fmt:message key="ApplyWriteoff"/></option>
					<option value="E"><fmt:message key="CMSWriteoffNoPass"/></option>
    			</c:when>
    			<c:when test="${param.writeOffFlag=='B'}">
    				<option value="" selected="selected"></option>
    				<option value="P"><fmt:message key="pendingDoubleCheck"/></option>
					<option value="R"><fmt:message key="BokenDoubleCheck"/></option>
    				<option value="W"><fmt:message key="pendingwriteOff"/></option>
					<option value="B" selected="selected"><fmt:message key="ApplyWriteoff"/></option>
					<option value="E"><fmt:message key="CMSWriteoffNoPass"/></option>
    			</c:when>
    			<c:otherwise>
    				<option value="" selected="selected"></option>
    				<option value="P"><fmt:message key="pendingDoubleCheck"/></option>
					<option value="R"><fmt:message key="BokenDoubleCheck"/></option>
    				<option value="W"><fmt:message key="pendingwriteOff"/></option>
					<option value="B"><fmt:message key="ApplyWriteoff"/></option>
					<option value="E" selected="selected"><fmt:message key="CMSWriteoffNoPass"/></option>
    			</c:otherwise>
    		</c:choose>
		</select>
		</td>
		<td>进入待核销日期
	   		<select name="createDateOperator" id="createDateOperator">
	  			<option value="0" <c:if test="${param.createDateOperator == '0'}">selected</c:if>> = </option>
				<option value="1" <c:if test="${param.createDateOperator == '1'}">selected</c:if>> > </option>
    			<option value="2" <c:if test="${param.createDateOperator == '2'}">selected</c:if>> < </option>
    		</select>
    	<input type="text" name="writeOffCreateDate" id="writeOffCreateDate" value="<c:out value="${param.writeOffCreateDate}"/>" class="Wdate" onfocus="WdatePicker({startDate:'%y-%M-%d',dateFmt:'yyyy-MM-dd',maxDate:'%y-%M-#{%d+180}'})">
    	</td>
		<td><fmt:message key="FiveLevel"/><input type="text" name="loanClassificationDsc" id="loanClassificationDsc" value="<c:out value="${param.loanClassificationDsc}"/>"></td>
		
	</tr>
	<tr>
	   <td><fmt:message key="CityRegion"/><input type="text" name="cityRegion" id="cityRegion" value="<c:out value="${param.cityRegion}"/>"></td>
	   <td><fmt:message key="CaseSum.stateNme"/><input type="text" name="stateNme" id="stateNme" value="<c:out value="${param.stateNme}"/>"></td>
	   <td><fmt:message key="CaseSum.cityNme"/><input type="text" name="cityNme" id="cityNme" value="<c:out value="${param.cityNme}"/>"></td>
	   <td>五级分类逾期天数
	   		<select name="lnclsOperator" id="lnclsOperator">
	  			<option value="0" <c:if test="${param.lnclsOperator == '0'}">selected</c:if>> = </option>
				<option value="1" <c:if test="${param.lnclsOperator == '1'}">selected</c:if>> > </option>
    			<option value="2" <c:if test="${param.lnclsOperator == '2'}">selected</c:if>> < </option>
    		</select>
    	<input type="text" name="lnclsOverdue" id="lnclsOverdue" value="<c:out value="${param.lnclsOverdue}"/>"></td>
	   <td>&nbsp;<input type="button" onclick="search()" value="<fmt:message key="Search"/>"></td>
	</tr>
</table>
<table class="dataTable table-striped table-hover table-border" >
	<thead>
		<tr>
		    <th>
		     	<fmt:message key="Operation"/>
		    </th>
	    <c:set var="_fields" value="${thisObj.dsMeta.visibleListableFields}" />
	    <c:forEach var="_hdr" items="${_fields}">
	    	<c:if test="${_hdr.name != 'status' && _hdr.name != 'ncaWriteoffFlag' && _hdr.name != 'caseId' && _hdr.name != 'cmsPackagePrincipal' && _hdr.name != 'cmsPackageInterest' && _hdr.name != 'cmsPackageCharge' && _hdr.name != 'packagePrincipal' && _hdr.name != 'packageInterest' && _hdr.name !='packageCharge' && _hdr.name !='wcsInterest' && _hdr.name !='wcsCharge' && _hdr.name !='collectionStatus'}">
	    		<th><c:out value="${_hdr.showName}" /></th>
	    	</c:if>
		</c:forEach>
		</tr>
	</thead>
	<tbody>
	<c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt">
		<tr>
			<td>
				<std:urlencode var="_pkValue" value="${_row[thisObj.dsMeta.pkField]}" />
				&nbsp;&nbsp;<input type="radio" value="<c:out value="${_row[thisObj.dsMeta.pkField]}" />" name="caseid">
				<c:forEach var="_hdr" items="${_fields}">
					<c:if test="${_hdr.name == 'writeOffFlag'}">
						<input type="hidden" value="<c:out value="${_row[_hdr.name]}" />" name="<c:out value="${_row[thisObj.dsMeta.pkField]}" />" id="<c:out value="${_row[thisObj.dsMeta.pkField]}" />">
			    	</c:if>
				</c:forEach>
			</td>
			<c:forEach var="_hdr" items="${_fields}">
			<c:if test="${_hdr.name == 'writeOffFlag'}">
				<td NOWRAP="true" title="<c:out value="${_row['cmsremark']}" />">
					<c:if test="${_row[_hdr.name] == 'P'}">
						<fmt:message key="pendingDoubleCheck"/>
					</c:if>
					<c:if test="${_row[_hdr.name] == 'R'}">
						<fmt:message key="BokenDoubleCheck"/>
					</c:if>
					<c:if test="${_row[_hdr.name] == 'W'}">
						<fmt:message key="pendingwriteOff"/>
					</c:if>
					<c:if test="${_row[_hdr.name] == 'B'}">
						<fmt:message key="ApplyWriteoff"/>
					</c:if>
					<c:if test="${_row[_hdr.name] == 'E'}">
						<fmt:message key="CMSWriteoffNoPass"/>
					</c:if>
				</td>
			</c:if>
			<c:if test="${_hdr.name == 'contractNo'}">
					<td><a  href="javascript:viewCaseInfo('<c:out value="${_row['caseId']}"/>','<c:out value="${_row['contractNo']}"/>')"><c:out value="${_row['contractNo']}" /></a></td>
					<input type="hidden" value="<c:out value="${_row[_hdr.name]}" />" name="<c:out value="${_hdr.name}" />">
			</c:if>
			<c:if test="${_hdr.name == 'writeOffReason'}">
				<td NOWRAP="true">
					<c:if test="${not empty _row[_hdr.name] }">
						<script>
							var writeOffReason =  "<c:out value="${_row[_hdr.name]}" />" ;
							document.write("<div title=\""+ writeOffReason +"\">"+ writeOffReason.substring(0,15)+"..." +"</div>");
						</script>
					</c:if>
				</td>
			</c:if>
			<c:if test="${_hdr.name == 'CMSREMARK'}">
				<td NOWRAP="true">
					<c:if test="${not empty _row[_hdr.name] }">
						<script>
							var cmsRemark =  "<c:out value="${_row[_hdr.name]}" />" ;
							document.write("<div title=\""+ cmsRemark +"\">"+ cmsRemark.substring(0,15)+"..." +"</div>");
						</script>
					</c:if>
				</td>
			</c:if>
			<c:if test="${_hdr.name != 'contractNo' && _hdr.name != 'writeOffReason' && _hdr.name != 'ncaWriteoffFlag' &&_hdr.name != 'CMSREMARK' && _hdr.name != 'status' && _hdr.name != 'caseId' && _hdr.name != 'cmsPackagePrincipal' &&_hdr.name != 'writeOffFlag' && _hdr.name != 'cmsPackageInterest' && _hdr.name != 'cmsPackageCharge' && _hdr.name != 'packagePrincipal' && _hdr.name != 'packageInterest' && _hdr.name !='packageCharge' && _hdr.name !='wcsInterest' && _hdr.name !='wcsCharge' && _hdr.name !='collectionStatus'}">
		    	<td NOWRAP="true">
					<c:out value="${_row[_hdr.name]}" />
				</td>
	    	</c:if>
		</c:forEach>
		</tr>
	</c:forEach>
</tbody>
</table>
	    
<%@ include file="/basepage/module/datalist_footer.jsp" %>

<button id="uploadFile" type="submit" class="btn" ><fmt:message key="Attachment.Upload"/></button>
<button id="exportFile" type="submit" class="btn" ><fmt:message key="exportBook"/></button>
<button id="exportWriteOff" type="button" class="btn default" ><fmt:message key="exportLitigatelist"/></button>
<button type="button" onclick="exportExcel()" class="btn default"><fmt:message key="exportCollRec"/></button>
<button type="button" onclick="exportDDpayment()" class="btn default"><fmt:message key="export"/><fmt:message key="tab_Ddpayment"/></button>

<button id="actionWriteOff" type="button" class="btn default"><fmt:message key="WaiveOffUP"/></button>
</form>

<script>
	      jQuery(document).ready(function() {    
	         var t = "<c:out value="${type}"/>";
	         if(t=="save"){
	         	parent.closeDialog();
	         }
	      });
</script>
