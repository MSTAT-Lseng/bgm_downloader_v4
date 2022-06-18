//
//  slViewController.m
//  番剧下载
//
//  Created by 过气萌新 on 2021/6/24.
//

#import "slViewController.h"

@interface slViewController ()

@end

@implementation slViewController {
    NSArray *sName;
    NSArray *sUrl;
}

- (void)viewDidLoad {
    [super viewDidLoad];
    // Do any additional setup after loading the view.
    
    sName = [NSArray arrayWithObjects:@"蜜柑计划",
             @"嘶哩嘶哩",
             @"樱花动漫",
             @"AGE动漫",
             @"布丁520",
             @"ACG.RIP",
             @"奇米奇米",
             @"风车动漫",
             @"漫岛TV",
             @"动漫岛",
             @"ZzzFun",
             @"EnliEnli",
             @"AcFun 弹幕视频网", nil];
    sUrl = [NSArray arrayWithObjects:@"https://mikanani.me/",
            @"http://www.silisili.in/",
            @"http://www.imomoe.ai/",
            @"https://www.agefans.cc/",
            @"http://buding520.com/",
            @"https://acg.rip/",
            @"http://www.qimiqimi.co/",
            @"http://www.fengchedm.tv/",
            @"https://www.mandao.tv/",
            @"http://dmd55.com/",
            @"http://www.zzzfun.com/",
            @"https://enlienli.com/",
            @"https://www.acfun.cn/", nil];
    
    _slTableView.dataSource = self;
    _slTableView.delegate = self;
}

// 返回行数
- (NSInteger)tableView:(UITableView *)tableView numberOfRowsInSection:(NSInteger)section {
    return [sName count];
}

// 添加数据
- (UITableViewCell *)tableView:(UITableView *)tableView cellForRowAtIndexPath:(NSIndexPath *)indexPath {
    static NSString *cellID = @"slcell";
    UITableViewCell *cell = [[UITableViewCell alloc]initWithStyle:UITableViewCellStyleSubtitle reuseIdentifier:cellID];
    
    cell.textLabel.text = [sName objectAtIndex:indexPath.row];
    cell.detailTextLabel.text = [sUrl objectAtIndex:indexPath.row];
    cell.detailTextLabel.textColor = UIColor.secondaryLabelColor;
    
    return cell;
}

// 点击事件
- (void)tableView:(UITableView *)tableView didSelectRowAtIndexPath:(NSIndexPath *)indexPath {
    [[UIApplication sharedApplication] openURL:[NSURL URLWithString:[sUrl objectAtIndex:indexPath.row]] options:@{} completionHandler:^(BOOL success) {}]; // 打开链接
}

@end
