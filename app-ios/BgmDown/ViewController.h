//
//  ViewController.h
//  番剧下载
//
//  Created by 过气萌新 on 2021/6/23.
//

#import <UIKit/UIKit.h>
#import <WebKit/WebKit.h>

@interface ViewController : UIViewController <WKNavigationDelegate, WKUIDelegate, UISearchBarDelegate>

@property (weak, nonatomic) IBOutlet WKWebView *cWebView;
@property (weak, nonatomic) IBOutlet UISearchBar *search;

@end

