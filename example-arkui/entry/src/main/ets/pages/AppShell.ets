import { ComposeListItem, ContentItem, OperateItem, SymbolGlyphModifier, uiMaterial } from '@kit.ArkUI';

// Full-screen benchmark mirroring the Compose "App shell" scene: a Navigation with a large
// collapsing title and menu actions, grouped list content, and the floating glass bottom tab bar.
@Entry
@Component
struct AppShell {
  @State tab: number = 0;
  @StorageProp('tabs') tabs: number = 3;
  @StorageProp('variant') variant: string = '';
  @State wifi: boolean = true;
  @State bluetooth: boolean = false;

  @Builder
  row(title: string, value: string) {
    ComposeListItem({
      contentItem: { primaryText: title },
      operateItem: { text: value, arrow: { value: $r('sys.media.ohos_ic_public_arrow_right') } }
    })
  }

  @Builder
  toggleRow(title: string, on: boolean, change: (on: boolean) => void) {
    ComposeListItem({
      contentItem: { primaryText: title },
      operateItem: { switch: { isCheck: on, onChange: change } }
    })
  }

  @Builder
  page(name: string) {
    Navigation() {
      List({ space: 12 }) {
        ListItemGroup() {
          ListItem() { this.toggleRow('WLAN', this.wifi, (on: boolean) => { this.wifi = on; }) }
          ListItem() { this.toggleRow('Bluetooth', this.bluetooth, (on: boolean) => { this.bluetooth = on; }) }
          ListItem() { this.row('Mobile network', 'On') }
        }.backgroundColor($r('sys.color.comp_background_list_card')).borderRadius(20).padding(4)
        .divider({ strokeWidth: 0.5, startMargin: 12, endMargin: 12, color: $r('sys.color.comp_divider') })
        ListItemGroup() {
          ListItem() { this.row('Display & brightness', '') }
          ListItem() { this.row('Sounds & vibration', '') }
          ListItem() { this.row('Notifications', '3') }
          ListItem() { this.row('Storage', '64 GB') }
          ListItem() { this.row('Battery', '82%') }
        }.backgroundColor($r('sys.color.comp_background_list_card')).borderRadius(20).padding(4)
        .divider({ strokeWidth: 0.5, startMargin: 12, endMargin: 12, color: $r('sys.color.comp_divider') })
        ListItemGroup() {
          ListItem() { this.row('Apps', '') }
          ListItem() { this.row('Security', '') }
          ListItem() { this.row('Privacy', '') }
          ListItem() { this.row('About phone', '') }
        }.backgroundColor($r('sys.color.comp_background_list_card')).borderRadius(20).padding(4)
        .divider({ strokeWidth: 0.5, startMargin: 12, endMargin: 12, color: $r('sys.color.comp_divider') })
      }
      .width('100%').height('100%').padding({ left: 16, right: 16 })
      .contentEndOffset(96).scrollBar(BarState.Off)
    }
    .title(name)
    .titleMode(this.variant === 'mini' ? NavigationTitleMode.Mini : NavigationTitleMode.Full)
    .hideBackButton(true)
    .menus([
      { value: 'Search', symbolIcon: new SymbolGlyphModifier($r('sys.symbol.magnifyingglass')) },
      { value: 'More', symbolIcon: new SymbolGlyphModifier($r('sys.symbol.dot_grid_2x2')) },
    ])
    .backgroundColor($r('sys.color.background_secondary'))
  }

  build() {
    Tabs({ barPosition: BarPosition.End, index: this.tab }) {
      TabContent() { this.page('Settings') }
        .tabBar(new BottomTabBarStyle({ normal: new SymbolGlyphModifier($r('sys.symbol.house')) }, 'Home'))
      TabContent() { this.page('Favorites') }
        .tabBar(new BottomTabBarStyle({ normal: new SymbolGlyphModifier($r('sys.symbol.heart')) }, 'Favorites'))
      if (this.tabs >= 3) {
        TabContent() { this.page('Profile') }
          .tabBar(new BottomTabBarStyle({ normal: new SymbolGlyphModifier($r('sys.symbol.person')) }, 'Profile'))
      }
      if (this.tabs >= 4) {
        TabContent() { this.page('Messages') }
          .tabBar(new BottomTabBarStyle({ normal: new SymbolGlyphModifier($r('sys.symbol.bell')) }, 'Messages'))
      }
      if (this.tabs >= 5) {
        TabContent() { this.page('Me') }
          .tabBar(new BottomTabBarStyle({ normal: new SymbolGlyphModifier($r('sys.symbol.gearshape')) }, 'Me'))
      }
    }
    .width('100%').height('100%')
    .barOverlap(true)
    .barFloatingStyle({
      barSideMargin: 16,
      barBottomMargin: 10,
      systemMaterial: new uiMaterial.ImmersiveMaterial({
        style: uiMaterial.ImmersiveStyle.REGULAR,
        interactive: true,
      })
    })
    .onChange((index: number) => { this.tab = index; })
  }
}
