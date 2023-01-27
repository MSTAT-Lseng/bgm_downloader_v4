function checkErrorResult() {
    if (data.indexOf('<span id="result_count">0纪录</span>') > -1) {
        return '没有搜索到匹配的条目';
    } else {
        return 'SUCCESS';
    }
}


function parserResultItem() {
    var result_item = '';
    
    var __result = data.substring(data.indexOf('<div class="blockcontent1">'), data.lastIndexOf('<div class="blockcontent">'));
    var _result = __result.split('<div class="cell blockdiff');

    for (var i = 1; i < _result.length; i++) {
        var result = _result[i];

        // name
        var _name = result.substring(result.indexOf('class="cell_imform_name">') + 'class="cell_imform_name">'.length, result.indexOf('<div class="cell_imform_kvs">'));
        _name = '<a href="#" class="nameinfo">' + _name;
        _name = _name.replace(/<\/div>/g, '');
        document.write(_name);
        var name = document.getElementsByClassName('nameinfo')[i-1].innerText;

        // image
        var _image = result.substring(result.indexOf('<img referrerpolicy="no-referrer"'), result.indexOf('<span class="newname">'));
        var image = _image.substring(_image.indexOf('src="') + 'src="'.length, _image.indexOf('" alt="'));
        
        // link
        var link = pathConvert_js(result.substring(result.indexOf('<a href="') + '<a href="'.length, result.indexOf('" class="cell_poster">')));
        
        // info
        var _info = result.substring(result.indexOf('<div class="cell_imform_kvs">'), result.indexOf('<div class="cell_imform_kv cell_imform_kv_desc">')) + '</div>';
        document.write(_info);
        var info = document.getElementsByClassName('cell_imform_kvs')[i-1].innerText;
        info = info.replace(/\n/g, '{bgd_br}');
        info = info.replace(/{bgd_br}{bgd_br}/g, '');

        
        result_item =
          result_item +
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

    return result_item;
}

function getPagesParam() {
    var result_count = parseInt(data.substring(data.indexOf('<span id="result_count">') + '<span id="result_count">'.length, data.indexOf('纪录</span>')));
    if (result_count < 25) {
        return '1';
    } else {
        return Math.ceil(result_count / 24) + '';
    }
}
