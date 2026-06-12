<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}" />";
 	
	var uploadFormAction;
	//window.onload = init();
	function init() {
		var caseId = '<c:out value="${caseId}"/>';
		var contractNo = '<c:out value="${contractNo}"/>';
		uploadFormAction = "AttachmentList.jsp?objectName=Attachment&objectEvent=Upload&caseId="+caseId+"&contractNo="+contractNo;
		uploadform.action = uploadFormAction;
	}
	function validateFile(){
		 var isIE = /msie/i.test(navigator.userAgent) && !window.opera;
		var typ = document.uploadform.atmtType.value;
		var filePath = document.uploadform.file1.value;
		document.getElementById("fileName").value = filePath;
		if(typ==false) {
			alert('<fmt:message key="Attachment.Upload.TypValidMsg" />');
			return;
		} else if(filePath==false) {
			alert('<fmt:message key="Attachment.Upload.FileValidMsg" />');
			return;
		}
		if('0021'==typ && '.pdf'!=filePath.trim().toLowerCase().substring(filePath.lastIndexOf('.'),filePath.lenth)){
			alert('<fmt:message key="PBOC.Type.Only.PDF" />');
			return;
		}
		var fileSize = 0;
		if (isIE && !document.uploadform.file1.files) {
			try{
	      		var fileSystem = new ActiveXObject("Scripting.FileSystemObject");
	      }catch(e){  
    			alert('<fmt:message key="addToTrustedSite" />!'); 
   			} 
	      var file = fileSystem.GetFile (filePath);
	      fileSize = file.Size;
	    } else {
	     fileSize = document.uploadform.file1.files[0].size;
	     }
	     var size = fileSize / 1024 / 1024;
	     if(size>15){
	      alert("File size more than 15 M");
	      return;
	     }
	     if(filePath.lastIndexOf('\\') > 0){
	     	filePath = filePath.substring(filePath.lastIndexOf('\\')+1,filePath.length);
	     }
		uploadform.action = uploadFormAction + "&atmtType=" + uploadform.atmtType.value+"&realName="+escape(encodeURIComponent(filePath));
		var confirmResult = window.confirm('<fmt:message key="Attachment.Upload.ConfirmMsg" />');
		if(confirmResult) {
			uploadform.submit();
		}
		uploadform.reset();
	}
	
		function getReturnData(rDiag){
		form1.submit();
		rDiag.type="SUBMIT"; 

	}
</script>
<c:set var="caseId" value="${param['caseId']}"/>
	<table width="100%" border="0">
		<tr VALIGN="top" height=30>
			<td VALIGN="top" height="10">
				<table width="100%" border="0">
					<tr>
			         	<td>
			         		<fmt:message key="Attachment.Upload" />
			        	</td>	                	
			        </tr>
			        <tr>
			         	<td align="right">
			         		<form name="uploadform" method="post" enctype="multipart/form-data" target="listFrame" >

								<c:if test="${error == 'Y'}">
									<font color="red"><fmt:message key="duplicateFile"/></font>
								</c:if>
								<table border="0" width="100%" cellpadding="2" cellspacing="1" align="center">
									<tr>
										<td>
											<div align="center">
												<span>
													<font color="red">*</font>
													<fmt:message key="Attachment.Type" />
												</span>
											</div>
										</td>
										<td>
											<select id="atmtType" name="atmtType" >
												<option value="">
												</option>
					   							 <c:forEach items="${atmttyplist}" var="row">
					   							 	<option value="<c:out value="${row['ID']}"/>">
					   							 		<c:out value="${row['VALUE']}" />
					   							 	</option>
					   							</c:forEach>
											</select>
										</td>
										<td>
											<div align="center">
												<span>
													<font color="red">*</font>
													<fmt:message key="Attachment.FileSelect" />
												</span>
											</div>
										</td>
										<td>
											<input type="hidden" name="fileName" id="fileName" value="">
											<input name="file1" id="file1" type="file" size="40" />
											<input type="button" name="Submit" value="<fmt:message key='Upload'/>" onclick="validateFile();"/>
							
										</td>
									</tr>
								</table>
								</form>
			            </td>	                	
			        </tr><%--
			        <tr>
			         	<td>
			         		<img src="<%=basePath%>base/images/common/titledot.gif" width="9" height="6" hspace="10" align="absmiddle">
			         		<fmt:message key="Attachment.List" />
			        	</td>	                	
			        </tr>
			        --%><tr>
			        	<td>
					        <iframe marginWidth="0" marginheight="0" frameborder="0"
					    		src="<%=basePath%>collection/cases/actions/AttachmentList.jsp?objectName=Attachment&objectEvent=Attachment&caseId=<c:out value='${caseId}'/>";
						 		width="100%" height="560" scrolling="auto" name="listFrame" id="listFrame" >
						 	</iframe>
					 	</td>
				 	</tr>
				</table>
			</td>
		</tr>
	</table>
<form id="form1" name="form1"   action="<%=basePath%>collection/cases/actions/AttachmentInfo.jsp?objectName=Attachment&objectEvent=ConfirmClose" method="post">
<input type="hidden"  name="caseId" value="<c:out value="${caseId}"/>"/>
</form>	
	
<script>
      jQuery(document).ready(function() {    
         var t = "<c:out value="${type}"/>";
         if(t=="saved"){
         	parent.closeDialog();
         }
      });
init();

</script>


<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>