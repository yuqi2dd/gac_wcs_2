<%@ page contentType="text/html;charset=GBK" %>
<%@ page pageEncoding="GBK"%>
<%@ include file="../IncludeTop.jsp"%>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN"
"http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
<meta http-equiv="Content-Type" content="text/html;charset=GBK">
<link href="../css/styles/style.css" rel="stylesheet" type="text/css"> 
<link href="../css/workbench.css" rel="stylesheet" type="text/css" />
<title>无标题文档</title>
</head>
<body>
<form name="form1" method="post" action="">
  <table width="80%" border="0" cellpadding="2" cellspacing="1" class="tableBoder" align="center">
    <tr class="tableTitle1">
      <th colspan="5" scope="col" ><div align="left"><img src="images/common/titledot.gif" width="9" height="6"> 风 险 评 分 表 1</div></th>
    </tr>
    <tr class="tableContentlist1">
      <td width="5%"><div align="center"></div></td>
      <td width="28%"><div align="center">应缴金额</div></td>
      <td width="26%"><div align="center">应缴金额</div></td>
      <td width="21%"><div align="center">风险值</div></td>
      <td width="20%"><div align="center">操作</div></td>
    </tr>
	<tr class="tableContent">
      <td><div align="center">1</div></td>
      <td><div align="center"></div></td>
      <td><div align="center">&lt;1000</div></td>
      <td><div align="center">10</div></td>
      <td><div align="center"><a href="#">删除</a></div></td>
    </tr>
    <tr class="tableContent">
      <td><div align="center">2</div></td>
      <td><div align="center">&gt;=1001</div></td>
      <td><div align="center">&lt;2000</div></td>
      <td><div align="center">15</div></td>
      <td><div align="center"><a href="#">删除</a></div></td>
    </tr>
    <tr class="tableContent">
      <td><div align="center">3</div></td>
      <td><div align="center">&gt;=2000</div></td>
      <td><div align="center">&lt;5000</div></td>
      <td><div align="center">20</div></td>
      <td><div align="center"><a href="#">删除</a></div></td>
    </tr>
    <tr class="tableContent">
      <td><div align="center">4</div></td>
      <td><div align="center">&gt;=5000</div></td>
      <td><div align="center">&lt;10000</div></td>
      <td><div align="center">25</div></td>
      <td><div align="center"><a href="#">删除</a></div></td>
    </tr>
    <tr class="tableContent">
      <td><div align="center">5</div></td>
      <td><div align="center">&gt;=5000</div></td>
      <td><div align="center"></div></td>
      <td><div align="center">30</div></td>
      <td><div align="center"><a href="#">删除</a></div></td>
    </tr></table>
  <BR>
  <table width="80%" border="0" cellpadding="2" cellspacing="1" class="tableBoder" align="center">
      <tr class="tableTitle1">
      <th colspan="3" scope="col" ><div align="left"><img src="images/common/titledot.gif" width="9" height="6"> 添 加 行 </div></th>
    </tr>
    <tr class="tableContentlist1">
      <td width="12%"><div align="center"></div></td>
      <td width="20%"><div align="center">操作符</div></td>
      <td ><div align="center">应缴金额</div></td>
    </tr>
    <tr class="tableContent">
      <td><div align="center">条件 1</div></td>
      <td><div align="center">
        <select name="select3">
          <OPTION>Between [..]</OPTION>
          <OPTION selected="false">==</OPTION>
          <OPTION>&gt;</OPTION>
          <OPTION>&gt;=</OPTION>
          <OPTION>&lt;</OPTION>
          <OPTION>&lt;=</OPTION>
          <OPTION>Between (..)</OPTION>
          <OPTION>Between [..)</OPTION>
          <OPTION>Between (..]</OPTION>
        </select>
      </div></td>
      <td><div align="center">
        <input name="textfield" type="text">
      元</div></td>
    </tr>
	
    <tr class="tableContent">
      <td><div align="center">条件 1</div></td>
      <td><div align="center">
        <select name="select3">
          <OPTION selected="false">Between [..]</OPTION>
          <OPTION selected="false">==</OPTION>
          <OPTION selected="false">&gt;</OPTION>
          <OPTION selected="false">&gt;=</OPTION>
          <OPTION selected="false">&lt;</OPTION>
          <OPTION selected="false">&lt;=</OPTION>
          <OPTION selected="false">Between (..)</OPTION>
          <OPTION selected="false">Between [..)</OPTION>
          <OPTION selected="true">Between (..]</OPTION>
        </select>
      </div></td>
      <td><div align="center">
        <input name="textfield" type="text">
      元&nbsp;
      <input name="textfield2" type="text">
      元
      </div></td>
    </tr>
	
    <tr class="tableContent">
      <td><div align="center">结果  1</div></td>
      <td><div align="center">
        <select name="select3">
          <OPTION selected="false">Between [..]</OPTION>
          <OPTION selected="false">==</OPTION>
          <OPTION selected="false">&gt;</OPTION>
          <OPTION selected="false">&gt;=</OPTION>
          <OPTION selected="false">&lt;</OPTION>
          <OPTION selected="false">&lt;=</OPTION>
          <OPTION selected="false">Between (..)</OPTION>
          <OPTION selected="false">Between [..)</OPTION>
          <OPTION selected="true">Between (..]</OPTION>
        </select>
      </div></td>
      <td><div align="center">
        <input name="textfield" type="text">
      分</div></td>
    </tr>
  </table>
  <table width="80%"  border="0" align="center">
    <tr>
      <th scope="col"><div align="right">
        <input name="Submit" type="submit" class="button" value="添加行">
      </div></th>
    </tr>
  </table>
  <p>&nbsp;</p>
</form>
</body></html>