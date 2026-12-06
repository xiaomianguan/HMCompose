// A full-width Swiper with solid pages (red, green, blue) for measuring page-turn motion,
// mirroring the Compose "paging" scene. `--ps variant noloop` turns looping off.
@Entry
@Component
struct Paging {
  @StorageProp('variant') variant: string = 'loop';
  private colors: string[] = ['#E84026', '#41BA41', '#0A59F7'];

  build() {
    Column() {
      Swiper() {
        ForEach(this.colors, (c: string) => {
          Column().width('100%').height('100%').backgroundColor(c)
        }, (c: string) => c)
      }
      .loop(this.variant !== 'noloop')
      .height(300)
      .width('100%')
    }
    .width('100%').height('100%')
    .backgroundColor($r('sys.color.background_secondary'))
  }
}
