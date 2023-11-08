function getIntroductionInfo() {
 return 'STRING_EXTRA';
}

function getIntroduceInfo() {
    var info_frame = data.substring(data.indexOf('details-content-all collapse AnimeInfo" id="AnimeInfo">') + 'details-content-all collapse AnimeInfo" id="AnimeInfo">'.length);
    info_frame = info_frame.substring(0, info_frame.indexOf('</span>'));

    var info_packed = "";

    if (info_frame == "") {
        info_packed = "暂无简介"; // 没有简介时的返回值封装
    } else {
        document.write('<p id="bgmd_info">' + info_frame + '</p>');
        info_packed = document.getElementById("bgmd_info").innerText;
    }

    return info_packed;
}

function parserBrowseData() {
    var browse_data = "";
    if (data.indexOf('nav nav-tabs hidden-xs') > -1) {
        var browse_frame = data.substring(data.indexOf('<div class="details-play-title">') + '<div class="details-play-title">'.length, data.indexOf('<!--左侧模块结束-->'));

        var playlist = data.split('<div class="module-list sort-list tab-list his-tab-list" id="panel1">');
        var channel_name = "迅雷下载";
        browse_data = browse_data + channel_name;

        var playeddata_data = browse_frame.substring(browse_frame.indexOf('clearfix fade in active') + 'clearfix fade in active'.length);
        playeddata_data = playeddata_data.substring(playeddata_data.indexOf('>'));
        playeddata_data = playeddata_data.substring(0, playeddata_data.indexOf('</div>'));

        playeddata = playeddata_data.split('<li');

        console.log(playeddata.length);

        for (var i2 = 1; i2 < playeddata.length; i2++) {
           var playl = playeddata[i2];
           var plink = playl.substring(playl.indexOf('href="') + 'href="'.length);
           plink = plink.substring(0, plink.indexOf('\"'));
           var pname = playl.substring(playl.indexOf('">') + '">'.length, playl.indexOf('</a>'));
           browse_data = browse_data + 
            "{bgd_name_tag}" +
            pname +
            "{bgd_link_tag}" +
            pathConvert_js(plink);
        }
        browse_data = browse_data + '{bgd_item_split}';
        browse_data = browse_data + '{STR_DATA_CHECKED}';
    } else {
        browse_data = null;
    }
    return browse_data;
}

function waitingWatchSupport() {
 return 'NONE';
}
