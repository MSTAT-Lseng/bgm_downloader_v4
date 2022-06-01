//
//  FinderScreen.m
//  BgmDown
//
//  Created by 过气萌新 on 2021/7/7.
//

#import "FinderScreen.h"

@interface FinderScreen()

@end

@implementation FinderScreen {
    NSString *sTyp; // 搜索类型
    NSString *sPar; // 搜索参数
}

- (void)viewDidLoad {
    // Do any additional setup after loading the view.
    
    _fWebView.navigationDelegate = self;
    _fWebView.UIDelegate = self;
    
    // 隐藏 tabBar
    self.tabBarController.tabBar.hidden = YES;
    
    // 条目点按相关
    [_fWebView.configuration.userContentController addScriptMessageHandler:self name:@"sendAction"];
    
    // 加载布局
    // 判断是否显示收藏
    if ([_sCollect isEqualToString:@"YES"]) {
        [_fWebView loadFileURL:[NSURL fileURLWithPath:[[NSBundle mainBundle] pathForResource:@"index" ofType:@"htm" inDirectory:@"assets/FinderScreen"]] allowingReadAccessToURL:[NSURL fileURLWithPath:[NSBundle mainBundle].bundlePath]];
    } else {
        [_fWebView loadFileURL:[NSURL fileURLWithPath:[[NSBundle mainBundle] pathForResource:@"index_nocollect" ofType:@"htm" inDirectory:@"assets/FinderScreen"]] allowingReadAccessToURL:[NSURL fileURLWithPath:[NSBundle mainBundle].bundlePath]];
    }
}


// 条目点按相关
- (void)userContentController:(WKUserContentController *)userContentController didReceiveScriptMessage:(WKScriptMessage *)message {
    if ([message.name isEqualToString:@"sendAction"]) {
        NSLog(@"sendAction %@", message.body);
        if (_sKeyword.length < 1) {
            
            // 提示用户没有输入关键词
            UIAlertController* alert = [UIAlertController alertControllerWithTitle:@"提示" message:@"您还没有输入任何内容" preferredStyle:UIAlertControllerStyleAlert];
            UIAlertAction* ok = [UIAlertAction actionWithTitle:@"好的" style:UIAlertActionStyleDefault handler:^(UIAlertAction* action) {
                [alert dismissViewControllerAnimated: YES completion: nil];
            }];
            
            [alert addAction: ok];
            
            [self presentViewController: alert animated: YES completion: nil];
            
        } else {
            
            // 判断用户执行的类型
            if ([message.body isEqualToString:@"collection"]) {
                // 添加收藏
                // 读取已有收藏条目
                NSUserDefaults *userDefault = [NSUserDefaults standardUserDefaults];
                // 判断用户是否从未进行过收藏操作
                if ([[[userDefault dictionaryRepresentation] allKeys] containsObject:@"collection"]) {
                    // 进行过收藏操作
                    NSLog(@"continue collection.");
                    NSMutableArray *content = [userDefault objectForKey:@"collection"];
                    NSMutableArray *mutableCopyArray = [content mutableCopy]; //重要步骤操作mutableCopyArray
                    
                    [mutableCopyArray addObject:_sKeyword]; // 已有基础上添加新数据
                    [userDefault setObject: mutableCopyArray forKey:@"collection"];

                    [[NSUserDefaults standardUserDefaults] synchronize];
                } else {
                    // 直接进行 Array 数据存储
                    NSLog(@"first collection.");
                    NSArray *array = @[_sKeyword]; // 添加数据
                    [[NSUserDefaults standardUserDefaults] setObject:array forKey:@"collection"];
                    [[NSUserDefaults standardUserDefaults] synchronize];
                }
                
                // 提示收藏成功
                UIAlertController* alert = [UIAlertController alertControllerWithTitle:@"收藏成功" message:@"您可以从底部Tab栏中查找到" preferredStyle:UIAlertControllerStyleAlert];
                UIAlertAction* ok = [UIAlertAction actionWithTitle:@"好的" style:UIAlertActionStyleDefault handler:^(UIAlertAction* action) {
                    [alert dismissViewControllerAnimated: YES completion: nil];
                }];
                
                [alert addAction: ok];
                
                [self presentViewController: alert animated: YES completion: nil];
            } else if ([message.body isEqualToString:@"mikan"]) {
                // 使用蜜柑计划搜索
                
                NSString *charactersToEscape = @"?!@#$^&%*+,:;='\"`<>()[]{}/\\| ";
                NSCharacterSet *allowedCharacters = [[NSCharacterSet characterSetWithCharactersInString:charactersToEscape] invertedSet];
                NSString *encodedUrl = [_sKeyword stringByAddingPercentEncodingWithAllowedCharacters:allowedCharacters];
                
                SFSafariViewController *svc = [[SFSafariViewController alloc]initWithURL:[NSURL URLWithString:[@"https://mikanani.me/Home/Search?searchstr=" stringByAppendingString: encodedUrl]]];
                [self.navigationController presentViewController:svc animated:true completion:nil];
            } else if ([message.body isEqualToString:@"silisili"]) {
                // 使用嘶哩嘶哩搜素
                sTyp = @"silisili";
                sPar = _sKeyword;
                [self performSegueWithIdentifier:@"commonPreview" sender:nil];
            } else if ([message.body isEqualToString:@"imomoe"]) {
                // 使用樱花动漫搜索
                sTyp = @"imomoe";
                sPar = _sKeyword;
                [self performSegueWithIdentifier:@"commonPreview" sender:nil];
            } else if ([message.body isEqualToString:@"agefans"]) {
                // 使用AGE动漫搜索
                sTyp = @"agefans";
                sPar = _sKeyword;
                [self performSegueWithIdentifier:@"commonPreview" sender:nil];
            } else if ([message.body isEqualToString:@"buding520"]) {
                // 使用布丁520搜索
                sTyp = @"buding520";
                sPar = _sKeyword;
                [self performSegueWithIdentifier:@"commonPreview" sender:nil];
            }
            
        }
    }
}

// 搜索传值相关
-(void) prepareForSegue:(UIStoryboardSegue *)segue sender:(id)sender {
    if([segue.identifier isEqualToString:@"commonPreview"]){
        id pNextPage = segue.destinationViewController;
        // 判断搜索源
        if ([sTyp isEqualToString:@"silisili"]) {
            // 嘶哩嘶哩
            [pNextPage setValue:sTyp forKey: @"sType"];
            [pNextPage setValue:sPar forKey: @"sKeyword"];
        } else if ([sTyp isEqualToString:@"imomoe"]) {
            // 樱花动漫
            [pNextPage setValue:sTyp forKey: @"sType"];
            [pNextPage setValue:sPar forKey: @"sKeyword"];
        } else if ([sTyp isEqualToString:@"agefans"]) {
            // AGE动漫
            [pNextPage setValue:sTyp forKey: @"sType"];
            [pNextPage setValue:sPar forKey: @"sKeyword"];
        } else if ([sTyp isEqualToString:@"buding520"]) {
            // 布丁520
            [pNextPage setValue:sTyp forKey: @"sType"];
            [pNextPage setValue:sPar forKey: @"sKeyword"];
        }
    }
}

@end
