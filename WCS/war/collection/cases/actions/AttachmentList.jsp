<%
 	String TABLE_COLOR= "green"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

 	//var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}" />";
 	var TABLE_NAME = "<fmt:message key="attachmentList" />";
 	
function NextPage(totalpage,curpage){
    if(totalpage==0||curpage==-1||totalpage==curpage)
      {
        //alert("It is already the last page!");
        alert(Message.getMessage('LastPage'));
        return false;
      }
   return true;
}
function PreviousPage(totalpage,curpage){
   if(totalpage==0||curpage==-1||curpage==1)
     {
      //alert("It is already the first page!");
      alert(Message.getMessage('FirstPage'));
      return false;
      }
 
   return true;
}
function deleteRow(url){
  if(confirm(Message.getMessage('DeleteConfirm')))
     window.location.replace(url);
}
function GotoPage(totalpase,curpage){
   var cp=document.getElementById('moveToPage').value;
   var cmp=/^[-\+]?\d+(\.\d+)?$/;
   if(!cmp.test(cp))
   {
    alert(Message.getMessage("pageNumError")) ;
    return false;
    }
   if(totalpase<cp||cp<1)
      {
       alert(Message.getMessage("pageNumError")) ;
       return false;
      }
    else if(curpage==cp)
    {
      return false;
    }
    else
     return true;
}

function goPage(pageURL,taskId,otherParams)
{
   var str;
   var virtualFlag='<c:out value="${virtualFlag}" />';
   var locationStr=pageURL+"&virtualFlag="+virtualFlag;
   if(locationStr==null||locationStr.length==0)
    {   
         locationStr=str+taskId;
         window.parent.content.location=locationStr;
         return;   
    }
   //locationStr="<%=basePath%>aps/FirstInput/FirstInput.jsp?objectName=ApsCase&objectEvent=FirstInputDetail";
   if(taskId!=null&&taskId.length>0)
      locationStr=locationStr+"&taskId="+taskId;
   if(otherParams!=null&&otherParams.length>0)
     locationStr=locationStr+"&"+otherParams;
    // alert(locationStr);
   if(locationStr==null||locationStr.length==0)
       locationStr=str+taskId;
       //alert(locationStr);
     //window.parent.content.location=locationStr;
     window.parent.location=locationStr;
}

function checkUnselect() {
	var caseIds = document.getElementsByName("chooseCaseId");
	//var check = document.getElementById("selectAll");
	var checkBoxs = 0;
	for (i=0;i<caseIds.length;i++) {
		if (caseIds[i].checked) {
			checkBoxs++;
			continue;
		}
	}
	if (checkBoxs == caseIds.length || checkBoxs == 0) {
			check.checked = !check.checked;
	}
}

</script>

