<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Workbench Collection System Home</title>
	<%@ include file="/basepage/header.jsp" %>
	<script>
	var TABLE_NAME = "<fmt:message key='collectionCaseQuery'/>";
	jQuery(function(){
		var days=$("#days").val();
		$("#entrustmentSet").click(function() {
			var chkids = ""
			var flag = false;
			var users = "";
			$(":checkbox").each(function() {
				if ($(this).attr("checked") == "checked") {
					if($(this).attr("alt")=="Y"){
						flag = true;
					}else{
						chkids +=$(this).val()+",";
						users +=$(this).attr("title")+",";
					}
				}
			});
			if(flag){
				alert("<fmt:message key='entrustmentError'/>");
			}
			else if(chkids==""){
				alert("<fmt:message key='entrustmentSelect'/>");
			}else{
				var params = "&taskid="+chkids+"&users="+users;
				openWin("entrustment",params);
			}
		});
		$("#entrustmentCancel").click(function() {
			var chkids = ""
			var flag = false;
			$(":checkbox").each(function() {
				if ($(this).attr("checked") == "checked") {
					if($(this).attr("alt")=="Y"){
						chkids +=$(this).val()+",";
					}else{
						flag = true;
					}
				}
			});
			if(flag){
				alert("<fmt:message key='entrustmentCancelError'/>");
			}
			else if(chkids==""){
				alert("<fmt:message key='entrustmentCancelSelect'/>");
			}else{
				if (confirm("<fmt:message key='sureEntrustmentCancel'/>")) {
					var params = "&taskid="+chkids;
					var url = "entrustmentlist.jsp?objectName=TaskEntrustment&objectEvent=EntrustmentCancel"
					window.location = url+params;
		        }
			}
		});
			
	$("#categoryList").hover(function(){
		$(this).addClass("selected");
		$(this).children("a:eq(0)").addClass("h2-tit");
		$(this).children("ul").show();
	},function(){
		$(this).removeClass("selected");
		$(this).children(".tit").removeClass("h2-tit");
		$(this).children("ul").hide();
	})

})

function openWin(name,params){
	parent.showDialog(window,600,300,name,"base/entrustment/entrustmentset.jsp?objectName=TaskEntrustment&objectEvent=PreEntrustment"+params);
}

function goTaskPage(rownum,taskId,caseId,categoryId,contractNo,contractId)
{
	var url = "../task/taskview.jsp?objectName=TaskManager&objectEvent=QueryTask&taskQueue=entrustment"
    window.location = url + "&taskId="+taskId +"&caseId="+caseId+ "&rownum="+rownum
    	+ "&categoryId="+categoryId +"&contractNo="+contractNo+"&contractId="+contractId;
}
	
function goPage(taskId,caseId,categoryId)
{
	var url = "taskview.jsp?objectName=TaskManager&objectEvent=QueryTask"
    window.location = url + "&taskId="+taskId +"&caseId="+caseId + "&categoryId="+categoryId;
}
	</script>
</head>
<!-- END HEAD -->
<!-- BEGIN BODY -->
<body>
<div class="page-content" style="padding:0px;">
  <!-- BEGIN portlet -->
  <div class="portlet colors">
  	<!-- BEGIN Category Title-->
	<div class="portlet-row">
         <div class="CategoryTree">
         	<ul>
				<li id="categoryList">
					<a href="#" class="tit"><c:out value="${taskCategory.taskCategoryNameCn}"/></a>
					<ul>
				<c:forEach var="cat" items="${categoryCount}" varStatus="vt">
						<li><a href="<%=basePath%>base/task/tasklist.jsp?objectName=TaskManager&objectEvent=QueryTaskList&taskCategoryId=<c:out value="${cat['task_category_id']}" />"><c:out value="${cat['task_category_name_cn']}" /></a><i>(<c:out value="${cat['taskcount']}" />)</i></li>
				</c:forEach>
					</ul>
				</li>
			</ul>
         </div>
    </div>
    <!-- END Category Title-->
	<div class="portlet-row">
    <!-- TASK LIST BEGIN -->                    
    <c:set var="_fields" value="${thisObj.dsMeta.visibleListableFields}" />
	<table class="dataTable table-striped table-hover table-border" >
		<thead>
			<tr>
			    <th style="font-weight:normal;font-size:12px;">#</th>
		   	<c:forEach var="_hdr" items="${_fields}">
				<th style="font-weight:normal;font-size:12px;"><c:out value="${_hdr.showName}" /></th>
			</c:forEach>
			</tr>
		</thead>
		<tbody>
    	<c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt">
			<tr>
				<td width=30 height=25 align="center">
					<a href="javascript:goTaskPage('<c:out value="${_row.rownum}" />','<c:out value="${_row.taskId}" />','<c:out value="${_row.caseId}" />','<c:out value="${_row.taskCategoryId}" />','<c:out value="${_row.contractNbr}" />','<c:out value="${_row.contractId}" />')">
						<fmt:message key="doTask"/>
					</a>
				</td>
			<c:forEach var="_hdr" items="${_fields}">	
				<td>
					<div align="center">
						<%@ include file="/base/std/field_list_viewer.inc"%>
					</div>
				</td>				
			</c:forEach>
			</tr>
		</c:forEach>
		</tbody>
	</table>
    <!-- TASK LIST END -->    
	</div>
	<!-- Pager bat BEGIN -->
    <div class="portlet-row page-bar">
         <%@ include file="/basepage/module/datalist_footer.jsp" %>
    </div>
    <div class="form-actions nobg fluid">                           
</div>
	<!-- Pager bat END -->
    <!-- END PAGE -->
   </div>
</div>
   <!-- END CONTAINER -->
      <script>
      jQuery(document).ready(function() {    
      
         //$("#category_title").text(CATEGORY_T);
      });
   </script>
</body>
<!-- END BODY -->
</html>
    
