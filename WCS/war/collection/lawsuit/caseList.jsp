<%@ include file="/basepage/module/datalist_header.jsp"%>

<script language="JavaScript" src="<%=basePath%>collection/dialog/lhgdialog.js"></script>
<script type="text/javascript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<script language="JavaScript" src="<%=basePath%>base/js/win.js"></script>
<script>
	var TABLE_NAME = "<fmt:message key='caseList'/>";

	function lastsearch() {
		var searchType = '<c:out value="${searchfield}"/>';
		var fieldValue = '<c:out value="${fieldValue}"/>';

		if (searchType.length > 0) {
			changeseachfield(searchType);
			changeSearch(searchType)

			form1.fieldValue.value = fieldValue;
		} else {
			return;
		}
	}

	function changeseachfield(valuetype) {
		form1.searchfield.value = valuetype

		for (var i = 0; i < form1.searchfield.options.length; i++) {
			if (form1.searchfield.options[i].value == 'valuetype') {
				form1.searchfield.options[i].selected = true;
			} else {
				form1.searchfield.options[i].selected = false;
			}
		}
	}
	
	function changeSearch(searchType) {

		var valuetype = (searchType == null ? form1.searchfield.value : searchType);

		//date
		if (valuetype == "fileTime" || valuetype == "openTime" || valuetype == "createTime") {
			document.getElementById("fieldvaluediv").innerHTML = "<input  style='width:100px' type='text'  name='fieldValue' id='fieldValue' value=''" + "onFocus=\"WdatePicker({lang:'zh_CN',dateFmt:'yyyy-MM-dd'})\"/>";
			// selecttion 			
		} else if (valuetype == "litiStage") {
			document.getElementById("fieldvaluediv").innerHTML = "<select style='width:100px'  name='fieldValue'>" + "<option value='S1' >" + '<c:out value="${stepMap[\'S1\']}"/>' + "</option>" + "<option value='S2' >" + '<c:out value="${stepMap[\'S2\']}"/>' + "</option>" + "<option value='S3' >" + '<c:out value="${stepMap[\'S3\']}"/>' + "</option>" + "<option value='S4' >" + '<c:out value="${stepMap[\'S4\']}"/>' + "</option>" + "<option value='S5' >" + '<c:out value="${stepMap[\'S5\']}"/>' + "</option>" + "<option value='S6' >" + '<c:out value="${stepMap[\'S6\']}"/>' + "</option>" + "<option value='S7' >" + '<c:out value="${stepMap[\'S7\']}"/>' + "</option>" + "<option value='S8' >" + '<c:out value="${stepMap[\'S8\']}"/>' + "</option>" + "</select>"
		} else if (valuetype == "VEHICLE_REPO_FLAG" || valuetype == "propertyProtectFlag" || valuetype == "agentFlag" || valuetype == "chargeOffStatus") {

			document.getElementById("fieldvaluediv").innerHTML = "<select style='width:100px'  name='fieldValue'>" + "<option value='Y' >" + 'Y' + "</option>" + "<option value='N' >" + 'N' + "</option>" + "</select>"
		} else if (valuetype == "status") {
			document.getElementById("fieldvaluediv").innerHTML = "<select style='width:100px'  name='fieldValue'>" + "<option value='' >" + '' + "</option>" + "<option value='OPEN' >" + 'OPEN' + "</option>" + "<option value='CLOSE' >" + 'CLOSE' + "</option>" + "</select>"

		} else {
			document.getElementById("fieldvaluediv").innerHTML = "<input  style='width:100px' name='fieldValue' value='' />";
		}

	}
	function submintFilterSearch() {
		var locationStr = "<%=basePath%>collection/lawsuit/caseList.jsp?objectName=LitigaDetail&objectEvent=CaseSearch" + "&type=<c:out value="${param['type']}"/>&cat=<c:out value="${param['cat']}"/>";

		form1.action = locationStr;
		form1.method = 'POST';
		form1.submit();

	}
	function NextPage(totalpage, curpage) {
		if (totalpage == 0 || curpage == -1 || totalpage == curpage) {
			//alert("It is already the last page!");
			alert(Message.getMessage('LastPage'));
			return false;
		}
		return true;
	}
	function PreviousPage(totalpage, curpage) {
		if (totalpage == 0 || curpage == -1 || curpage == 1) {
			//alert("It is already the first page!");
			alert(Message.getMessage('FirstPage'));
			return false;
		}

		return true;
	}
	function deleteRow(url) {
		if (confirm(Message.getMessage('DeleteConfirm')))
			window.location.replace(url);
	}
	function GotoPage(totalpase, curpage) {
		var cp = document.getElementById('moveToPage').value;
		var cmp = /^[-\+]?\d+(\.\d+)?$/;
		if (!cmp.test(cp)) {
			alert(Message.getMessage("pageNumError"));
			return false;
		}
		if (totalpase < cp || cp < 1) {
			alert(Message.getMessage("pageNumError"));
			return false;
		} else if (curpage == cp) {
			return false;
		} else
			return true;
	}

	function goPage(pageURL, taskId, otherParams) {
		var str;
		var virtualFlag = '<c:out value="${virtualFlag}" />';
		var locationStr = pageURL + "&virtualFlag=" + virtualFlag;
		if (locationStr == null || locationStr.length == 0) {
			locationStr = str + taskId;
			window.parent.content.location = locationStr;
			return;
		}
		if (taskId != null && taskId.length > 0)
			locationStr = locationStr + "&taskId=" + taskId;
		if (otherParams != null && otherParams.length > 0)
			locationStr = locationStr + "&" + otherParams;
		// alert(locationStr);
		if (locationStr == null || locationStr.length == 0)
			locationStr = str + taskId;
		//alert(locationStr);
		//window.parent.content.location=locationStr;
		window.parent.location = locationStr;
	}

	function submintSearch() {
		//var f = orderField.value;
		//var s = asceDesce.value;

		var locationStr = "<%=basePath%>collection/lawsuit/caseList.jsp?objectName=LitigaDetail&objectEvent=CaseList" + "&type=<c:out value="${param['type']}"/>&cat=<c:out value="${param['cat']}"/>";
		//alert(locationStr);
		form1.action = locationStr;
		form1.method = 'POST';
		form1.submit();

	}
	function viewEntity(entityId) {
		var goto_page = "<%=basePath%>collection/lawsuit/lawcase.jsp?objectName=LitigaDetail&objectEvent=ViewCase&caseId=";
		window.location.href = goto_page + entityId + "&";
	}

	function selectAll() {
		var chks = document.getElementsByName("selectall");
		var selLaw = document.getElementsByName("lawassign");
		if (chks[0].checked) {
			if (typeof (selLaw) != 'undefined') {
				for (var i = 0; i < selLaw.length; i++) {
					var e = selLaw[i];
					e.checked = true;
				}
			}
		} else {
			if (typeof (selLaw) != 'undefined') {
				for (var i = 0; i < selLaw.length; i++) {
					var e = selLaw[i];
					e.checked = false;
				}
			}
		}
	}

	function submintAssign() {
		var selLaw = document.getElementsByName("lawassign");
		if (typeof (selLaw) == 'undefined') {
			alert(Message.getMessage("chooseLawCase"));
			return false;
		}
		var caseList = "";
		for (var i = 0; i < selLaw.length; i++) {
			var e = selLaw[i];
			if (e.checked)
				caseList = caseList + e.value + ",";
		}
		if (caseList == "") {
			alert(Message.getMessage("chooseLawCase"));
			return false;
		}
		var url = "<%=basePath%>collection/lawsuit/assignLawCase.jsp?objectName=LitigaDetail&objectEvent=PreAssignLawCase&lawCase=" + caseList;
		var parms = "dialogWidth:640px;dialogHeight:480px;status:no;help:no;center:yes;scroll:yes";

		//	retrival = window.showModalDialog(url);
		var retrival = js.win.dialog(url);
	}

	function reloadUrl() {
		var url = window.location.href;
		window.location.href = url;
		//	document.location.reload(); 
	}
