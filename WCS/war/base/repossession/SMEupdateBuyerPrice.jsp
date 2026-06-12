<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Workbench Collection System Home</title>
	<%@ include file="/basepage/header.jsp" %>
	<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>


<script language="javascript">
function getReturnData(rDiag){

   var buyerPrice=$("#buyerPrice").val();
   var buyerPriceDate=$("#buyerPriceDate").val();
      var buyerPhone=$("#buyerPhone").val();
   
   var re=/[^\x00-\xff]/g;
 if(re.test(buyerPhone)==true){
 alert("<fmt:message key="BuyerPhone"/><fmt:message key="FormatIsIncorrect"/>");
  return false;
 } 

   if(buyerPriceDate.length==0){
    alert("<fmt:message key="QuotDate"/><fmt:message key="NotNull"/>"); 
    return false;
   }

    if (buyerPrice>99999999.99){
        alert("<fmt:message key="AmountSoBig"/>"); 
    	return false;
    }
			var rules = {
 				  formName:'form1',
				 
				  buyerPrice:{minLength:1,maxLength: 11,type:"money"},
				  buyerPhone:{minLength:1,maxLength: 20,type:"string"}
				  

				 
			  };
		validateForm(rules);
		if(!validateForm())return false;{
		form1.submit();
		rDiag.type="SUBMIT"; 
		}

	}


</script>
</head>

<body>
<form id="form1" name="form1" action="SMEUpdateBuyerPrice.jsp?objectName=SMEReposs&objectEvent=UpdateBuyerPrice" method="post">
	<input type="hidden" name="caseId" value="<c:out value="${caseId }"></c:out>"/>
	<input type="hidden" name="buyerPriceId" value="<c:out value="${buyerPriceId }"></c:out>"/>
	<input type="hidden" name="contractNo" value="<c:out value="${contractNo }"></c:out>"/>
	
	<table class="dataTable table-striped table-hover table-border">
		<tr>
			<td  align="left" width=20%><div><fmt:message key="QuoterName"/></div></td>
			<td  >
		   <c:out value="${price.buyerName}" />
			</td>
		</tr>
		<tr>
			<td><div ><fmt:message key="Price"/></div></td>
			<td><input type="text" id="buyerPrice" name="buyerPrice" value=" <c:out value='${price.buyerPrice}' />"/></td>
		</tr>
		<tr>
			<td><div><fmt:message key="QuoterPhone"/></div></td>
			<td><input type="text" id="buyerPhone" name="buyerPhone" value=" <c:out value='${price.buyerPhone}' />"/> </td>
		</tr>
		<tr>
			<td><div><fmt:message key="QuotDate"/></div></td>
			<td>
			<input id="buyerPriceDate" name="buyerPriceDate" type="text" size="10" onfocus="WdatePicker({dateFmt:'yyyy-MM-dd'})" class="Wdate" value=" <fmt:formatDate value="${price.buyerPriceDate}" pattern="yyyy-MM-dd"/>"  readonly>
			
			</td>
		</tr>
		<tr>
			<td><div><fmt:message key="QuotType"/></div></td>
			<td>
            <c:if test="${price.buyerPriceMode=='过户价'}">
				    <input type="radio" checked="checked" value="过户价" name="buyerPriceMode"/>过户价    
				    <input type="radio" value="不过户价" name="buyerPriceMode"/>不过户价
				</c:if> 
				<c:if test="${price.buyerPriceMode=='不过户价'}">      
				    <input type="radio"  value="过户价" name="buyerPriceMode"/>过户价  
				    <input type="radio"  checked="checked" value="不过户价" name="buyerPriceMode"/>不过户价
				</c:if>
				<c:if test="${empty price.buyerPriceMode}">
				    <input type="radio" name="buyerPriceMode" value="过户价"/>过户价
					<input type="radio" name="buyerPriceMode" value="不过户价"/>不过户价
				</c:if>

			</td>
		</tr>

	</table>
</form>
<script>
      jQuery(document).ready(function() {    

         var t = "<c:out value="${type}"/>";
         if(t=="saved"){
         	parent.closeDialog();
         	parent.parent.handleReturn("Refresh");
         }
      });
    </script> 
</body>
</html>