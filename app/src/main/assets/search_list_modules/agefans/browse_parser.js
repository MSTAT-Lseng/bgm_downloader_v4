function getIntroductionInfo() {
    return "STRING_EXTRA";
}

function getIntroduceInfo() {
    var _desc = data.substring(data.indexOf('<div class="detail_imform_desc_pre">'), data.indexOf('<div id="playlist-div" class="baseblock">'));
    _desc = _desc.substring(0, _desc.indexOf('</p>')) + '</p></div>';
    document.write(_desc);
    var desc = document.getElementsByClassName('detail_imform_desc_pre')[0].innerText;
    desc = desc.substring(10);
    return desc;
}

function parserBrowseData() {
    var browse_data = '';
    
    var __channel = data.substring(data.indexOf('<ul class="menu0" id="menu0">'), data.indexOf('<div class="main0" id="main0">'));
    var _channel = __channel.split('<li');
    var __playlist = data.split('<div class="movurl"');
    
    for (var i = 1; i < _channel.length; i++) {
        var channel = _channel[i];
        var channel_name = channel.substring(channel.indexOf('">') + '">'.length, channel.indexOf('</li>'));

        browse_data = browse_data + channel_name;
        
        var _playlist = __playlist[i].split('<li>');
        for (var i2 = 1; i2 < _playlist.length; i2++) {
            var playlist = _playlist[i2];

            var name = playlist.substring(playlist.indexOf('">') + '">'.length, playlist.indexOf('</a>'));
            var link = pathConvert_js(playlist.substring(playlist.indexOf('<a href="') + '<a href="'.length, playlist.indexOf('" target="_self"')));
            browse_data = browse_data + '{bgd_name_tag}' + name + '{bgd_link_tag}' + link;
        }

        browse_data = browse_data + '{bgd_item_split}';
    }

    return browse_data + '{STR_DATA_CHECKED}';
}

function waitingWatchSupport() {
    return 'AGE 动漫';
}