</script>

<!-- data list -->
<form name="form2" method="post" action="">

	<table class="dataTable table-striped table-hover table-border">
		<thead>
			<tr class="">
				<td></td>
				<th><fmt:message key="customName"/></th>
				<th><fmt:message key="CaseSumNew.contractNo"/></th>
				<th><fmt:message key="CityRegion"/></th>
				<th><fmt:message key="cityName"/></th>
				<th><fmt:message key="CaseSumNew.overdueDD"/></th>
				<th><fmt:message key="outsourcingStatus"/></th>
				<th><fmt:message key="writeoffStatus"/></th>
				<th><fmt:message key="vehicleRepoFlag"/></th>
				<th><fmt:message key="lawsuit.propertyProtectFlag"/></th>
				<th><fmt:message key="lawsuit.lawstep"/></th>
				<th><fmt:message key="lawsuit.openTime"/></th>
				<th><fmt:message key="lawsuit.agentuser"/></th>
				<th><fmt:message key="lawsuit.lawsuitSn"/></th>
				<th><fmt:message key="lawsuit.caseNbrFst"/></th>
				<th><fmt:message key="lawsuit.outsourcingevent"/></th>
				<th><fmt:message key="lawsuit.judgmentCourtName"/></th>
				<th><fmt:message key="lawsuit.executeCaseNbr"/></th>
				<th><fmt:message key="lawsuit.executeCourtName"/></th>
				<th><fmt:message key="memo"/></th>				
			</tr>
		</thead>
		<tbody>
			<c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt">
			<tr class="tableContent">
				<td width="30" height="25" align="center">
					<a href="javascript:viewEntity('<c:out value="${_row['caseId']}"/>')">
						<fmt:message key="dealWith" />
					</a>
				</td>
				<td><c:out value="${_row['custName']}"/></td>
				<td><c:out value="${_row['contractNo']}"/></td>
				<td><c:out value="${_row['regionName']}"/></td>
				<td><c:out value="${_row['cityName']}"/></td>
				<td><c:out value="${_row['odDueDays']}"/></td>
				<td><c:out value="${_row['outsourcingStatus']}"/></td>
				<td><c:out value="${_row['writeoffFlag']}"/></td>
				<td><c:out value="${_row['vehicleRepoFlag']}"/></td>
				<td>
				<c:choose>
				<c:when test="${lappt!=null}">Y</c:when>
				<c:when test="${lappt==null}">N</c:when>
				</c:choose>
				</td>
				<td><c:out value="${stepMap[_row['lawStep']]}"/></td>
				<td><fmt:formatDate value="${_row['openTime']}" pattern="yyyy-MM-dd HH:mm:ss" /></td>
				<td><c:out value="${_row['agentUser']}"/></td>
				<td><c:out value="${_row['lawsuitSn']}"/></td>
				<td><c:out value="${_row['caseNbrFst']}"/></td>
				<td><c:if test="${_row['outsourcingEvent']!=null}"><fmt:message key="${outsourcingEventMap[_row['outsourcingEvent']]}"/></c:if></td>
				<td><c:choose>
					<c:when test="${_row['c2']!=null}"><c:out value="${_row['c2']}"/></c:when>
					<c:when test="${_row['c7']!=null}"><c:out value="${_row['c7']}"/></c:when>
					<c:when test="${_row['c5']!=null}"><c:out value="${_row['c5']}"/></c:when>
					<c:when test="${_row['c3']!=null}"><c:out value="${_row['c3']}"/></c:when>
					</c:choose>
					<!--  <c:if test="${_row['c7']!=null}"><c:out value="${_row['c7']}"/></c:if>
					<c:if test="${_row['c5']!=null}"><c:out value="${_row['c5']}"/></c:if>
					<c:if test="${_row['c3']!=null}"><c:out value="${_row['c3']}"/></c:if></td>--><!-- ToDo -->
				<td><c:out value="${_row['executeCaseNbr']}"/></td>
				<td><c:out value="${_row['c6']}"/></td>
				<td><c:out value="${_row['operatorNote']}"/></td>
			</tr>
			</c:forEach>
		</tbody>
				
		<table class="dataTable table-striped table-hover table-border">
		<tr class="">
		    <!-- <td><fmt:message key='nowCaseOrderField'/>
		    <c:if test="${orderfiled!=''}" >
		    <font color="red" ><fmt:message key='${orderBy}' />&nbsp;<fmt:message key='${sort}'/></font>
		    </c:if>
		    </td> -->
		    <td align="right">
			    <form name="form1" method="post" action="">
					
			        <input type="hidden" name ="taskTypeId" value="<c:out value="${taskTypeId}"/>">
			        <input type="hidden" name ="positionId" value="<c:out value="${positionId}"/>">
			        <input type="hidden" name ="count" value="<c:out value="${count}"/>">
			          &nbsp;
			          <fmt:message key="searchfield"/>&nbsp;
			          
			          <select  name="searchfield" onchange="changeSearch()" >
						<option value="custName" ><fmt:message key="customName"/></option>
						<option value="contractNo" ><fmt:message key="CaseSumNew.contractNo"/></option> 
						<option value="regionName" ><fmt:message key="CityRegion"/></option>           
						<option value="cityName" ><fmt:message key="cityName"/></option>                 
						<option value="lawsuitSn" ><fmt:message key="lawsuit.lawsuitSn"/></option>    
						<option value="odDueDays" ><fmt:message key="CaseSumNew.overdueDD"/></option>
						<option value="openTime" ><fmt:message key="lawsuit.openTime"/></option>
			     	</select> &nbsp;
			     	<div style="display:inline" id="fieldvaluediv"><input style='width:100px'  name="fieldValue" value="" /></div>&nbsp;
			     	
			     	
			     	<input name="Submit" type="button" class="button" value="<fmt:message key="Search"  />" onClick="submintSearch()" />
			     	
				</form>
			</td>
			<c:if test = "${assignSign=='Y'}">
			<td width="150" align="center"><input type="button" height="40px" class="button" value='<fmt:message key="LawSuitCase.Assign"  />' onClick="submintAssign()" /></td>
			</c:if>
		</tr>
		</table>		
</form>

<script>
	$( document ).ready(function() {
	  lastsearch();
	});
</script>

<%@ include file="/basepage/module/datalist_footer.jsp"%>