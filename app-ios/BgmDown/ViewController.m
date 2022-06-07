//
//  ViewController.m
//  番剧下载
//
//  Created by 过气萌新 on 2021/6/23.
//

#import "ViewController.h"
#import <AFNetworking.h>

@interface ViewController ()

@end

@implementation ViewController {
    NSString *appVersion; // app版本全局变量
    NSString *searchKeyword; // 关键词全局变量
}

- (void)viewDidLoad {
    [super viewDidLoad];
    // Do any additional setup after loading the view.
    
    appVersion = @"1.0.8"; // 初始化app版本
    
    _cWebView.navigationDelegate = self;
    _cWebView.UIDelegate = self;
    
    _search.delegate = self;
    
    _search.searchBarStyle = UISearchBarStyleMinimal;
    
    [[NSURLCache sharedURLCache] removeAllCachedResponses]; // 清除缓存
    
    // 番剧日历跳转到查找器相关
    [_cWebView.configuration.userContentController addScriptMessageHandler:self name:@"searchCalendar"];
    
    // 请求应用初始化配置
    AFHTTPSessionManager *manager2 = [AFHTTPSessionManager manager];
    [manager2 GET:@"https://chulisheng.gitee.io/bgm_downloader/config.json" parameters:nil headers:nil progress:nil success:^(NSURLSessionDataTask * _Nonnull task, id  _Nullable responseObject) {
        // 解析 JSON
        NSDictionary *acjson = (NSDictionary *) responseObject;
        
        // 判断应用版本
        if ([acjson[@"latest_version_ios"] isEqualToString:appVersion]) {
            NSLog(@"latest version.");
        } else {
            // 提示新版本
            UIAlertController *alertController = [UIAlertController alertControllerWithTitle:[@"发现新版本 " stringByAppendingString:acjson[@"latest_version_ios"]] message:[@"更新日志：\n" stringByAppendingString:acjson[@"update_log_ios"]] preferredStyle:UIAlertControllerStyleAlert];
            UIAlertAction *okAction = [UIAlertAction actionWithTitle:@"好的" style:UIAlertActionStyleDefault handler:^(UIAlertAction * _Nonnull action) {
            }];
            UIAlertAction *cancelAction = [UIAlertAction actionWithTitle:@"下载新版本" style:UIAlertActionStyleCancel handler:^(UIAlertAction * _Nonnull action) {
                [[UIApplication sharedApplication] openURL:[NSURL URLWithString:acjson[@"download_url_ios"]] options:@{} completionHandler:^(BOOL success) {}]; // 打开下载页
            }];
            
            [alertController addAction:okAction];
            [alertController addAction:cancelAction];
            
            [self presentViewController:alertController animated:YES completion:nil];
        }
        
        // 判断应用可用状态
        NSLog(@"app available status %@", acjson[@"available"]);
        if (acjson[@"available"] == @YES) {
            NSLog(@"app available");
        } else {
            NSLog(@"app unavailable");
            exit(0);
        }
    } failure:^(NSURLSessionDataTask * _Nullable task, NSError * _Nonnull error) {
        NSLog(@"appConfig: failure: %@", error.localizedDescription);
    }];
    
}

- (void)viewWillAppear:(BOOL)animated {
    // 显示 tabBar
    self.tabBarController.tabBar.hidden = NO;
    
    // 加载番剧日历提示
    [_cWebView loadFileURL:[NSURL fileURLWithPath:[[NSBundle mainBundle] pathForResource:@"loading" ofType:@"htm" inDirectory:@"assets/calendar"]] allowingReadAccessToURL:[NSURL fileURLWithPath:[NSBundle mainBundle].bundlePath]];
    
    // 请求番剧日历 JSON
    AFHTTPSessionManager *manager = [AFHTTPSessionManager manager];
    [manager GET:@"https://api.bgm.tv/calendar" parameters:nil headers:nil progress:nil success:^(NSURLSessionDataTask * _Nonnull task, id  _Nullable responseObject) {
        NSString *jsonData = [self transformationToString:responseObject]; // 将获取到的 responseObject 转化为 JSON 串
        NSString *jsonData_safe = [[jsonData stringByReplacingOccurrencesOfString:@"'"withString:@"\\'"/*单引号转义*/] stringByReplacingOccurrencesOfString:@"\n"withString:@"" /*禁止换行*/]; // 转化为安全字符串
        NSString *cHeader = [self getCalendarHTMLHeader]; // 获取 HTML 头
        NSString *cFooter = [self getCalendarHTMLFooter]; // 获取 HTML 尾
        [self->_cWebView loadHTMLString:[[cHeader stringByAppendingString: jsonData_safe] stringByAppendingString: cFooter] baseURL:nil];
    } failure:^(NSURLSessionDataTask * _Nullable task, NSError * _Nonnull error) {
        NSLog(@"bgmCalendar: failure: %@", error.localizedDescription);
        // 出现错误
        [self->_cWebView loadFileURL:[NSURL fileURLWithPath:[[NSBundle mainBundle] pathForResource:@"failed" ofType:@"htm" inDirectory:@"assets/calendar"]] allowingReadAccessToURL:[NSURL fileURLWithPath:[NSBundle mainBundle].bundlePath]];
    }];
}

