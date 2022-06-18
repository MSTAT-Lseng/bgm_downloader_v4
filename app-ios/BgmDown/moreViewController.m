//
//  moreViewController.m
//  番剧下载
//
//  Created by 过气萌新 on 2021/6/25.
//

#import "moreViewController.h"

@interface moreViewController ()

@end

@implementation moreViewController {
    NSArray *sName;
    NSArray *sDetail;
}

- (void)viewDidLoad {
    [super viewDidLoad];
    // Do any additional setup after loading the view.
    
    sName = [NSArray arrayWithObjects:@"使用教程",
             @"关于",
             @"隐私政策",
             @"联系邮箱", nil];
    sDetail = [NSArray arrayWithObjects:@"番剧下载 iOS 版本使用教程",
            @"番剧下载 iOS",
            @"",
            @"ms_tat@163.com", nil];
    
    _moreTableView.dataSource = self;
    _moreTableView.delegate = self;
}

// 返回行数
- (NSInteger)tableView:(UITableView *)tableView numberOfRowsInSection:(NSInteger)section {
    return [sName count];
}

// 添加数据
- (UITableViewCell *)tableView:(UITableView *)tableView cellForRowAtIndexPath:(NSIndexPath *)indexPath {
    static NSString *cellID = @"moreCell";
    UITableViewCell *cell = [[UITableViewCell alloc]initWithStyle:UITableViewCellStyleSubtitle reuseIdentifier:cellID];
    
    cell.textLabel.text = [sName objectAtIndex:indexPath.row];
    cell.detailTextLabel.text = [sDetail objectAtIndex:indexPath.row];
    cell.detailTextLabel.textColor = UIColor.secondaryLabelColor;
    
    return cell;
}

// 点击事件
- (void)tableView:(UITableView *)tableView didSelectRowAtIndexPath:(NSIndexPath *)indexPath {
    
    SFSafariViewController *tutorialsvc = [[SFSafariViewController alloc]initWithURL:[NSURL URLWithString:@"http://b.mstat.top/index.php/archives/136/"]];
    
    SFSafariViewController *privatesvc = [[SFSafariViewController alloc]initWithURL:[NSURL URLWithString:@"http://b.mstat.top/bgm_downloader/private/?from=iOS"]];
    
    switch (indexPath.row) {
        case 0:
            [self.navigationController presentViewController:tutorialsvc animated:true completion:nil]; // 打开教程
            break;
        case 1:
            [self performSegueWithIdentifier:@"AboutScreenShow" sender:self];
            break;
        case 2:
            [self.navigationController presentViewController:privatesvc animated:true completion:nil]; // 隐私政策
            break;
        case 3:
            [[UIApplication sharedApplication] openURL:[NSURL URLWithString:[@"mailto://" stringByAppendingString: [sDetail objectAtIndex:indexPath.row]]] options:@{} completionHandler:^(BOOL success) {}]; // 联系邮箱
            break;
            
        default:
            break;
    }
}

@end
