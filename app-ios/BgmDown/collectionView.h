//
//  collectionView.h
//  BgmDown
//
//  Created by 过气萌新 on 2021/7/10.
//

#import <UIKit/UIKit.h>

@interface collectionView : UIViewController <UITableViewDelegate, UITableViewDataSource, UITabBarControllerDelegate, UITabBarControllerDelegate>

@property(strong, nonatomic) IBOutlet UITableView *collectionTableView;

@end
