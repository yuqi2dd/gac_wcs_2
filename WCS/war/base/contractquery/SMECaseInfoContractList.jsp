<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model";
 	
 %>
<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Workbench Collection System Home</title>
	<%@ include file="/basepage/header.jsp" %>
</head>
<!-- END HEAD -->
<!-- BEGIN BODY -->
<body>
  
  <div class="page-content">
  <!-- BEGIN portlet -->
  <div class="portlet colors">
	<div class="portlet-row">
<script>
var url = "<%=basePath%>base/ajaxpage.jsp?objectName=SMEContractQuery&objectEvent=LoadContract";
var url = url + "&r="+Math.random();
var preSelect;
var TABLE_NAME = "<fmt:message key="ContractList"/>";
function ajaxLoadInfo(caseId,contractId,contractNo){
	if(typeof parent.window['reloadInfo'] == 'function'){
		$.ajax({
			  type: 'POST',
			  url: url,
			  data: {caseId:caseId,contractId:contractId,contractNo:contractNo},
			  async:false,
			  contentType: "application/x-www-form-urlencoded; charset=utf-8", 
			  success: function(result){
				  var contract = eval(result);
				  parent.window['reloadInfo'](contract[0]);
		      }
		});
	}else{
		  alert("Uncaught ReferenceError: parent.reloadInfo is not defined!");
	}
}

function changeColor(obj){
	if (preSelect != null) {
		preSelect.removeClass("selected");
		$(preSelect).css('background-color','white');
	}
	  var index = $(obj).parent().parent();
	  $(index).css('background-color','#C0C0C0');
	  preSelect = index;
}

var query_block = "<span style=\"float:right;\">"+
"<form name=\"query_form\" action=\"\" method=\"post\">"+
	"<select name=\"query_field\">"+
	"<option <c:if test="${query_field eq 'contractNo' }">selected</c:if> value=\"contractNo\"><fmt:message key="contractNo"/></option>"+
	"<option <c:if test="${query_field eq 'VinNbr' }">selected</c:if> value=\"VinNbr\"><fmt:message key="VinNbr"/></option>"+
	"</select>"+
	"<input tyle=\"text\" name=\"query_value\" value=\"<c:out value="${query_value}"/>\" />"+
	"<input name=\"query\" type=\"button\" class=\"btn btnSmall colors\" value=\"<fmt:message key="Query"/>\" onclick=\"queryForm();\"/>"+
	"<input type=\"hidden\" name=\"query_obj\" id=\"query_obj\" value=\"<c:out value="${query_obj}"/>\" />"+
	"</form>"+
"</span>";
function queryForm() {
	var search = window.location.search;
	var objectEvent = search.getQuery("objectEvent");
	if (objectEvent != null)
		search = search.replace("objectEvent=" + objectEvent,
				"objectEvent=QueryContractList");
	else
		search = search + "&objectEvent=QueryContractList";
	query_form.action = window.location.pathname + search;
	query_form.submit();
}
$(document).ready(function() {    
    $("#contractList").after(query_block);
    $("body").css({position: "relative"});
 });
</script>
<style>
<!--
.page-content{
	padding: 0px;
}
-->
</style>
					<table class="dataTable table-striped table-hover table-border" id="contractList">
					<thead>
						<tr>
						   <th style="text-align:center;"><fmt:message key="contractNo"/></th>
							<th style="text-align:center;"><fmt:message key="totalOdAmt"/></th>
							<th style="text-align:center;"><fmt:message key="overdueDD"/></th>
							<th style="text-align:center;"><fmt:message key="VinNbr"/></th>
							<th style="text-align:center;"><fmt:message key="LastPayDate"/></th>
						</tr>
					</thead>
					<tbody>
					<c:forEach var="row" items="${thisObj.pager.pageData}">
						<tr>
						    <td style="text-align:center;"><a href="javascript:ajaxLoadInfo('<c:out value="${row['case_id']}"/>','<c:out value="${row['contract_id']}"/>','<c:out value="${row['contract_no']}"/>')" onclick="changeColor(this)"> <c:out value="${row['contract_no']}"   /></a></td>
							<td style="text-align:center;"><c:out value="${row['total_od_amt']}"/></td>
							<td style="text-align:center;"><c:out value="${row['overdue_dd']}"/></td>
							<td style="text-align:center;"><c:out value="${row['vin_nbr']}"/></td>
							<td style="text-align:center;"><fmt:formatDate value="${row['last_paid_date']}" pattern="yyyy-MM-dd"/></td>
						</tr>
					</c:forEach>
					</tbody>
					</table>
<%@ include file="/basepage/module/datalist_footer.jsp" %>
