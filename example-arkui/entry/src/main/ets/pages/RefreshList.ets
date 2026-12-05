// Pull-to-refresh over the colored LongList rows (red channel = row index × 3), mirroring the Compose "refresh" scene.
@Entry
@Component
struct RefreshList {
  @State refreshing: boolean = false;
  private rows: number[] = Array.from<number, number>({ length: 40 } as ArrayLike<number>, (_: number, i: number) => i);

  build() {
    Refresh({ refreshing: $$this.refreshing }) {
      List() {
        ForEach(this.rows, (i: number) => {
          ListItem() {
            Text('Row ' + i).fontSize(16).padding({ left: 16 })
          }
          .height(56).width('100%')
          .backgroundColor(`rgb(${i * 3}, 120, 200)`)
        }, (i: number) => i.toString())
      }
      .width('100%').height('100%').scrollBar(BarState.Off)
    }
    .onRefreshing(() => {
      setTimeout(() => { this.refreshing = false; }, 1500);
    })
    .backgroundColor($r('sys.color.background_secondary'))
  }
}