// 番剧日历跳转到查找器相关
- (void)userContentController:(WKUserContentController *)userContentController didReceiveScriptMessage:(WKScriptMessage *)message {
    if ([message.name isEqualToString:@"searchCalendar"]) {
        searchKeyword = message.body; // 设置关键词全局变量
        [self performSegueWithIdentifier:@"FinderScreenShow" sender:nil];
    }
}


// 搜索框提交事件
- (void)searchBarSearchButtonClicked:(UISearchBar *)searchBar {
    searchKeyword = self.search.text; // 设置关键词全局变量
    [self performSegueWithIdentifier:@"FinderScreenShow" sender:nil];
}

// 传值相关
-(void) prepareForSegue:(UIStoryboardSegue *)segue sender:(id)sender {
    if([segue.identifier isEqualToString:@"FinderScreenShow"]){
        id pNextPage = segue.destinationViewController;
        [pNextPage setValue:searchKeyword forKey: @"sKeyword"];
        [pNextPage setValue:@"YES" forKey: @"sCollect"];
    }
}

// 字典或者数组转化成 JSON 串
- (NSString *)transformationToString:(id )transition{
    NSString *jsonString = nil;
    NSError *error;
    NSData *jsonData = [NSJSONSerialization dataWithJSONObject:transition options:NSJSONWritingPrettyPrinted error:&error];
    if (! jsonData) {
        NSLog(@"Got an error: %@", error);
        return @"转化失败";
    } else {
        jsonString = [[NSString alloc] initWithData:jsonData encoding:NSUTF8StringEncoding];
        return jsonString;
    }
}

// 获取番剧日历HTML头
- (NSString *)getCalendarHTMLHeader {
    return @"<!DOCTYPE html><html><head><meta charset=\"UTF-8\"><meta name=\"viewport\" content=\"width=device-width,initial-scale=1,shrink-to-fit=no,user-scalable=no\"><title>bgmCalendarKernel</title></head><body><script>try{for(var json_string='";
}

// 获取番剧日历HTML尾
- (NSString *)getCalendarHTMLFooter {
    return @"',json_object=JSON.parse(json_string),week=0;week<json_object.length;week++){var json_week_object=json_object[week];document.write(\"<h1>\"+json_week_object.weekday.cn+\"</h1>\");for(var item=0;item<json_week_object.items.length;item++){var json_item_object=json_week_object.items[item],item_image=\"\",item_name_cn=\"\";try{item_name_cn=\"\"==json_item_object.name_cn?json_item_object.name:json_item_object.name_cn}catch(e){item_name_cn=json_item_object.name}try{item_image=json_item_object.images.common}catch(e){item_image=\"https://wx1.sinaimg.cn/mw2000/006BZCh2ly1gq2rlpola5j304g06oq2s.jpg\"}document.write('<div class=\"item_frame\" onclick=\"window.webkit.messageHandlers.searchCalendar.postMessage(\\''+item_name_cn.replace(\"'\",\"\\\\\\\\'\")+'\\')\"><img src=\"'+item_image+'\"><span>'+item_name_cn+\"</span></div>\")}document.write('<div class=\"clear\"></div>')}}catch(e){document.write(e)}</script><style>body{font-family:Arial,Helvetica,sans-serif;word-break:break-all;padding:5px;padding-top: 0;}h1{font-size:19px;margin:0;padding:0;padding-bottom:5px;color:#4f4f4f}.item_frame{float:left;margin-right:5px;margin-bottom:5px;width:82px;height:120px}.item_frame img{width:80px;height:80px;border-radius:3px;object-fit:cover;display:block;margin-bottom:3px;box-shadow:0 1px 4px #cfcfcf}.item_frame span{font-size:12px;display:-webkit-box;-webkit-box-orient:vertical;-webkit-line-clamp:2;overflow:hidden;color:#555}.clear{clear:both;margin-bottom:10px}</style></body></html>";
}

@end
