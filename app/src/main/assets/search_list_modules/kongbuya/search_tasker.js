function checkErrorResult() {
  if (data.indexOf("$(\".mac_total\").text('0');") > -1) {
    return "没有搜索到匹配的条目";
  } else {
    return "SUCCESS";
  }
}

function parserResultItem() {
  var resData = "";
  var items = data.split('<div class="module-search-item">');
  for (var i = 1; i < items.length; i++) {
    var itemsData = items[i];

    document.write(
      itemsData.substring(
        itemsData.indexOf("<h3>"),
        itemsData.indexOf("</h3>")
      ) + "</h3>"
    );
    var name = document.getElementsByTagName("h3")[i - 1].innerText;

    var image = itemsData.substring(
      itemsData.indexOf('<img class="lazy lazyload" data-src="') +
        '<img class="lazy lazyload" data-src="'.length,
      itemsData.indexOf('" src="')
    );

    var link_frame = itemsData.substring(
      itemsData.indexOf("<h3>"),
      itemsData.indexOf("</h3>")
    );
    var link = pathConvert_js(
      link_frame.substring(
        link_frame.indexOf('<a href="') + '<a href="'.length,
        link_frame.indexOf('" title')
      )
    );

    var info_str = itemsData.substring(
      itemsData.indexOf('<div class="video-info-main">') +
        '<div class="video-info-main">'.length,
      itemsData.indexOf('<div class="video-info-footer">')
    ).split("剧情：")[0];
    info_str = info_str.replace(/{bgd_br}/g, "").replace("主演：", "{bgd_br}主演：");
    document.write('<div class="info">' + info_str + "</div>");
    var info = document.getElementsByClassName("info")[i - 1].innerText;
    info = info.replace(/[\/]/, '');
    info = info.replace(/[\/]/g, ' ');

    resData =
      resData +
      "{bgd_items_name}" +
      name +
      "{bgd_items_image}" +
      image +
      "{bgd_items_link}" +
      link +
      "{bgd_items_info}" +
      info +
      "{bgd_items_split}";
  }
  return resData;
}

function getPagesParam() {
  var resItem = parseInt(
    data.substring(
      data.indexOf('$(".mac_total").text(\'') +
        '$(".mac_total").text(\''.length,
      data.lastIndexOf("');")
    )
  );
  if (resItem < 11) {
    return "1";
  } else {
    return Math.ceil(resItem / 10) + "";
  }
  return "1";
}
