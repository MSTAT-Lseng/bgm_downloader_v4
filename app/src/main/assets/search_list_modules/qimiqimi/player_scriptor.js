setInterval(function(){
    if (typeof MacPlayer.PlayUrl === 'undefined') {} else {
        window.location.href = '/qimiqimidz/index.php?url=' + MacPlayer.PlayUrl;
    }
}, 500);
