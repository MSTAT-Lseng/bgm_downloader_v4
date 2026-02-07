function getIntroductionInfo() {
    return "STRING_EXTRA";
}

function getIntroduceInfo() {
    var intro_data = "<div class=\"introduce\">" + data.substring(data.indexOf("<div class=\"video-info-item video-info-content vod_content\">") + "<div class=\"video-info-item video-info-content vod_content\">".length, data.indexOf("<div class=\"video-info-footer display\">")).replace(/{bgd_br}/g, '');
    intro_data = intro_data.replace(/<\/div>/g, '') + "</div>";
    intro_data = intro_data.replace(/<a href=\"javaScript:;\" class=\"shrink\">收起<\/a>/g, '');
    document.write(intro_data);

    return document.getElementsByClassName("introduce")[0].innerText;
}

function parserBrowseData() {
    var resData = '{STR_DATA_CHECKED}';

    var taskData = data.substring(data.indexOf('<div class="module-tab module-player-tab ">') + '<div class="module-tab module-player-tab ">'.length, data.indexOf('<div class="module-list module-player-list tab-list sort-list "'));
    taskData = taskData.replace(/{bgd_br}/g, '');

    document.write(taskData);
    // 去除 small 文本
    var smallTag = document.getElementsByTagName('small');
    for (var sm = 0; sm < smallTag.length; sm++) {
        smallTag[sm].innerText = '';
    }

    var taskedTitle = document.getElementsByClassName('module-tab-content')[0].innerText.split('\n');

    var taskItem = data.substring(data.indexOf('<div class="module-list module-player-list tab-list sort-list "'), data.indexOf('$(".tab-item:first,.module-list:first").addClass("selected");'));
    taskItem = taskItem.replace(/{bgd_br}/g, '');

    document.write(taskItem);
    var taskedItem = document.getElementsByClassName("module-tab-content");
    var itemLinkName = '';
    for (var ti = 1; ti < taskedItem.length; ti++) {
        var itemsData = taskedItem[ti];
        itemLinkName = itemLinkName + taskedTitle[ti - 1];
        var itemsLink = itemsData.getElementsByTagName("a");
        for (var itt = 0; itt < itemsLink.length; itt++) {
            var ittData = itemsLink[itt];
            var ittLink = pathConvert_js(ittData.getAttribute('href'));
            var ittName = ittData.innerText;
            if (ittName.substring(ittName.length - 1, ittName.length) == " ") {
                ittName = ittName.substring(0, ittName.length - 1);
            }
            ittName = ittName.replace(" 最新", "");
            itemLinkName = itemLinkName + '{bgd_name_tag}' + ittName + '{bgd_link_tag}' + ittLink;
        }
        itemLinkName = itemLinkName + '{bgd_item_split}';
    }

    return itemLinkName + resData;
}

function waitingWatchSupport() {
    return "NONE";
}
