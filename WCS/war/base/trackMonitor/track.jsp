<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>

<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">

<head>
    <title>实地催收员监控页面</title>
    <meta name="keywords" content="百度地图鹰眼,鹰眼,轨迹,大数据位置,位置智能" />
    <meta name="description" content="百度鹰眼，来自百度LBS开放平台，打造最专业的位置轨迹大数据服务平台。" />
 
    <link href="static/css/track.css" type="text/css" rel="stylesheet">
    <link rel="stylesheet" href="static/css/fontawesome/css/font-awesome.min.css" type="text/css">
    <link href="static/css/jquery.datetimepicker.css" rel="stylesheet" type="text/css">
    <link href="static/css/pagination.css" rel="stylesheet" type="text/css">
    <script type="text/javascript" src="https://api.map.baidu.com/getscript?v=2.0&ak=wWy2A8K94nhntYTYUHS19RXW"></script>
    <script type="text/javascript" src="static/js/jquery.min.js"></script>
    <script type="text/javascript" src="static/js/jquery.datetimepicker.js" charset="GBK"></script>
    <script type="text/javascript" src="static/js/jquery.pagination.js" charset="GBK"></script>
    <script type="text/javascript" src="static/js/mousewheel.min.js" charset="GBK"></script>
    <script type="text/javascript" src="static/js/baiduTemplate.js"></script>
    <script type="text/javascript" src="static/js/esl/esl.js"></script>
    <script type="text/javascript" src="static/js/echarts.js"></script>
    <script type="text/javascript">
    var Test_ak = '<c:out value="${ak}" />';
    var ServiceId = '<c:out value="${serviceId}" />'; 
    var entityNames='<c:out value="${entityNames}" />'; 
    
    //var entityNames='wangex,zhangs,lis,wangw,zhaoq,zhoul'; 
    </script>
</head>

