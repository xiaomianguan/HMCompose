// Navigation push/pop for measuring the page transition: tap anywhere on the red root page to push
// the blue "Detail" page; tap the blue page to pop. Both pages carry a 20vp white bar 100vp from
// their start edge to track their offsets. Mirrors the Compose "navpush" scene.
@Entry
@Component
struct NavPush {
  private stack: NavPathStack = new NavPathStack();

  @Builder
  detail(name: string) {
    NavDestination() {
      Stack({ alignContent: Alignment.TopStart }) {
        Column().width(20).height('100%').backgroundColor('#FFFFFF').margin({ left: 100 })
      }.width('100%').height('100%').backgroundColor('#0A59F7')
        .onClick(() => { this.stack.pop(); })
    }
    .title('Detail')
  }

  build() {
    Navigation(this.stack) {
      Stack({ alignContent: Alignment.TopStart }) {
        Column().width(20).height('100%').backgroundColor('#FFFFFF').margin({ left: 100 })
      }.width('100%').height('100%').backgroundColor('#E84026')
        .onClick(() => { this.stack.pushPath({ name: 'detail' }); })
    }
    .title('Root')
    .titleMode(NavigationTitleMode.Mini)
    .hideBackButton(true)
    .navDestination(this.detail)
  }
}
