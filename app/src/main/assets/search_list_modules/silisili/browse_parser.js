function getIntroductionInfo() {
  return "STRING_EXTRA";
}

function getIntroduceInfo() {
  // 不解析番剧简介
  return "NONE";
}

function parserBrowseData() {
  var resData = "{STR_DATA_CHECKED}";
  var browsedata = data.substring(
    0,
    data.indexOf('<div class="widget-title">相关推荐</div>')
  );
  var channelsplit = browsedata.split('<div class="play-pannel-box">');
  var itemLinkName = "";
  for (var i = 1; i < channelsplit.length; i++) {
    var channeldata = channelsplit[i];

    var namedata = channeldata.substring(
      channeldata.indexOf('<div class="widget-title">'),
      channeldata.indexOf('<div class="play-pannel-list">')
    );
    namedata = namedata.replace(/<\/div>/g, "");
    namedata = namedata + "</div>";
    document.write(namedata);

    var channelname =
      document.getElementsByClassName("widget-title")[i - 1].innerText;

    itemLinkName = itemLinkName + channelname;

    var playlist = channeldata.split("<li >");
    for (var i2 = 1; i2 < playlist.length; i2++) {
      var playinfo = playlist[i2];
      var linkdata = playinfo.substring(
        playinfo.indexOf('<a href="') + '<a href="'.length,
        playinfo.indexOf('" class=')
      );
      var linktext = playinfo.substring(
        playinfo.indexOf('">') + '">'.length,
        playinfo.indexOf("</a>")
      );
      itemLinkName =
        itemLinkName +
        "{bgd_name_tag}" +
        linktext +
        "{bgd_link_tag}" +
        pathConvert_js(linkdata);
    }

    itemLinkName = itemLinkName + "{bgd_item_split}";
  }

  return itemLinkName + resData;
}

function waitingWatchSupport() {
  return "嘶哩嘶哩";
}