<body>
    <div id="mapContainer">
    </div>
    <div class="title" >
        <p>
            <span class="name"></span>
            <span class="ctrl">
                    <i class="fa fa-chevron-down"></i>
                </span>
        </p>
    </div>
    <div id="track-btn" class="type-ctr active" data-tag="0">
        <a href="javascript:void(0)">实时监控</a>
    </div>
    <div id="track-btn-2" class="type-ctr" data-tag="1">
        <a href="javascript:void(0)">历史轨迹</a>
    </div>
    <div id="data-box">
        <div class="panel-mask">
            <img src="static/images/loading-1.gif" height="82" width="82">
         </div>
        <div class="panel">
            <input type="text" placeholder="请输入关键字" id="searchKey">
            <span class="search-i">
                <i class="fa fa-search"></i>
            </span>
            <a href="javascript:void(0)" class="btn filter">已选</a>
            <a href="javascript:void(0)" class="btn clean">清除已选</a>
            <div id="tracklist-panel"></div>

            <ul id="tracks-pager-ul" class="pagination"></ul>
        </div>
        <div id="track-box">
            <div class="date-panel">
                <span>查询日期 </span>
                <div class="date" id="div_date">
                    <span class="date-title" id="date"></span>
                    <span class="sele"><i class="fa fa-sort-desc"></i></span>
                </div>
            </div>
            <input type="text" placeholder="请输入关键字" id="searchKey_2">
            <span class="search-i">
                <i class="fa fa-search"></i>
            </span>
            <a href="javascript:void(0)" class="btn filter">已选</a>
            <a href="javascript:void(0)" class="btn clean">清除已选</a>
            <div class="tracks-panel" id="tracks-panel">
            </div>
            <ul id="tracks-pager-ul-2" class="pagination"></ul>
        </div>
        <div class="tip">
        </div>
    </div>
    <div class="mask">
        <img src="static/images/loading-1.gif" height="82" width="82">
    </div>
    <div class="timeline-ctrl">
        <canvas id="timeline" width="780px" height="60px"></canvas>
        <!-- <canvas id="cursor" width="1305px" height="60px"></canvas> -->
        <canvas id="timeCtr" width="16px" height="60px"></canvas>
    </div>
    <div id="time_span"></div>
    <!-- <div class="chart-ctrl">
        <div class="no-track-tip">请先勾选需要统计的轨迹！</div>
        <img src="static/images/11.png" height="52" width="52" alt="统计图">
        <span class="title">统计</span>

    </div>
    <div class="jiupian">

        <img src="static/images/22.png" height="52" width="52" alt="纠偏">
        <span class="title">纠偏</span>
    </div>
    <div class="chart-wrap">
        <div id="chart"></div>

    </div> -->
    <!-- <div class="map-ctrl zoom-out" title="地图放大">
        <span><i class="fa fa-plus-circle"></i></span>
    </div>
    <div class="map-ctrl zoom-in" title="地图缩小">
        <span><i class="fa fa-minus-circle"></i></span>
    </div> -->
    <script type="text/html" id="tracklist-tmpl">
        <ul class="tracks-ul">
            <!for(var i=0; i<size; i++) { !>
                <li data-id="<!=trackList[i].entity_name!>" data-name="<!=trackList[i].entity_name!>" data-state="<!=trackList[i].state!>">
                    <!if(trackList[i].checked) { !>
                        <input type="checkbox" class="cbtest" checked="checked" id="cbtest_<!=trackList[i].entity_name!>" />
                        <! } else { !>
                            <input type="checkbox" class="cbtest" id="cbtest_<!=trackList[i].entity_name!>" />
                            <! } !>
                                <label for="cbtest_<!=trackList[i].entity_name!>" class="check-box"></label>
                                <span class="state <!=trackList[i].state!>" title="<!=trackList[i].stateTxt!>"></span>
                                <span><!=trackList[i].entity_name!></span>
                </li>
                <! } !>
        </ul>
    </script>
    <script type="text/html" id="sel-tracklist-tmpl">
        <ul class="seled-tracks-ul">
            <!for(var i=0; i<size; i++) { !>
                <li class="seled-track" id="seled-track-<!=trackList[i].entity_name!>" data-id="<!=trackList[i].entity_name!>" data-name="<!=trackList[i].entity_name!>">
                    <!if(trackList[i].checked) { !>
                        <input type="checkbox" class="cbtest" checked="checked" id="cbtest2_<!=trackList[i].entity_name!>" />
                    <! } else { !>
                        <input type="checkbox" class="cbtest" id="cbtest2_<!=trackList[i].entity_name!>" />
                    <! } !>
                    <label for="cbtest2_<!=trackList[i].entity_name!>" class="check-box"></label>
                    <span class="sel-track-name"><!=trackList[i].entity_name!></span>
                    <span class="pro-bar" style="background-color: <!=trackList[i].barBgColor!>"><span class="bar"></span></span>
                    <span class="process play" title="回放轨迹" data-id="<!=trackList[i].entity_name!>"><i class="fa fa-play"></i></span>
                </li>
                <! } !>
        </ul>
    </script>
    <script type="text/javascript" src="static/js/track/demo.js"></script>
    <script type="text/javascript" src="static/js/demoTrack.js"></script>
    <script type="text/javascript">
    var map = new BMap.Map("mapContainer"
   /*  , {
        // 关闭底图可点功能
        enableMapClick: false 
    }*/
    );
    function mapInit() {
        var point = new BMap.Point(113.322, 23.144);
        map.centerAndZoom(point, 12);
    }
    mapInit();
    // 设置地图样式
    map.setMapStyle({style:'normal'});
    // 设置个性化地图 最大缩放级别 18
    map.setMaxZoom(18);
    // 右上角，仅包含平移和缩放按钮
    var top_right_navigation = new BMap.NavigationControl({anchor: BMAP_ANCHOR_TOP_RIGHT, type: BMAP_NAVIGATION_CONTROL_SMALL});
    map.addControl(top_right_navigation);
    </script>
</body>

</html>

