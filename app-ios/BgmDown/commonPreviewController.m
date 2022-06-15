//
//  UIViewController+commonPreviewController.m
//  BgmDown
//
//  Created by 过气萌新 on 2021/7/13.
//

#import "commonPreviewController.h"
#import "MBProgressHUD.h"

@implementation commonPreviewController {
    NSString *customFlag; // 自定义标记
    NSString *webloading; // 正在加载寄存器
    NSString *safeKeyword; // 经过处理的安全关键词寄存器
    NSString *safariUrl; // 当前页面链接寄存器
    NSString *isSubmitImomoe; // 樱花动漫提交标记
    NSString *isSubmitAgefans; // AGE动漫提交标记
    MBProgressHUD *HUD; // 加载框
}

- (void)viewDidLoad {
    [super viewDidLoad];
    
    safariUrl = @"http://b.mstat.top/bgm_downloader/go-ios-pt"; // 初始化当前链接寄存器
    isSubmitImomoe = @"NO"; // 初始化樱花动漫提交标记
    isSubmitAgefans = @"NO"; // 初始化AGE动漫提交标记
    webloading = @"NO"; // 初始化正在加载寄存器
    customFlag = @" "; // 初始化自定义标记
    
    // 安全关键词寄存器相关配置
    safeKeyword = [_sKeyword stringByReplacingOccurrencesOfString:@"\"" withString:@"&quot;"];
    safeKeyword = [safeKeyword stringByReplacingOccurrencesOfString:@"\n" withString:@""]; // 安全字符串
    
    // 初始化加载框
    HUD = [[MBProgressHUD alloc] init];
    [self.view addSubview:HUD];
    HUD.mode = MBProgressHUDModeIndeterminate; // 菊花样式
    HUD.label.text = @"加载中..."; // 提示文本
    // 初始化 WebView 代理
    _pWebView.navigationDelegate = self;
    _pWebView.UIDelegate = self;
    _pWebView.navigationDelegate = self;
    
    // 判断搜索源类型
    if ([_sType isEqualToString:@"silisili"]) {
        
        // 嘶哩嘶哩搜索源
        _sNav.title = @"嘶哩嘶哩"; // 设置标题栏文字
        // 加载提交器
        NSString *urlStr = @"http://m.silisili.in/search.html";
        NSURL *url = [NSURL URLWithString:urlStr];
        NSURLRequest *request = [[NSURLRequest alloc] initWithURL:url];
        [_pWebView loadRequest:request];
        
    } else if ([_sType isEqualToString:@"imomoe"]) {
        
        // 樱花动漫搜索源
        _sNav.title = @"樱花动漫"; // 设置标题栏文字
        // 加载提交器
        NSString *urlStr = @"http://m.imomoe.la/search.asp";
        NSURL *url = [NSURL URLWithString:urlStr];
        NSURLRequest *request = [[NSURLRequest alloc] initWithURL:url];
        [_pWebView loadRequest:request];
        
    } else if ([_sType isEqualToString:@"agefans"]) {
        
        // AGE动漫搜索源
        _sNav.title = @"AGE动漫"; // 设置标题栏文字
        // 加载提交器
        NSString *urlStr = @"https://www.agefans.cc/";
        NSURL *url = [NSURL URLWithString:urlStr];
        NSURLRequest *request = [[NSURLRequest alloc] initWithURL:url];
        [_pWebView loadRequest:request];
        
    } else if ([_sType isEqualToString:@"buding520"]) {
        
        // 布丁520搜索源
        // 加载提交器
        NSString *urlStr = @"http://buding520.com/search_pre.php";
        NSURL *url = [NSURL URLWithString:urlStr];
        NSURLRequest *request = [[NSURLRequest alloc] initWithURL:url];
        [_pWebView loadRequest:request];
        
    }
    
    // 弹出第一次使用提示，读取UserDefaults
    NSUserDefaults *userDefault = [NSUserDefaults standardUserDefaults];
    // 判断用户是否收到过提示
    if ([[[userDefault dictionaryRepresentation] allKeys] containsObject:@"readPreviewControllerV2"]) {
        // 收到过提示
    } else {
        // 没有收到过提示，设置收到过提示
        [[NSUserDefaults standardUserDefaults] setObject:@"YES" forKey:@"readPreviewControllerV2"];
        [[NSUserDefaults standardUserDefaults] synchronize];
        // 提示相关信息
        UIAlertController* alert = [UIAlertController alertControllerWithTitle:@"操作方法" message:@"导航栏 ← 键功能：\n1. 在有加载提示时在导航栏中点击 ← 键，可隐藏当前页面加载提示（适用于页面已经加载完成但依然提示正在加载情况）。\n2.在没有加载提示时在导航栏中点击 ← 键，可返回上一页。\n\n点按导航栏纸飞机键可在Safari中打开当前页面。" preferredStyle:UIAlertControllerStyleAlert];
        UIAlertAction* ok = [UIAlertAction actionWithTitle:@"好" style:UIAlertActionStyleDefault handler:^(UIAlertAction* action) {
            [alert dismissViewControllerAnimated: YES completion: nil];
        }];
        [alert addAction: ok];
        [self presentViewController: alert animated: YES completion: nil];
    }
    
}

