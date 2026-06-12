<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Workbench Collection System Home</title>
	<%@ include file="/basepage/header.jsp" %>
	<link rel="StyleSheet" href="<%=basePath%>ui/scripts/ctree/tree.css" type="text/css" />
  <script type="text/javascript" src="<%=basePath%>ui/scripts/ctree/cTree.js"></script>
  <script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<script language="javascript">
	function getReturnData(rDiag){
	
    var vinNbr=$("#vinNbr").val();
    var carSubmitterPhone=$("#carSubmitterPhone").val();
    var keyManagerPhone=$("#keyManagerPhone").val();
    var parkingFee=$("#parkingFee").val();
    
    if (parkingFee>99999999.99){
        alert("<fmt:message key="parkingFees"/><fmt:message key="AmountSoBig"/>");
    	return false;
    }
    var re=/[^\x00-\xff]/g;
    if(re.test(vinNbr)==true){
    alert("<fmt:message key="VinNbr"/><fmt:message key="FormatIsIncorrect"/>");
      return false;
    } 
        if(re.test(carSubmitterPhone)==true){
    alert("<fmt:message key="handOverPhone"/><fmt:message key="FormatIsIncorrect"/>");
      return false;
    } 
        if(re.test(keyManagerPhone)==true){
    alert(" <fmt:message key="keyCustoPhone"/><fmt:message key="FormatIsIncorrect"/>");
      return false;
    } 
 			var rules = {
 				  formName:'form1',
				  vehicleRegNbr:{minLength: 0,maxLength:20,type:"string"},
				  collectionPart:{minLength: 0,maxLength:50,type:"string"},
				  carStyle:{minLength:0,maxLength: 50,type:"string"},
				  carBrand:{minLength:0,maxLength: 25,type:"string"},
				  vinNbr:{minLength:0,maxLength: 20,type:"string"},
				  color:{minLength:0,maxLength: 10,type:"string"},
				  
				  kilometer:{minLength:0,maxLength: 7,type:"int"},
				  quantityKey:{minLength:0,maxLength: 2,type:"int"},
				  keyManager:{minLength:0,maxLength: 10,type:"string"},
				  keyManagerPhone:{minLength:0,maxLength: 20,type:"string"},
				  carSubmitterNme:{minLength:0,maxLength: 10,type:"string"},
				  carSubmitterPhone:{minLength:0,maxLength: 20,type:"string"},
				  parkingFee:{minLength:0,maxLength: 7,type:"money"},
				  parkingLocation:{minLength:0,maxLength: 20,type:"string"},
				  sealMemo:{minLength:0,maxLength: 20,type:"string"},
				  memo:{minLength:0,maxLength: 100,type:"string"}
		 
			  };	
		validateForm(rules);
	if(!validateForm())return false;{
		form1.submit();
		rDiag.type="SUBMIT"; 
		} 
	}

</script>
</head>
<!-- 此jsp暂时没用到，可以删除 -->
<body>
<form id="form1" name="form1"  action="<%=basePath%>base/repossession/repossEntry.jsp?objectName=Reposs&objectEvent=Add" method="post">
<input type="hidden"  name="caseId" value="<c:out value="${caseId}"/>"/>
<input type="hidden"  name="taskId" value="<c:out value="${taskId}"/>"/>

<!-- BEGIN Category Title-->
<div class="portlet-row">
	
<table class="dataTable table-striped table-hover table-border">
	<tbody>
		
						<tr>代理商名字<input type='text' value='德法里'/></tr>
						<tr>案件分派日期<input type='text' value='2014/11/10'/></tr>
						<tr>检查日期<input type='text'/></tr>
						<tr>承诺还款日期<input type='text'/></tr>
						<tr>承诺还款金额<input type='text'/></tr>
						<tr>逾期天数<input type='text' value='80'/></tr>
						<tr>逾期金额<input type='text' value='10000'/></tr>
						<tr>回款金额<input type='text'value='5000'/></tr>
						<tr>累计回款金额<input type='text'value='50000'/></tr>
						<tr>诉讼/仲裁材料提交<input type="radio"/>Y <input type="radio"/>N</tr>
						<tr>诉讼/仲裁开庭<input type="radio"/>Y <input type="radio"/>N</tr>
						<tr>诉讼/仲裁裁决<input type="radio"/>Y <input type="radio"/>N</tr>
						<tr>诉讼/仲裁裁决时间<input type='text'/></tr>
						<tr>诉讼/仲裁执行材料提交<input type="radio"/>Y <input type="radio"/>N</tr>
						<tr>诉讼/仲裁执行立案<input type="radio"/>Y <input type="radio"/>N</tr>
						<tr>诉讼/仲裁执行裁定<input type="radio"/>Y <input type="radio"/>N</tr>
						<tr>法院/仲裁委员会通知的其他事项（如退费等）<input type='text'/></tr>
						<tr>近期与法院/仲裁委员会沟通情况<input type='text'/></tr>
						<tr>下一步行动计划<input type='text'/></tr>
						<tr>其他信息<textarea></textarea></tr>
		
	</tbody>
	</table>

</div>
</form>
 <script>
      jQuery(document).ready(function() {    
          var status = "<c:out value="${Status}"/>";
             if(status=="Y"){
         	parent.closeDialog();
         	alert("<fmt:message key="repossed"/>");
         }  
         var t = "<c:out value="${type}"/>";
         if(t=="saved"){
         	parent.closeDialog();
         	parent.handleReturn("Refresh");
         }
      });
    </script> 
</body>
</html>
