// 80 rows of 56vp whose red channel encodes the row index, for measuring scroll and fling motion.
@Entry
@Component
struct LongList {
  private rows: number[] = Array.from<number, number>({ length: 80 } as ArrayLike<number>, (_: number, i: number) => i);

  build() {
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
}
