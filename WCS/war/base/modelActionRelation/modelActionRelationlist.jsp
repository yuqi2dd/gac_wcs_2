 <%@page contentType="text/html;charset=GBK" %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<script>
	$(function(){
		
		var status;
	　	var url = "<%=basePath%>base/ajax.jsp?objectName=ModelActionRelation&objectEvent=GetAuthorizationGateStatus";
		$.ajax({
			  type: 'POST',
			  url: url,
			  async:false,
			  success: function(result){
				  status=result.trim();
			}
		});
		  var select = document.getElementById("authorization_gate");  
		  for (var i = 0; i < select.options.length; i++){
		  if (select.options[i].value==status){  
			  select.options[i].selected = true;  
			  break;  
		  }  
		 }
	}); 

 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}" />";
 	function search(){
 		var model_action_relation_searchid=$('#query_model_id').val();
 		var model_action_relation_userid=$('#model_action_relation_userid').val();
 		var model_action_relation_updatedate=$('#model_action_relation_updatedate').val();
 		
 		window.location.href='modelActionRelationlist.jsp?objectName=ModelActionRelation&objectEvent=Query'
 				+'&model_action_relation_searchid='+model_action_relation_searchid
 				+'&model_action_relation_userid='+model_action_relation_userid
 				+'&model_action_relation_updatedate='+model_action_relation_updatedate;
 	}
 	
 	function changeAuthorizationStatus(){
 		var url = "<%=basePath%>base/ajaxpage.jsp?objectName=ModelActionRelation&objectEvent=ChangeAuthorizationGateStatus";
 		var data={
 				authorizationStatus: $('#authorization_gate').val()
 		};
 		$.ajax({
			  type: 'POST',
			  url: url,
			  data:data,
			  async:false,
			  success: function(result){
					  alert(result.trim());
			}
		});
 	}
</script>
<b><font color="#FF0000">权限控制开关状态：</font></b>
<select id='authorization_gate'>
	<option value='Y'>Y</option>
	<option value='N'>N</option>
</select>
<input type='button' value='修改开关状态' onclick='changeAuthorizationStatus()'></input>
<br/>
<br/>
<fmt:message key="ModelName"/>
&nbsp;:&nbsp;
<select id='query_model_id'>
	<option></option>
	<c:forEach items='${model_id_name_li}' var='item'>
		<option value='<c:out value="${item.id}"/>' <c:if test='${item.id==model_action_relation_searchid}'>selected='selected'</c:if>><c:out value='${item.value}'></c:out></option>
	</c:forEach>
</select>
<fmt:message key="updateUserId"/>
&nbsp;:&nbsp;
<input type='text' id='model_action_relation_userid' value="<c:out value='${model_action_relation_userid}'/>"></input>
<fmt:message key="updateDt"/>
&nbsp;:&nbsp;
<input id="model_action_relation_updatedate" name="model_action_relation_updatedate" value="<c:out value="${model_action_relation_updatedate}"/>" onfocus="WdatePicker({dateFmt:'yyyy-MM-dd'})" class="Wdate" type="text" />
&nbsp;&nbsp;<input type='button' value='查询' onclick="search()"></input>
<table class="dataTable table-striped table-hover table-border">
	<thead>
		<tr>
	    <c:set var="_fields" value="${thisObj.dsMeta.visibleListableFields}" />
	    <c:forEach var="_hdr" items="${_fields}">
			<th><c:out value="${_hdr.showName}" /></th>
		</c:forEach>
			<th style="width:100px;">
		    	<a class="btn green" href="modelActionRelationnew.jsp?objectName=ModelActionRelation&objectEvent=PreAdd"><span class="fa-plus"></span>New</a>
		    </th>
		</tr>
	</thead>
	<tbody>
    <c:set var="url" value="../userview/user-view.re?uid="/>
	<c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt">
		<tr>
		<c:forEach var="_hdr" items="${_fields}">
			<div title="<c:out value="${_row[_hdr.name]}" />">
					<c:choose>
					<c:when test="${_hdr.name=='modelId'}">
						<td><c:out value="${_row['modelName']}"/></td>
					</c:when>
					<c:when test="${_hdr.name=='updateTime'}">
						<td><fmt:formatDate value="${_row[_hdr.name]}" pattern="yyyy-MM-dd HH:mm:ss" /></td>
					</c:when>
					<c:otherwise>
						<td><c:out value="${_row[_hdr.name]}" /></td>
					</c:otherwise>
				</c:choose>
				</div>
			</td>
		</c:forEach>
			<td>
			<std:urlencode var="_pkValue" value="${_row[thisObj.dsMeta.pkField]}" />
			<%-- <a href="modelview.jsp?objectName=Model&objectEvent=ViewDetail&modelId=<c:out value="${_pkValue}"/>"><fmt:message key="View" /></a>
			| --%>
			<a href="modelActionRelationupdate.jsp?objectName=ModelActionRelation&objectEvent=PreUpdate
				&modelId=<c:out value="${_row['modelId']}" />
				&jsp=<c:out value="${_row['jsp']}" />
				&action=<c:out value="${_row['action']}" />
				&method=<c:out value="${_row['method']}" />"><fmt:message key="Edit" /></a>
			|
			<a href="javascript:if(confirm('确实要删除该内容吗?'))location='modelActionRelationlist.jsp?objectName=ModelActionRelation&objectEvent=Delete
				&modelId=<c:out value="${_row['modelId']}" />
				&jsp=<c:out value="${_row['jsp']}" />
				&action=<c:out value="${_row['action']}" />
				&method=<c:out value="${_row['method']}" />'"><fmt:message key="Delete" /></a>
			</td>
		</tr>
	</c:forEach>
</tbody>
</table>
<%@ include file="/basepage/module/datalist_footer.jsp" %>