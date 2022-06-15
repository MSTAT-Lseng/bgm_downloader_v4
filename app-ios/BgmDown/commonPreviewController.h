//
//  UIViewController+commonPreviewController.h
//  BgmDown
//
//  Created by 过气萌新 on 2021/7/13.
//

#import <UIKit/UIKit.h>
#import <WebKit/WebKit.h>

@interface commonPreviewController : UIViewController <WKNavigationDelegate, WKUIDelegate>


@property (strong) NSString* sType; // 搜索源类型
@property (strong) NSString* sKeyword; // 关键字相关传参
@property (weak, nonatomic) IBOutlet UINavigationItem *sNav;
@property (weak, nonatomic) IBOutlet WKWebView *pWebView;
@property (weak, nonatomic) IBOutlet UIButton *webGoBackBtn;

@end
