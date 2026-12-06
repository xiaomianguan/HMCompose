// Gauge and DataPanel, mirroring the Compose "charts" scene. Tap anywhere to switch values.
@Entry
@Component
struct Charts {
  @State alt: boolean = false;

  build() {
    Column({ space: 24 }) {
      Row({ space: 24 }) {
        Gauge({ value: this.alt ? 20 : 60, min: 0, max: 100 }).width(140).height(140)
        Gauge({ value: this.alt ? 80 : 30, min: 0, max: 100 }).width(140).height(140)
          .colors('#007DFF').strokeWidth(12)
      }
      Row({ space: 24 }) {
        DataPanel({ values: this.alt ? [10, 30, 25] : [30, 20, 10], max: 100, type: DataPanelType.Circle }).width(140).height(140)
        DataPanel({ values: this.alt ? [80] : [50], max: 100, type: DataPanelType.Circle }).width(140).height(140)
      }
      DataPanel({ values: this.alt ? [10, 25, 20, 30] : [30, 20, 10, 15], max: 100, type: DataPanelType.Line }).width('100%').height(10)
    }
    .width('100%').height('100%').padding(20).alignItems(HorizontalAlign.Start)
    .backgroundColor($r('sys.color.background_secondary'))
    .onClick(() => { this.alt = !this.alt; })
  }
}