- (void)webView:(WKWebView *)webView didStartProvisionalNavigation:(WKNavigation *)navigation {
    // 拦截链接到Safari寄存器
    safariUrl = [webView.URL absoluteString];
    webloading = @"YES"; // 设置正在加载标志
    [HUD showAnimated:YES]; // 显示加载框
}

// 通用截取视频方法
- (void)commongetVideo {
    customFlag = @" "; // 取消Flag
    [_pWebView evaluateJavaScript:@"document.getElementsByTagName(\"video\")[0].src;" completionHandler:^(id _Nullable response, NSError * _Nullable error) {
        
        if (!error) {
            UIAlertController *alertController = [UIAlertController alertControllerWithTitle:@"发现视频资源" message:response preferredStyle:UIAlertControllerStyleAlert];
            UIAlertAction *okAction = [UIAlertAction actionWithTitle:@"好的" style:UIAlertActionStyleDefault handler:^(UIAlertAction * _Nonnull action) {
            }];
            UIAlertAction *cancelAction = [UIAlertAction actionWithTitle:@"复制链接" style:UIAlertActionStyleCancel handler:^(UIAlertAction * _Nonnull action) {
                UIPasteboard *pasteboard = [UIPasteboard generalPasteboard];
                pasteboard.string = response;
            }];
            
            [alertController addAction:okAction];
            [alertController addAction:cancelAction];
            
            [self presentViewController:alertController animated:YES completion:nil];
        }
        
    }];
}

