//
//  moreViewController.h
//  番剧下载
//
//  Created by 过气萌新 on 2021/6/25.
//

#import <UIKit/UIKit.h>
#import <SafariServices/SafariServices.h>

@interface moreViewController : UIViewController <UITableViewDelegate, UITableViewDataSource>

@property(strong, nonatomic) IBOutlet UITableView *moreTableView;


@end
