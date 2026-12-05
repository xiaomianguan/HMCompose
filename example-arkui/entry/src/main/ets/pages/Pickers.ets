// TextPicker, TimePicker and DatePicker, mirroring the Compose "pickers" scene.
@Entry
@Component
struct Pickers {
  private fruits: string[] = ['Apple', 'Banana', 'Cherry', 'Grape', 'Lemon', 'Mango', 'Orange', 'Peach'];

  build() {
    Column({ space: 16 }) {
      TextPicker({ range: this.fruits, selected: 3 }).width('100%')
      TimePicker({ selected: new Date('2026-12-05T09:41:00') }).width('100%')
      DatePicker({ start: new Date('2000-01-01'), end: new Date('2050-12-31'), selected: new Date('2026-12-05') }).width('100%')
    }
    .width('100%').height('100%').padding({ left: 16, right: 16, top: 8 })
    .backgroundColor($r('sys.color.background_secondary'))
  }
}
