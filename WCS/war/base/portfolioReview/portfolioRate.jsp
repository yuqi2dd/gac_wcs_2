<%@ include file="/basepage/module/datalist_header.jsp" %>
<%@page contentType="text/html;charset=GBK" %>
<script>
 	var TABLE_NAME = "portfolioReview提醒频率设置";
</script>
<table class="dataTable table-striped table-hover table-border">
	<thead>
		<tr>
			
			<th>操作</th>
			<th>催收阶段</th>
		    <th>频率（天数）</th>
		     <th>更新人</th>
		    <th>更新时间</th>
	    </tr>
	</thead>
	<tbody>
	   <c:forEach var="rateInfo" items="${rateList}">
			<tr>
			   <td><a href='editPortfolioRate.jsp?objectName=portfolio&objectEvent=EditPortfolioRate&caseTypeId=<c:out value="${rateInfo['case_type_id'] }"/>'>编辑</a></td>
			   <td><c:out value="${rateInfo['case_type_name_cn'] }"/></td> 
			   <td><c:out value="${rateInfo['pfl_freq'] }"/></td>   
			   <td><c:out value="${rateInfo['update_by'] }"/><c:if test="${rateInfo['user_name_cn']!=null && rateInfo['user_name_cn']!=''}">(<c:out value="${rateInfo['user_name_cn'] }"/>)</c:if></td>  
			   <td><c:out value="${rateInfo['update_time'] }"/></td>
			 </tr>
	   </c:forEach>
   </tbody>
</table>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp"%>