// 页面相关处理
- (void)pageTaskInf {
    safariUrl = [_pWebView.URL absoluteString];
    [HUD hideAnimated:YES]; // 隐藏加载框
    webloading = @"NO"; // 取消正在加载标志
    // 更改 a 的 target 属性
    [_pWebView evaluateJavaScript:@"var elements = document.getElementsByTagName('a');  for(var i = 0; i < elements.length; i++){   elements[i].target = '_self'; }" completionHandler:^(id _Nullable response, NSError * _Nullable error) {}];
    NSString *purl = safariUrl; // 获取当前链接
    // 判断搜索源
    if ([_sType isEqualToString:@"silisili"]) {
        
        // 嘶哩嘶哩
        // 检测当前是否是播放器
        if ([customFlag isEqualToString:@"silisili_playvideo"]) {
            [self commongetVideo]; // 截取视频
        } else {
            if ([purl containsString:@"m.silisili.in/search.html"]) {
                // 提交搜索请求
                [_pWebView evaluateJavaScript:[[@"document.getElementById(\"keyword\").value = \"" stringByAppendingString:safeKeyword] stringByAppendingString: @"\"; document.getElementsByTagName(\"form\")[0].submit();"] completionHandler:^(id _Nullable response, NSError * _Nullable error) {}];
            } else if ([purl containsString:@"m.silisili.in/play/"]) {
                customFlag = @"silisili_playvideo"; // 自定义播放器Flag
                [_pWebView evaluateJavaScript:@"window.location.href = document.getElementsByTagName(\"iframe\")[0].src;" completionHandler:^(id _Nullable response, NSError * _Nullable error) {}];
            }
        }
        
    } else if ([_sType isEqualToString:@"imomoe"]) {
        
        // 樱花动漫
        if ([customFlag isEqualToString:@"imomoe_playvideo"]) {
            [self commongetVideo]; // 截取视频
        } else {
            if ([purl containsString:@"m.imomoe.la/search.asp"]) {
                
                // 提交搜索请求
                if ([isSubmitImomoe isEqualToString:@"NO"]) {
                    isSubmitImomoe = @"YES";
                    [_pWebView evaluateJavaScript:[[@"document.getElementById(\"bdcs-search-form-input\").value = \"" stringByAppendingString:safeKeyword] stringByAppendingString: @"\"; document.getElementById(\"searchinput\").submit();"] completionHandler:^(id _Nullable response, NSError * _Nullable error) {}];
                }
                
            } else if ([purl containsString:@"m.imomoe.la/player"]) {
                customFlag = @"imomoe_playvideo"; // 自定义播放器Flag
                [_pWebView evaluateJavaScript:@"window.location.href = document.getElementsByTagName(\"iframe\")[0].src;" completionHandler:^(id _Nullable response, NSError * _Nullable error) {}];
            }
        }
        
    } else if ([_sType isEqualToString:@"agefans"]) {
        
        // AGE动漫
        // 提交搜索请求
        if ([isSubmitAgefans isEqualToString:@"NO"]) {
            isSubmitAgefans = @"YES";
            [_pWebView evaluateJavaScript:[[@"document.getElementById(\"top_search_input\").value = \"" stringByAppendingString:safeKeyword] stringByAppendingString: @"\"; document.getElementById(\"top_search_from\").submit();"] completionHandler:^(id _Nullable response, NSError * _Nullable error) {}];
        } else if ([customFlag isEqualToString:@"agefans_playvideo"]) {
            [self commongetVideo];
        } else if ([purl containsString:@"www.agefans.cc/play"]) {
            customFlag = @"agefans_playvideo"; // 自定义播放器Flag
            [_pWebView evaluateJavaScript:@"setTimeout(\"window.location.href = document.getElementById('age_playfram').src;\", 2000);" completionHandler:^(id _Nullable response, NSError * _Nullable error) {}];
        }
        
    } else if ([_sType isEqualToString:@"buding520"]) {
        
        // 布丁520
        // 提交搜索请求
        if ([purl containsString:@"buding520.com/search_pre.php"]) {
            [_pWebView evaluateJavaScript:[[@"document.getElementsByName(\"searchword\")[1].value = \"" stringByAppendingString:safeKeyword] stringByAppendingString: @"\"; document.getElementsByName(\"formsearch\")[1].submit();"] completionHandler:^(id _Nullable response, NSError * _Nullable error) {}];
        } else if ([customFlag isEqualToString:@"buding520_playvideo"]) {
            customFlag = @" "; // 取消Flag
            [_pWebView evaluateJavaScript:@"function getQueryVariable(variable){var query = window.location.search.substring(1);var vars = query.split(\"&\");for (var i=0;i<vars.length;i++) {var pair = vars[i].split(\"=\");if(pair[0] == variable){return pair[1];}}return(false);}  getQueryVariable(\"vid\");" completionHandler:^(id _Nullable response, NSError * _Nullable error) {
                UIAlertController *alertController = [UIAlertController alertControllerWithTitle:@"发现视频资源" message:response preferredStyle:UIAlertControllerStyleAlert];
                UIAlertAction *okAction = [UIAlertAction actionWithTitle:@"好的" style:UIAlertActionStyleDefault handler:^(UIAlertAction * _Nonnull action) {
                }];
                UIAlertAction *cancelAction = [UIAlertAction actionWithTitle:@"复制链接" style:UIAlertActionStyleCancel handler:^(UIAlertAction * _Nonnull action) {
                    UIPasteboard *pasteboard = [UIPasteboard generalPasteboard];
                    pasteboard.string = response;
                }];
                
                [alertController addAction:okAction];
                [alertController addAction:cancelAction];
                
                [self presentViewController:alertController animated:YES completion:nil];
            }];
        } else if ([purl hasSuffix:@".html"]) {
            customFlag = @"buding520_playvideo"; // 自定义播放器Flag
            [_pWebView evaluateJavaScript:@"window.location.href = document.getElementById(\"playiframe\").src;" completionHandler:^(id _Nullable response, NSError * _Nullable error) {}];
        }
        
    }
    
}


// 页面注入、链接拦截相关
- (void)webView:(WKWebView *)webView didFinishNavigation:(WKNavigation *)navigation {
    [self pageTaskInf]; // 页面相关处理
}

// 在Safari中打开按钮点击
- (IBAction)safaribtnclick:(id)sender {
    [[UIApplication sharedApplication] openURL:[NSURL URLWithString:safariUrl] options:@{} completionHandler:^(BOOL success) {}]; // 打开链接
}

// 返回上一页
- (void)webgoback {
    if (_pWebView.canGoBack==YES) {
        [_pWebView goBack];
    }else{
        // 提示已经是第一页
        UIAlertController* alert = [UIAlertController alertControllerWithTitle:@"提示" message:@"已经是第一页了" preferredStyle:UIAlertControllerStyleAlert];
        UIAlertAction* ok = [UIAlertAction actionWithTitle:@"好" style:UIAlertActionStyleDefault handler:^(UIAlertAction* action) {
            [alert dismissViewControllerAnimated: YES completion: nil];
        }];
        [alert addAction: ok];
        [self presentViewController: alert animated: YES completion: nil];
    }
}

// 返回上一Web页按钮点击
- (IBAction)webgoback:(id)sender {
    if ([webloading isEqualToString:@"YES"]) {
        // 打断假死状态
        [self pageTaskInf]; // 页面相关处理
    } else {
        [self webgoback]; // 返回上一页
    }
}

@end
