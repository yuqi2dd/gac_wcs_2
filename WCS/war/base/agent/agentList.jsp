<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model";
 %>
 <%@page contentType="text/html;charset=GBK" %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<script>

	var CATEGORY_T = "<c:out value="${thisObj.dsMeta.showName}" />";
 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}" />";
 	
 	//导出外包公司信息管理报表
 	function exportAgentList(){
 		var url = "<%=basePath%>base/blank.jsp?objectName=AgentInfomation&objectEvent=ExportAgentList";
		window.open(url);
 	}

	function getReturnData(){
		var rules = {
			formName:'form1',
			agentName:{minLength:0,maxLength:30,type:"string"}
		};
		validateForm(rules,"","");
	}
</script>

<div class="portlet-row">
	<form name="form1" id="form1" action="agentList.jsp?objectName=AgentInfomation&objectEvent=Query" method="post">
		<table class="dataTable table-striped table-hover table-border" >
			<tr>
				<td><!-- 外包公司名称 -->
					<label for="agentName"><fmt:message key="AgentName"/></label>
					<input type="text" name="agentName" id="agentName" style="width:200px;" value="<c:out value='${agentName }'/>"/>
				</td>
				<td><!-- 合作终止日期 -->
					<label for="partnerEndDate1"><fmt:message key="partnerEndDate"/></label>
					<input type="text" name="partnerEndDate1" id="partnerEndDate1" style="width:100px;" value="<c:out value='${partnerEndDate1 }'/>" class="Wdate" onfocus="WdatePicker({startDate:'%y-%M-%d',dateFmt:'yyyy-MM-dd'})"/>
					-
					<input type="text" name="partnerEndDate2" id="partnerEndDate2" style="width:100px;" value="<c:out value='${partnerEndDate2 }'/>" class="Wdate" onfocus="WdatePicker({startDate:'%y-%M-%d',dateFmt:'yyyy-MM-dd'})"/>
				</td>
				<td><!-- 外包类型 -->
					<label for="agentType"><fmt:message key="AgentType"/></label>
					<select id="agentType" name="agentType">
						<option value="" <c:if test="${agentType=='' }">selected</c:if>></option>
						<option value="ORA" <c:if test="${agentType=='ORA' }">selected</c:if>>ORA</option>
						<option value="OCA" <c:if test="${agentType=='OCA' }">selected</c:if>>OCA</option>
						<option value="OLF" <c:if test="${agentType=='OLF' }">selected</c:if>>OLF</option>
						<option value="OINF" <c:if test="${agentType=='OINF' }">selected</c:if>>OINF</option>
					</select>
				</td>
				<td><!-- 合作状态 -->
					<label for="partnerShip"><fmt:message key="partnerShip"/></label>
					<select id="partnerShip" name="partnerShip">
						<option value="" <c:if test="${partnerShip=='' }">selected</c:if>></option>
						<option value="合作中正常派案" <c:if test="${partnerShip=='合作中正常派案' }">selected</c:if>>合作中正常派案</option>
						<option value="合作中但暂停派案" <c:if test="${partnerShip=='合作中但暂停派案' }">selected</c:if>>合作中但暂停派案</option>
						<option value="其它情况暂停派案" <c:if test="${partnerShip=='其它情况暂停派案' }">selected</c:if>>其它情况暂停派案</option>
						<option value="已终止合作" <c:if test="${partnerShip=='已终止合作' }">selected</c:if>>已终止合作</option>
					</select>
				</td>
				<td><!-- 是否关键外包 -->
					<label for="isKey"><fmt:message key="isKey"/></label>
					<select id="isKey" name="isKey">
						<option value="" <c:if test="${isKey=='' }">selected</c:if>></option>
						<option value="Y" <c:if test="${isKey=='Y' }">selected</c:if>>Y</option>
						<option value="N" <c:if test="${isKey=='N' }">selected</c:if>>N</option>
					</select>
				</td>
			</tr>
			<tr>
				<td colspan="5"><!-- 一级排序 -->
					<fmt:message key="firstOrderField" />
					<select name="firstOrderField">
						<option value="" <c:if test="${firstOrder==''}">selected</c:if>></option>
						<option value="AGENT_NAME" <c:if test="${firstOrder=='AGENT_NAME'}">selected</c:if>><fmt:message key="AgentName"/></option>
						<option value="PARTNER_END_DATE" <c:if test="${firstOrder=='PARTNER_END_DATE'}">selected</c:if>><fmt:message key="partnerEndDate"/></option>
						<option value="AGENT_TYPE" <c:if test="${firstOrder=='AGENT_TYPE'}">selected</c:if>><fmt:message key="AgentType"/></option>
						<option value="PARTNER_SHIP" <c:if test="${firstOrder=='PARTNER_SHIP'}">selected</c:if>><fmt:message key="partnerShip"/></option>
						<option value="IS_KEY" <c:if test="${firstOrder=='IS_KEY'}">selected</c:if>><fmt:message key="isKey"/></option>
					</select>
					<select name="firstSort">
						<option value="DESC" <c:if test="${firstSort=='DESC'}">selected</c:if>><fmt:message key="DESC"/></option>
						<option value="ASC" <c:if test="${firstSort=='ASC'}">selected</c:if>><fmt:message key="ASC"/></option>
					</select>
					<input type="button" class="btn btnSmall colors" value="<fmt:message key='Query'/>" onclick="getReturnData()"/>
				</td>
			</tr>
		</table>
	</form>
</div>
<table class="dataTable table-striped table-hover table-border">
	<thead>
		<tr>
		    <th style="width: 120px">
		     <a class="btn blue" href="agentnew.jsp?objectName=AgentInfomation&objectEvent=PreAdd"><span class="fa-plus"></span>New</a>
		    </th>
	    <c:set var="_fields" value="${thisObj.dsMeta.visibleListableFields}" />
	    <c:forEach var="_hdr" items="${_fields}">
			<th style="font-weight:normal;"><c:out value="${_hdr.showName}" /></th>
		</c:forEach>
		</tr>
	</thead>
	<tbody>
    <c:set var="url" value="../userview/user-view.re?uid="/>
	<c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt">
		<tr>
			<td>
			<std:urlencode var="_pkValue" value="${_row[thisObj.dsMeta.pkField]}" />
			<a href="agentview.jsp?objectName=AgentInfomation&objectEvent=ViewDetail&agentId=<c:out value="${_pkValue}"/>"><fmt:message key="View" /></a>
			|
			<a href="agentupdate.jsp?objectName=AgentInfomation&objectEvent=PreUpdate&agentId=<c:out value="${_pkValue}"/>"><fmt:message key="Edit" /></a>
			|
			<a onclick="del();" href="agentList.jsp?objectName=AgentInfomation&objectEvent=Remove&agentId=<c:out value="${_pkValue}"/>"><fmt:message key="delete" /></a>
			
			</td>
		<c:forEach var="_hdr" items="${_fields}">
			<td >
				<c:out value="${_row[_hdr.name]}" />
			</td>	
		</c:forEach>
		</tr>
	</c:forEach>
</tbody>
</table>

<div class="form-actions">
		<input type="button"  value="<fmt:message key='exportAgentList'/>" class="btn blue" onclick="exportAgentList()" />
</div>
<%@ include file="/basepage/module/datalist_footer.jsp" %>

<script language = "javascript"> 
function del(){
if (!confirm("<fmt:message key="isDelete"/>")) {
            window.event.returnValue = false;
        }
  
}
</script>


