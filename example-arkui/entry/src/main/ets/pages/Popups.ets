// Popup tips and AlphabetIndexer, mirroring the Compose "popups" scene.
@Entry
@Component
struct Popups {
  @State showTip: boolean = false;
  @State showTop: boolean = false;
  private letters: string[] = ['#', 'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J', 'K', 'L', 'M', 'N', 'O', 'P', 'Q', 'R',
    'S', 'T', 'U', 'V', 'W', 'X', 'Y', 'Z'];

  onPageShow(): void {
    setTimeout(() => { this.showTip = true; this.showTop = true; }, 300);
  }

  build() {
    Row() {
      Column({ space: 120 }) {
        Button('Below')
          .onClick(() => { this.showTip = !this.showTip; })
          .bindPopup(this.showTip, { message: 'Tap here to add a widget', placement: Placement.Bottom })
        Button('Above')
          .bindPopup(this.showTop, { message: 'Tip above', placement: Placement.Top })
      }.layoutWeight(1).padding({ top: 120 })
      AlphabetIndexer({ arrayValue: this.letters, selected: 3 }).height('80%').usingPopup(true)
    }
    .width('100%').height('100%').alignItems(VerticalAlign.Top)
    .backgroundColor($r('sys.color.background_secondary'))
  }
}
