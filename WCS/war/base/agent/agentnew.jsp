<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model Type";
 	
 %>
 <%@page contentType="text/html;charset=GBK" %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script language="JavaScript"src="<%=basePath%>base/js/datePicker/WdatePicker.js">
</script>
<script>

	var CATEGORY_T = "<c:out value="${thisObj.dsMeta.showName}" />";
 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}:${record[thisObj.dsMeta.nameField]}" />";
 	function getByteLen(val) {
            var len = 0;
            for (var i = 0; i < val.length; i++) {
                 var a = val.charAt(i);
                 if (a.match(/[^\x00-\xff]/ig) != null) 
                {
                    len += 2;
                }
                else
                {
                    len += 1;
                }
            }
            return len;
        }

 
	 // 检查外包岗是否已经使用
	function isAgentPositionAvai(){
		var url = "<%=basePath%>base/ajaxpage.jsp?objectName=AgentInfomation&objectEvent=IsAgentPositionAvai";
		
		var data={
				positionId: $("#positionId").attr("value")	
		};
		
		$.ajax({
			  type: 'POST',
			  url: url,
			  data: data,
			  async:false,
			  success: function(result){
				$("#ajaxResult").val(result);
		      }
		});	
		
		var str = "("+$("#ajaxResult").attr("value")+")";
		var retJson = eval(str);  
		if(retJson.result=="false"){
			var msg = "外包岗位'"+$("#positionId").find("option:selected").text()+"'已经被外包公司'"+retJson.agentName+"'使用!";
		    msg = msg.replace(/\r/g, "");
		    msg = msg.replace(/\n/g, "");
		    msg = msg.replace(/\t/g, "");
			alert(msg);
			return false;
		}
		
		return true;
	}
	
 function submitform()
{
	if(validateForm()){
	
		//比较日期，判断合作状态是否正确
		var partnerStartDate=$("#partnerStartDate").attr("value");
		var partnerEndDate=$("#partnerEndDate").attr("value");
		var partnerShip=$("#partnerShip").attr("value");
		var date1=Date.parse(partnerStartDate.replace(/-/g,"/"));
		var date2=Date.parse(partnerEndDate.replace(/-/g,"/"));
		var currDate=new Date().getTime();
		if(date1>date2){
			alert("有效起始日期必须小于或等于有效终止日期，请重新填写！");
			return;
		}
		if((date1<=currDate&&currDate<=date2&&partnerShip!="合作中正常派案"&&partnerShip!="合作中但暂停派案")
				||(currDate>date2&&partnerShip!="已终止合作")){

			alert("合作状态与合同开始结束日期不符，请重新填写！");
			return;
		}
		
		var positionId=$("#positionId").attr("value");
		if(positionId!=null&&positionId!="")	{
		if(!isAgentPositionAvai()){
		   return false;
		}
		}else{
			var msg = "请选择外包岗位!";
				alert(msg);
				return false;
		}
		form1.submit();
		
	}
}

function validateForm(){
	var rules = {
 				  formName:'form1',
				  agentId:{minLength: 10,maxLength:10,type:"id"},
				  agentName:{minLength: 1,maxLength:255,type:"string"},
				  shortName:{minLength: 1,maxLength:8,type:"string"},
				  agentType:{minLength: 1,maxLength:50,type:"string"},
				  positionId:{minLength: 1,maxLength:50,type:"string"},
				  partnerShip:{minLength: 1,maxLength:50,type:"string"},
				  partnerStartDate:{minLength: 1,maxLength:50,type:"string"},
				  partnerEndDate:{minLength: 1,maxLength:50,type:"string"},
				  city:{minLength: 1,maxLength:255,type:"string"}
			  };
	if(!validateField(rules)){
	   return false;
	}
	return true;
}   
 
</script>

<form name="form1" id="form1" action="agentview.jsp?objectName=AgentInfomation&objectEvent=Add" method="post">
<input type="hidden" id="ajaxResult"/>
<table class="dataTable table-border">
   <tbody>
   <c:forEach items="${thisObj.dsMeta.visibleAddableFields}" var="field">
      <tr>
		<td class="tdTitle"><c:out value="${field.showName}" /></td>
		<td>
			<span class="text-muted">
			<%@ include file="/base/agent/field_inputor.inc" %>
			</span>
		</td>
	  </tr>
	</c:forEach>
   </tbody>
</table>
<div class="form-actions nobg fluid">
   <button type="button" onclick="submitform();" class="btn <%=TABLE_COLOR%>"><fmt:message key="Save"/></button>
   <button type="button" onclick="window.location.href='agentList.jsp?objectName=AgentInfomation&objectEvent=Query'" class="btn default"><fmt:message key="Back"/></button>                              
</div>
</form>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>