<input type="hidden" id="caseId" name="caseId" value='<c:out value="${caseId }"/>'>
<c:set var="_fields" value="${thisObj.dsMeta.visibleListableFields}" />
<table class="dataTable table-striped table-hover table-border">
	<thead>
		<tr>
		    <th>
		    </th>
		    <c:forEach var="_hdr" items="${_fields}">
					<th><c:out value="${_hdr.showName}" /></th>
			</c:forEach>
		</tr>
	</thead>
	
	<tbody>
   <c:forEach var="_row" items="${thisObj.pager.pageData}"	varStatus="vt">
		<c:set var="updFlage" value="0" />
		<tr>
			<c:forEach var="_hdr" items="${_fields}">
				<c:if test="${_hdr.name == 'stage' }" >
					<c:if test="${_row[_hdr.name]!='C'}" >
						<c:set var="updFlage" value="1" />
					</c:if>
				</c:if>
				<c:if test="${_hdr.name == 'caseId' }" >
					<c:set var="caseId" value="${_row[_hdr.name]}" />
				</c:if>
				<c:if test="${_hdr.name == 'uploadUserId' }" >
					<c:set var="uploadUserId" value="${_row[_hdr.name]}" />
				</c:if>
				<c:if test="${_hdr.name == 'atmtType' }" >
					<c:set var="atmtType" value="${_row[_hdr.name]}" />
				</c:if>

			</c:forEach>
				<c:set var="atmtId" value="${_row['atmtId'] }" />
			<c:set var="fileType" value="${_row['fileType'] }" />
			<td>
				<c:choose>
					<c:when test="${uploadUserId == 'system'}">
						<a href="<%=basePath%>collection/cases/actions/imsAttachFrame.jsp?objectName=Attachment&objectEvent=ShowImsAttachFrame&atmtId=<c:out value="${atmtId }"/>" target="blank" >
							<fmt:message key="view" />
						</a>
					</c:when>
					<c:otherwise>
						<c:if test="${uploadUserId==sessionScope.username or isDownload == 'T' }">
							<c:if test="${atmtType =='0021' and (pcUserOrOutSr!='pcUserOrOutSr' or uploadUserId==sessionScope.username)}">
								<a href="<%=basePath%>collection/cases/actions/pdf/viewAttachmentPdf.jsp?objectName=Attachment&objectEvent=TransferToPdf&atmtId=<c:out value="${atmtId }"/>" target="blank" >
									<fmt:message key="view" />
								</a>
							</c:if>
							<c:if test="${atmtType =='0030' and (pcUserOrOutSr!='pcUserOrOutSr' or uploadUserId==sessionScope.username)}">
								<a href="<%=basePath%>base/blank.jsp?atmtId=<c:out value="${atmtId }"/>&objectName=Attachment&objectEvent=Download" target="blank" >
									<fmt:message key="downLoad" />
								</a>
							</c:if>
							<c:if test="${atmtType !='0021' and atmtType !='0030' }">
								<c:choose>
								<c:when test="${isOnlyView == 'T' and uploadUserId!=sessionScope.username}">
									<c:choose>
										<c:when test="${fileType == 'rar' or fileType == 'zip'}">
											<a href="<%=basePath%>collection/cases/actions/imsAttachFrame.jsp?objectName=Attachment&objectEvent=ShowImsAttachFrame&atmtId=<c:out value="${atmtId}"/>&fileType=<c:out value="${fileType}"/>" target="blank" >
												<fmt:message key="view" />
											</a>
										</c:when>
										<%--<c:when test="${fileType == 'pdf' or fileType == 'doc' or fileType == 'docx' or fileType == 'txt'}">
											<a href="<%=basePath%>collection/cases/actions/pdf/viewAttachmentPdf.jsp?objectName=Attachment&objectEvent=TransferToPdf&atmtId=<c:out value="${atmtId }"/>" target="blank" >
												<fmt:message key="view" />
											</a>
										</c:when>--%>
										<c:otherwise>

										</c:otherwise>
									</c:choose>
								</c:when>
								<c:otherwise>
									<a href="<%=basePath%>base/blank.jsp?atmtId=<c:out value="${atmtId }"/>&objectName=Attachment&objectEvent=Download" target="blank" >
										<fmt:message key="downLoad" />
									</a>
								</c:otherwise>
								</c:choose>
							</c:if>
						</c:if>
					</c:otherwise>
				</c:choose>
				<c:if test="${uploadUserId==sessionScope.username}">
						|<a href="AttachmentList.jsp?atmtId=<c:out value="${atmtId }"/>&caseId=<c:out value="${caseId }"/>&objectName=Attachment&objectEvent=Delete" onclick="return window.confirm('<fmt:message key="Attachment.Delete.ConfirmMsg" />');" target="listFrame">
								<fmt:message key="Delete" />
						</a>
				</c:if>
					</td>
				<c:forEach var="_hdr" items="${_fields}">
						<td>
						<%@ include file="/base/std/field_list_viewer.inc"%>
						</td>
			</c:forEach>
		</tr>
	</c:forEach>
</tbody>
</table>
<%@ include file="/basepage/module/datalist_footer.jsp" %>

