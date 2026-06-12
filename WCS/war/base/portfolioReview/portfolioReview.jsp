<%@ include file="/basepage/module/datalist_header.jsp" %>
<%@page contentType="text/html;charset=GBK" %>
<script>
 	var TABLE_NAME = "portfolio信息";
</script>

<%-- 此页面暂时没用到，可以删除此文件 --%>
<body>

	<div class="page-content">
		<div class="portlet colors">
			<!-- 地址标识 -->
			
			<table class="dataTable table-striped table-hover table-border">
			<thead>
				<tr class="header">
						<th>portfolio时间</th>	
						<th>代理商名字</th>
						<th>案件分派日期</th>
						<th>检查日期</th>
						<th>承诺还款日期</th>
						<th>承诺还款金额</th>
						<th>逾期天数</th>
						<th>逾期金额</th>
						<th>回款金额</th>
						<th>诉讼/仲裁材料提交</th>
						<th>诉讼/仲裁开庭</th>
						<th>诉讼/仲裁裁决</th>
						<th>诉讼/仲裁裁决时间</th>
						<th>诉讼/仲裁执行材料提交</th>
						<th>诉讼/仲裁执行立案</th>
						<th>诉讼/仲裁执行裁定</th>
						<th>法院/仲裁委员会通知的其他事项（如退费等）</th>
						<th>近期与法院/仲裁委员会沟通情况</th>
						<th>下一步行动计划</th>
						<th>其他信息</th>
				</tr>
			</thead>
			<tbody>
			<tr>
			<td>2014/11/17 20:20:20</td><td>德法里</td><td>2014/11/16 20:20:20</td><td>2014/11/16</td><td>2014/11/16</td><td>2014/11/16</td><td>30</td><td>100000</td><td>2000</td><td>10000</td><td>Y</td><td>N</td><td>N</td><td>N</td><td>N</td><td>N</td><td>N</td><td>N</td><td>N</td><td></td><td></td>
			</tr>
			</tbody>
			</table>
			<button>新增</button>
		</div>
	</div>
</body>

<%@ include file="/basepage/module/datalist_footer.jsp" %>
