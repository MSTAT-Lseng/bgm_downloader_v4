//
//  aboutViewController.h
//  BgmDown
//
//  Created by 过气萌新 on 2021/6/28.
//

#import <UIKit/UIKit.h>
#import <WebKit/WebKit.h>

@interface aboutViewController : UIViewController <WKNavigationDelegate, WKUIDelegate>

@property (weak, nonatomic) IBOutlet WKWebView *aboutWebView;


@end

