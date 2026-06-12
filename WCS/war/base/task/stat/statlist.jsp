<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Workbench Collection System Home</title>
	<%@ include file="/basepage/header.jsp" %>
<script>
function showDetail(type, idx){
	var o = document.getElementById(type +"_" + idx);
	$("#"+type +"_" + idx).toggle("fast");
}
</script>
</head>
<!-- END HEAD -->
<!-- BEGIN BODY -->
<body>
  <div class="page-content" style="margin-top:10px;">
  
  <table style="width:100%">
	<tr>
		<td style="width:50%;vertical-align:top;padding-right:10px;">
			<div class="portlet colors">
		  	<!-- BEGIN Category Title-->
			<div class="portlet-title">
		         <div class="caption"><i class="fa-home"></i><span><fmt:message key='Countbypositions'/></span></div>
		    </div>
		    <!-- END Category Title-->
			<div class="portlet-row">
		                        
<table class="dataTable table-striped table-hover">
	<thead>
		<tr>
			<th><fmt:message key='PositionId'/></th>
			<th><fmt:message key='count'/></th>
			<th>#</th>
		</tr>
	</thead>
	<tbody>
	<c:forEach var="pos" items="${positionStat}" varStatus="vt">
		<tr>
			<td><c:out value="${positionMap[pos.key]}" default="${pos.key}"/></td>
			<td><c:out value="${pos.value.count}"/></td>
			<td><a href="javascript:showDetail('pos',<c:out value="${vt.index}"/>)"><fmt:message key='Detail'/></a></td>
		</tr>
		<tr id="pos_<c:out value="${vt.index}"/>" style="display:none;">
			<td colspan="3" style="padding-left:20px;">
				<ul style="list-style: none;margin:0px;padding:0px;">
				<c:forEach var="detail" items="${pos.value.detailMap}">
					<li><span style="width:300px !important;display:inline-block;"><c:out value="${categoryMap[detail.key]}" default="${detail.key}"/></span><c:out value="${detail.value}"/></li>
				</c:forEach>
				</ul>
			</td>
		</tr>
	</c:forEach>
	</tbody>
</table>

			</div>
		    </div>
		</td>
		<td style="width:50%;vertical-align:top;padding-left:10px;">
			<div class="portlet colors">
		  	<!-- BEGIN Category Title-->
			<div class="portlet-title">
		         <div class="caption"><i class="fa-home"></i><span><fmt:message key='Countbyusers'/></span></div>
		    </div>
		    <!-- END Category Title-->
			<div class="portlet-row">
<table class="dataTable table-striped table-hover table-border">
	<thead>
		<tr>
			<th><fmt:message key='UserID'/></th>
			<th><fmt:message key='count'/></th>
			<th>#</th>
		</tr>
	</thead>
	<tbody>
	<c:forEach var="user" items="${userStat}" varStatus="vt">
		<tr>
			<td><c:out value="${userMap[user.key]}" default="${user.key}"/></td>
			<td><c:out value="${user.value.count}"/></td>
			<td><a href="javascript:showDetail('user',<c:out value="${vt.index}"/>)"><fmt:message key='Detail'/></a></td>
		</tr>
		<tr id="user_<c:out value="${vt.index}"/>" style="display:none">
			<td colspan="3" style="padding-left:20px;">
				<ul style="list-style: none;margin:0px;padding:0px;">
				<c:forEach var="detail" items="${user.value.detailMap}">
					<li><span style="width:300px !important;display:inline-block;"><c:out value="${categoryMap[detail.key]}" default="${detail.key}"/></span><c:out value="${detail.value}"/></li>
				</c:forEach>
				</ul>
			</td>
		</tr>
	</c:forEach>
	</tbody>
</table>
		      	                  
			</div>
		    </div>
		</td>
	</tr>  
  </table>
</div>

</body>
<!-- END BODY -->
</html>