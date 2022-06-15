//
//  collectionView.m
//  BgmDown
//
//  Created by 过气萌新 on 2021/7/10.
//

#import "collectionView.h"

@interface collectionView ()

@end

@implementation collectionView {
    bool isCollection; // 当前是否有收藏条目
    NSArray *sKwd; // 收藏的关键词寄存
    NSString *searchKeyword; // 点按跳转寄存器
}

- (void)viewDidLoad {
    [super viewDidLoad];
    // Do any additional setup after loading the view.
    
    _collectionTableView.dataSource = self;
    _collectionTableView.delegate = self;
}

// 刷新列表
- (void)viewWillAppear:(BOOL)animated {
    // 显示 tabBar
    self.tabBarController.tabBar.hidden = NO;
    
    [self requestdata]; // 获取最新数据
    [self.collectionTableView reloadData]; // 刷新列表
}

// 请求数据
- (void)requestdata {
    // 读取数据
    // 读取已有收藏条目
    NSUserDefaults *userDefault = [NSUserDefaults standardUserDefaults];
    // 判断用户是否从未进行过收藏操作
    if ([[[userDefault dictionaryRepresentation] allKeys] containsObject:@"collection"]) {
        // 进行过收藏操作
        // 判断目前是否有收藏条目
        NSArray *citem = [userDefault arrayForKey:@"collection"]; // 读取收藏信息
        if ([citem count] == 0) {
            isCollection = false; // 当前没有收藏条目
            sKwd = [NSArray arrayWithObjects:@"当前无收藏条目", nil]; // 设定提示
        } else {
            isCollection = true; // 有收藏条目
            sKwd = citem;
        }
    } else {
        isCollection = false; // 当前没有收藏条目
        sKwd = [NSArray arrayWithObjects:@"当前无收藏条目", nil]; // 设定提示
    }
}

// 返回行数
- (NSInteger)tableView:(UITableView *)tableView numberOfRowsInSection:(NSInteger)section {
    return [sKwd count];
}

// 添加数据
- (UITableViewCell *)tableView:(UITableView *)tableView cellForRowAtIndexPath:(NSIndexPath *)indexPath {
    static NSString *cellID = @"moreCell";
    UITableViewCell *cell = [[UITableViewCell alloc]initWithStyle:UITableViewCellStyleSubtitle reuseIdentifier:cellID];
    
    cell.textLabel.text = [sKwd objectAtIndex:indexPath.row];
    
    return cell;
}

- ( UISwipeActionsConfiguration *)tableView:(UITableView *)tableView trailingSwipeActionsConfigurationForRowAtIndexPath:(NSIndexPath *)indexPath {
    // 删除收藏条目
    UIContextualAction *deleteRowAction = [UIContextualAction contextualActionWithStyle:UIContextualActionStyleDestructive title:@"删除" handler:^(UIContextualAction * _Nonnull action, __kindof UIView * _Nonnull sourceView, void (^ _Nonnull completionHandler)(BOOL)) {
        
        NSMutableArray *clMutableArray = [self->sKwd mutableCopy];
        [clMutableArray removeObjectAtIndex:indexPath.row]; // 删除数据行
        
        // 更新磁盘中的数据
        NSUserDefaults *userDefault = [NSUserDefaults standardUserDefaults];
        [userDefault setObject: clMutableArray forKey:@"collection"];
        [[NSUserDefaults standardUserDefaults] synchronize];
        
        self->sKwd = [clMutableArray copy]; // 更新列表中的数据
        
        // 用户删光所有数据
        if ([self->sKwd count] == 0) {
            self->isCollection = false; // 当前没有收藏条目
            self->sKwd = [NSArray arrayWithObjects:@"当前无收藏条目", nil]; // 增加提示行
        } else {
            self->isCollection = true; // 当前有收藏条目
        }
        
        completionHandler (YES);
        [self.collectionTableView reloadData]; // 刷新列表
    }];
    deleteRowAction.backgroundColor = [UIColor redColor];
    
    UISwipeActionsConfiguration *config = [UISwipeActionsConfiguration configurationWithActions:@[deleteRowAction]];
    return config;
}

// 点击事件
- (void)tableView:(UITableView *)tableView didSelectRowAtIndexPath:(NSIndexPath *)indexPath {
    // 判断是否有收藏条目
    if (isCollection) {
        searchKeyword = [sKwd objectAtIndex:indexPath.row]; // 设置跳转寄存器信息
        [self performSegueWithIdentifier:@"finderShow" sender:nil];
    } else {
        // 没有收藏条目
        // 不进行任何反馈
    }
    
}

// 传值相关
-(void) prepareForSegue:(UIStoryboardSegue *)segue sender:(id)sender {
    if([segue.identifier isEqualToString:@"finderShow"]){
        id pNextPage = segue.destinationViewController;
        [pNextPage setValue:searchKeyword forKey: @"sKeyword"];
        [pNextPage setValue:@"NO" forKey: @"sCollect"];
    }
}

@end
