// LoadingProgress at several sizes, mirroring the Compose "spinner" scene.
@Entry
@Component
struct Spinner {
  build() {
    Column({ space: 24 }) {
      LoadingProgress().width(160).height(160)
      Row({ space: 24 }) {
        LoadingProgress().width(32).height(32)
        LoadingProgress().width(48).height(48)
        LoadingProgress().width(76).height(76)
      }
    }
    .width('100%').height('100%').padding({ top: 40 })
    .backgroundColor($r('sys.color.background_secondary'))
  }
}
