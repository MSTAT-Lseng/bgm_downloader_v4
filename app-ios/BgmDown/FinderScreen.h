//
//  FinderScreen.h
//  BgmDown
//
//  Created by 过气萌新 on 2021/7/7.
//

#import <UIKit/UIKit.h>
#import <WebKit/WebKit.h>
#import <SafariServices/SafariServices.h>

@interface FinderScreen : UIViewController <WKNavigationDelegate, WKUIDelegate>

@property (strong) NSString* sKeyword; // 搜索关键词接收传值
@property (strong) NSString* sCollect; // 是否显示收藏条目传值
@property (weak, nonatomic) IBOutlet WKWebView *fWebView;

@end
