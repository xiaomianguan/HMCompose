// Hyperlink, Marquee, Slider variants and PatternLock, mirroring the Compose "misc" scene.
@Entry
@Component
struct Misc {
  @State steps: number = 40;
  @State inset: number = 60;

  build() {
    Column({ space: 24 }) {
      Hyperlink('https://www.example.com', 'Example link')
      Marquee({ start: true, step: 6, loop: -1, fromStart: true, src: 'A long marquee text that keeps scrolling across' })
        .width(200).fontSize(16)
      Slider({ value: this.steps, step: 20, style: SliderStyle.OutSet }).showSteps(true).width('100%')
        .onChange((v: number) => { this.steps = v; })
      Slider({ value: this.inset, style: SliderStyle.InSet }).width('100%')
        .onChange((v: number) => { this.inset = v; })
      PatternLock().sideLength(240)
    }
    .width('100%').height('100%').padding(20).alignItems(HorizontalAlign.Start)
    .backgroundColor($r('sys.color.background_secondary'))
  }
}
