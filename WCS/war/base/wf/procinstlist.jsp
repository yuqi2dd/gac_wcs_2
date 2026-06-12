<%@ page language="java" import="java.util.*" pageEncoding="GBK"%>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<fmt:setLocale value='zh_CN'/>
<script>

 	var TABLE_NAME = "<fmt:message key="approvalList"/>";
	function checkAll(obj,target){
		var val = obj.checked;
		var selIndex = document.getElementsByName(target);
		var sel = false;
		for(var i=0;i<selIndex.length;i++){
			selIndex[i].checked = val;
		}
	}

	function approve(){
		var chk = document.getElementsByName("procInstIdList");
		var chkStatus=false;
		for(var i=0;i<chk.length;i++){
			if(chk[i].checked ==true){
				chkStatus=true;
			}
		}
		if(chkStatus==true){
			var url = "<%=basePath%>base/waiveOff/import/preApproveWaiveOff.jsp?objectName=FeeWaiveoff&objectEvent=PreBatchWaiverImportApprove";
			form1.action = url;
			form1.submit();
		}
		else{
			alert("请至少勾选一条审批件");
		}
	}

	function exportFile(){
		var applyMan = $("#applyMan").val();
		var createTime = $("#createTime").val();
		var url = "<%=basePath%>base/blank.jsp?objectName=FeeWaiveoff&objectEvent=ExportByCondition&applyMan=" + applyMan +"&createTime=" + createTime;
		window.open(url);
	}

</script>

<c:if test="${isImport=='Y'}">
	<table class="dataTable table-striped table-hover table-border">
		<tbody>
		<tr>
			<td align="left">
				<input type="button" id="batchApprove" class="btn btnSmall colors" value="批量审批选中审批件" onclick="approve()"/>
			</td>
			<td align="right">
				申请人：
				<select id="applyMan" name="applyMan">
					<option></option>
					<c:forEach items="${applyManList}" var="rec">
						<option value="<c:out value="${rec.userId}"/>" <c:if test="${applyMan==rec.userId}">selected</c:if>><c:out value="${rec.userNameCn}"/></option>
					</c:forEach>
				</select>
				申请时间：<input type="text" name="createTime" id="createTime" style="width:100px;" value="<c:out value='${createTime }'/>" class="Wdate" onfocus="WdatePicker({startDate:'%y-%M-%d',dateFmt:'yyyy-MM-dd',maxDate:'%y-%M-#{%d+180}'})"/>
				<input type="button" id="export" class="btn btnSmall colors" value="导出报表" onclick="exportFile()"/>
			</td>
		</tr>
		</tbody>
	</table>
	<BR>
</c:if>


<form name="form1" action="accountexportlist.jsp?objectName=WriteOff&objectEvent=PreExportAccount" method="post">
<table class="dataTable table-striped table-hover table-border">
	<thead>
		<tr>
			<c:if test="${isImport=='Y'}">
				<th style="width:30px;"><input type="checkbox" class="noBorder" value="1" onclick="checkAll(this,'procInstIdList');" /></th>
			</c:if>
			<th>#</th>
			<th><fmt:message key="title"/></th>
			<th><fmt:message key="contractNo"/></th>

			<c:choose>
				<c:when test="${isImport=='Y'}">
					<th>修正金额</th>
					<th><fmt:message key="applyMan"/></th>
				</c:when>
				<c:otherwise>
					<th><fmt:message key="applyMan"/></th>
					<th><fmt:message key="memo"/></th>
				</c:otherwise>
			</c:choose>
			<th><fmt:message key="createDate"/></th>
			<th><fmt:message key="lastApproveDate"/></th>
		</tr>
	</thead>
	<tbody>
	<c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt">
		<tr>
			<std:urlencode var="_pkValue" value="${_row[thisObj.dsMeta.pkField]}" />
			<c:if test="${isImport=='Y'}">
				<td><input type="checkbox" id="<c:out value="${_pkValue}"/>" name="procInstIdList" value="<c:out value="${_pkValue}"/>"></td>
			</c:if>
			<td>
			<a href="<%=basePath%><c:out value="${procDefMap[_row.procDefKey].approveUrl}"/>&procInstId=<c:out value="${_pkValue}"/>&isImport=<c:out value="${isImport}"/>"><fmt:message key="View" /></a>
			</td>
			<td><c:out value="${_row.title}"/></td>
			<td><c:out value="${_row.contractNo}"/></td>

			<c:choose>
				<c:when test="${isImport=='Y'}">
					<td><c:out value="${_row.memo}"/></td>
					<td><c:out value="${_row.applyMan}"/></td>
				</c:when>
				<c:otherwise>
					<td><c:out value="${_row.applyMan}"/></td>
					<td><c:out value="${_row.memo}"/></td>
				</c:otherwise>
			</c:choose>
			<td><c:out value="${_row.createDate}"/></td>
			<td><c:out value="${_row.lastApproveDate}"/></td>
		</tr>
	</c:forEach>
</tbody>
</table>
</form>
<%@ include file="/basepage/module/datalist_footer.jsp" %>