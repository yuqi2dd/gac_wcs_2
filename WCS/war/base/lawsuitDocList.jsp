<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE html PUBLIC "-//W3C//DTD XHTML 1.0 Strict//EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-strict.dtd">

<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<%@ include file="/basepage/header.jsp" %>
	<script language="javascript">
		function exportDoc(docType){
				var url = "<%=basePath%>base/blank.jsp?objectName=LawsuitExport&objectEvent=ExportDoc&caseId="
					+"<c:out value="${param['caseId']}"/>&type=";
				window.open(url + docType);
		}
		
		function exportDocBatch(obj){
		      var number =0;
		      var docType ;
		      var sendData='';
		      var checkboxObjs=document.getElementsByName("_check_box_");
	          for(var i=0;i<checkboxObjs.length;i++){
	               var obj=checkboxObjs[i];
	               if(obj.checked){
	                   docType = obj.value;
	                   number = number +1;
	                   sendData =sendData+obj.value+";";    
	               }           
	       }
	       
	       if(number ==0){
	           return;
	       }
	       else if(number ==1){
	            var url = "<%=basePath%>base/blank.jsp?objectName=LawsuitExport&objectEvent=ExportDoc&caseId="
					+"<c:out value="${param['caseId']}"/>&type=";
				window.open(url + docType);
	       }else{
	      
	            var url = "<%=basePath%>base/blank.jsp?objectName=LawsuitExport&objectEvent=ExportDocBatch&caseId="
					+"<c:out value="${param['caseId']}"/>&type=";
				window.open(url + sendData);
	       }
	          
	          
		}
		
	function selectAllCheckBox(obj){
	   
         var checkboxObjs=document.getElementsByName("_check_box_");
	     for(var i=0;i<checkboxObjs.length;i++){
	         checkboxObjs[i].checked=true;     
	     }
	}
	function deSelectAllCheckBox(obj){
        var checkboxObjs=document.getElementsByName("_check_box_");
	    for(var i=0;i<checkboxObjs.length;i++){
	         checkboxObjs[i].checked=false;
	    }
	}
	</script>
</head>

<body>
	<form name="form1" method="post">
	   <input type="hidden" name="sendData" value="">
	   <table width="100%">
   	      <tr>
   	          <td align="right">
   	              <input type="radio" class="noBorder" name="selectAll" value="_all" onclick="selectAllCheckBox(this)"/><fmt:message key='SelectAll'/>
   	              <input type="radio" class="noBorder" name="selectAll" value="_cancel" onclick="deSelectAllCheckBox(this)"/><fmt:message key='Cancel'/><fmt:message key='SelectAll'/>
   	              <input type="button" id="batchTag" value="ÅúÁ¿ÏÂÔØ" class="Button" onclick="exportDocBatch(this)"/>
   	          </td>
   	      </tr>
       </table>
		<input type="hidden" name="caseId" value="<c:out value="${param['caseId']}"/>"/>
		<table class="dataTable table-striped table-hover table-border">
			<tbody>
				<c:set var="sn" value="1"/>
				<c:forEach var="typ" items="${docTypeList}">
					<tr>
						<td><c:out value="${sn}"/></td>
						<td ><c:out value="${typ.value}"/></td>
						<td><input type="checkBox" name="_check_box_" 
			                  id="<c:out value='${typ.key}'/>" value="<c:out value='${typ.key}'/>" class="noBorder" />
			            </td>     
						<td><a href="javascript:exportDoc('<c:out value="${typ.key}"/>')"><fmt:message key="downLoad"/></a></td>
					</tr>
					<c:set var="sn" value="${sn+1}"/>
				</c:forEach>
			</tbody>
		</table>
	</form>
</body>

</html>