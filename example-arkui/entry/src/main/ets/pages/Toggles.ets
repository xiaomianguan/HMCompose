// Switch, Checkbox, Radio, and sub-tab Tabs with solid content pages, for measuring their
// animations. Mirrors the Compose "toggles" scene.
@Entry
@Component
struct Toggles {
  @State on: boolean = false;
  @State checked: boolean = false;
  @State radio: number = 0;
  private colors: string[] = ['#E84026', '#41BA41', '#0A59F7'];

  @Builder
  tab(label: string) {}

  build() {
    Column({ space: 24 }) {
      Row({ space: 40 }) {
        Toggle({ type: ToggleType.Switch, isOn: this.on }).onChange((v: boolean) => { this.on = v; })
        Checkbox().select(this.checked).onChange((v: boolean) => { this.checked = v; })
        Radio({ value: 'a', group: 'g' }).checked(this.radio === 0).onChange((v: boolean) => { if (v) this.radio = 0; })
        Radio({ value: 'b', group: 'g' }).checked(this.radio === 1).onChange((v: boolean) => { if (v) this.radio = 1; })
      }.height(48)
      Tabs() {
        ForEach(this.colors, (c: string, i: number) => {
          TabContent() {
            Column().width('100%').height('100%').backgroundColor(c)
          }.tabBar(SubTabBarStyle.of(['Recent', 'Saved', 'Shared'][i]))
        }, (c: string) => c)
      }
      .barMode(BarMode.Fixed)
      .height(360)
    }
    .width('100%').height('100%').padding({ left: 16, right: 16, top: 16 })
    .backgroundColor($r('sys.color.background_secondary'))
  }
}
