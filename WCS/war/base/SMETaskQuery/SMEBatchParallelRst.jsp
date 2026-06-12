<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Workbench Collection System Home</title>
	<%@ include file="/basepage/header.jsp" %>
<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model";
 %>
<script>

	var CATEGORY_T = "";
	var TABLE_NAME = "批量并行结果";
	
</script>
</head>

<body>
<div class="page-content" style="padding:0px;">

<c:if test="${empty failedList}">
   <div align="center">任务批量并行已申请，等待审批人审批</div>
</c:if>

<c:if test="${!empty failedList}">
<%-- 数据列表 --%>
<div align="left" style=color:red>以下案件已经存在相应任务或审批，无法申请：</div>
<form id='form1' action='<%=basePath%>base/task/batchParallelRst.jsp?objectName=TaskManager&objectEvent=ColseParallel' method='post'>
<table class="dataTable table-striped table-hover table-border">
	<thead>
		<tr>	    
			<th style="width: 325px;"><fmt:message key="GacBpMain.businessPartnerNme"/></th>
		    <th style="width: 325px;"><fmt:message key="CaseSum.contractNo"/></th>
		    <th style="width: 325px;"><fmt:message key="CaseSum.cityNme"/></th>
		 	<th style="width: 325px;">现所在任务队列</th>
		</tr>
	</thead>
	<tbody>
	   <c:forEach var="_row" items="${failedList}" varStatus="vt">
		 <tr>
			  <td style="word-break:break-all;word-wrap:break-word;">
			   <c:out value="${_row['business_Partner_Nme']}" />
			  </td>
		      <td style="word-break:break-all;word-wrap:break-word;">
			   <c:out value="${_row['contract_No']}" />
			  </td>
			  
			  <td style="word-break:break-all;word-wrap:break-word;">
			   <c:out value="${_row['city_Nme']}" />
			   </td>
			   <td style="word-break:break-all;word-wrap:break-word;">
			   <c:out value="${_row['task_category_name']}" />
			  </td>
			  
		       
		</tr>
		</c:forEach>	
   </tbody>
</table>
</c:if>
</form>
<script type="text/javascript">
        jQuery(document).ready(function() {    
         var t = "<c:out value="${type}"/>";
         if(t=="hidden"){
         	var btn  = parent.document.getElementById("ok").style.display='none';
         }
      }); 
      
</script>
</div>
</body>
</html>




