//
//  aboutViewController.m
//  BgmDown
//
//  Created by 过气萌新 on 2021/6/28.
//

#import "aboutViewController.h"

@interface aboutViewController ()

@end

@implementation aboutViewController

- (void)viewDidLoad {
    [super viewDidLoad];
    
    _aboutWebView.navigationDelegate = self;
    _aboutWebView.UIDelegate = self;
    
    // 加载关于界面
    [_aboutWebView loadFileURL:[NSURL fileURLWithPath:[[NSBundle mainBundle] pathForResource:@"index" ofType:@"htm" inDirectory:@"assets/about"]] allowingReadAccessToURL:[NSURL fileURLWithPath:[NSBundle mainBundle].bundlePath]];
}

@end
