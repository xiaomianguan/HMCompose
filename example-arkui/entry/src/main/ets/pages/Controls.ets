// Counter, Rating, Badge, Progress (linear and capsule), and TextArea, mirroring the Compose "controls" scene.
@Entry
@Component
struct Controls {
  @State quantity: number = 3;
  @State rating: number = 3;
  @State notes: string = '';

  build() {
    Column({ space: 24 }) {
      Counter() {
        Text(this.quantity.toString())
      }
      .enableDec(this.quantity > 0)
      .enableInc(this.quantity < 9)
      .onDec(() => { this.quantity -= 1; })
      .onInc(() => { this.quantity += 1; })
      Rating({ rating: this.rating, indicator: false }).stars(5).stepSize(1)
        .onChange((value: number) => { this.rating = value; })
      Rating({ rating: 4, indicator: true }).stars(5)
      Row({ space: 40 }) {
        Badge({ count: 3, position: BadgePosition.RightTop, style: {} }) {
          Row().width(48).height(48).borderRadius(12).backgroundColor('#33007DFF')
        }
        Badge({ count: 120, maxCount: 99, position: BadgePosition.RightTop, style: {} }) {
          Row().width(48).height(48).borderRadius(12).backgroundColor('#33007DFF')
        }
        Badge({ value: '', position: BadgePosition.RightTop, style: { badgeSize: 6 } }) {
          Row().width(48).height(48).borderRadius(12).backgroundColor('#33007DFF')
        }
      }
      Progress({ value: 40, total: 100, type: ProgressType.Linear }).width('100%')
      Progress({ value: 40, total: 100, type: ProgressType.Capsule }).width(200).height(40)
      Progress({ value: 40, total: 100, type: ProgressType.Eclipse }).width(48).height(48)
      TextArea({ text: this.notes, placeholder: 'Notes' }).width('100%').height(80)
        .onChange((value: string) => { this.notes = value; })
      TextArea({ text: 'Two lines of text\nin a text area' }).width('100%')
    }
    .width('100%').height('100%').padding(20).alignItems(HorizontalAlign.Start)
    .backgroundColor($r('sys.color.background_secondary'))
  }
}
