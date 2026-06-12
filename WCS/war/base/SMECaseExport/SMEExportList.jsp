<%@ include file="/basepage/module/datalist_header.jsp" %>
<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model";
 %>

<script>

 	var TABLE_NAME = "<fmt:message key="exportCaseQuery"/>";
 	
 	var selectValue;
function selectAllCheckBox(obj){
   
     if(obj.checked){
          selectValue=obj.value;
          var checkboxObjs=document.getElementsByName("_check_box_");
	     for(var i=0;i<checkboxObjs.length;i++){
	         checkboxObjs[i].checked=true;
	        // form1.sendData.value=form1.sendData.value+obj.id+":"+obj.value;      
	    }
     }
}
function deSelectAllCheckBox(){
		selectValue=null;
       var checkboxObjs=document.getElementsByName("_check_box_");
	   for(var i=0;i<checkboxObjs.length;i++){
	         checkboxObjs[i].checked=false;
	    }
}

function showSuccess(){
  //alert(Message.getMessage("OperationSuccess")) ;
  document.getElementById("addTag").disabled=false;
  deSelectAllCheckBox();
  showWait(false);
}

function formURLForExport(ExportType){
		 var url="<%=basePath%>base/blank.jsp?objectName=CaseInfoExport&objectEvent=ExportSMEInfo";
		 return url;
}

function setData(){
	
	   var checkboxObjs=document.getElementsByName("_check_box_");
	   var caseIds=new Array();
	   for(var i=0;i<checkboxObjs.length;i++){
	      var obj=checkboxObjs[i];
	      if(obj.checked)
	         /* form1.sendData.value=form1.sendData.value+obj.value+";";  
	         alert(form1.sendData.value); */
	         caseIds.push(obj.value);
	   }
	   return caseIds;
}

function showWait(show)
{
		if(show)
		{
			document.getElementById("wait").style.visibility ="visible";
			document.getElementById("wait").style.cursor = "wait";
		}
		else
		{
			document.getElementById("wait").style.visibility = "hidden";
		}
}	

function exportExcel(buttonObj){

	var sendDataValue = setData();
    //var reasonId=form1.reasonId.value;
    if(selectValue!='_page' && selectValue!='_all'&&(sendDataValue==null||sendDataValue==''))
           return ;
   // showWait(true);
   // buttonObj.disabled=true;

    var url=formURLForExport("txt");
 	var windowFeatures = "resizable=yes,width=450px,height=90px,toolbar=no,directies=no,location=no,menubar=no";
      if(sendDataValue!=null&&sendDataValue!=''&&selectValue!='_all'){
           url=url+"&sendData="+sendDataValue;
        }
      if(selectValue!=null){
         url=url+"&selectAll="+selectValue;
      }
    document.form1.target="_blank";
	document.form1.action=url;
	form1.submit();   
}

function goPage(caseId,contractNo)
	{
		var url = "<%=basePath%>base/collectionCaseQuery/caseview.jsp?objectName=SMECase&objectEvent=CaseView";
	    window.location = url + "&caseId="+caseId +"&contractNo="+contractNo;
	}	
</script>
<form name="form1" id="form1" method="post">
 <table width="100%">
   	   <tr>
   	   <input type="radio" class="noBorder" name="selectAll" value="_all" onclick="selectAllCheckBox(this)"/><fmt:message key='SelectAll'/>
   	   <input type="radio" class="noBorder" name="selectAll" value="_cancel" onclick="deSelectAllCheckBox(this)"/><fmt:message key='Cancel'/><fmt:message key='SelectAll'/></td>
   	    <input type="hidden" name="sendData" value="">
   	    <td align="right">
   	    &nbsp;&nbsp;
   	    <input type="button" id="addTag" value="<fmt:message key='export'/>" class="Button" onclick="exportExcel(this)"/>
   	    </td>
   	   </tr>
</table>
</form>
<%@ include file="/basepage/module/datalist_footer.jsp" %>
<table class="dataTable table-striped table-hover table-border">
	<thead>
		<tr>
		    <th style="width: 120px">		    
		    </th>
	    <c:set var="_fields" value="${resultFields}" />
	    <c:forEach var="_hdr" items="${resultFields}" begin="1">
			<th ><fmt:message key="${_hdr}"/></th>
		</c:forEach>
		</tr>
	</thead>
	<tbody>
    <c:set var="url" value="../userview/user-view.re?uid="/>
	<c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt">
		<tr>
			<td>
			<std:urlencode var="_pkValue" value="${_row[thisObj.dsMeta.pkField]}" />
			<input type="checkbox" name="_check_box_" id="<c:out value="${_row[CASE_ID]}"/>" value="<c:out value="${_row['CASE_ID']}"/>" class="noBorder" />
			<a href="javascript:goPage('<c:out value="${_row['CASE_ID']}" />','<c:out value="${_row['CONTRACT_NO']}" />')"><fmt:message key="View" /></a>
			</td>
		<c:forEach var="_hdr" items="${_row}" varStatus="rowLine" begin="1">		
	 	<c:if test="${rowLine.index>=0}">
		  <td style="word-break:break-all;word-wrap:break-word;">
		  <c:if test="${rowLine.index==7&&not empty _hdr.value}">
		  <fmt:message key="${_hdr.value}"/>
		  </c:if>
		   
		   <c:if test="${rowLine.index!=7||empty _hdr}">
		  <c:out value="${_hdr.value}"/>
		  </c:if>
		   
		  </td>
		  </c:if>
		</c:forEach>
		</tr>
	</c:forEach>
	
</tbody>
<tr >
 <td colspan="10" align="center">
  <a class="btn blue" href="../SMECaseExport/SMEExportQuery.jsp?objectName=SMETaskQuery&objectEvent=View&queryType=SMEExportQuery"><span class="fa-arrow-left"></span><fmt:message key="returnExportCaseQuery"/></a>
 </td>
</tr>
</table>
<%@ include file="/basepage/module/datalist_footer.jsp" %>


