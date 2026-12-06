// Counter, Rating, Badge, Progress (linear and capsule), and TextArea, mirroring the Compose "controls" scene.
@Entry
@Component
struct Controls {
  @State quantity: number = 3;
  @State rating: number = 3;
  @State notes: string = '';
  @StorageProp('rtl') rtl: string = '0';

  // `direction` is not inherited in ArkUI (the default, Auto, follows the system language), so it is set on
  // every component.
  dir(): Direction { return this.rtl === '1' ? Direction.Rtl : Direction.Ltr; }

  build() {
    Column({ space: 24 }) {
      Counter() {
        Text(this.quantity.toString())
      }
      .enableDec(this.quantity > 0)
      .enableInc(this.quantity < 9)
      .onDec(() => { this.quantity -= 1; })
      .onInc(() => { this.quantity += 1; })
      .direction(this.dir())
      Rating({ rating: this.rating, indicator: false }).stars(5).stepSize(1)
        .onChange((value: number) => { this.rating = value; })
        .direction(this.dir())
      Rating({ rating: 4, indicator: true }).stars(5).direction(this.dir())
      Row({ space: 40 }) {
        Badge({ count: 3, position: BadgePosition.RightTop, style: {} }) {
          Row().width(48).height(48).borderRadius(12).backgroundColor('#33007DFF')
        }.direction(this.dir())
        Badge({ count: 120, maxCount: 99, position: BadgePosition.RightTop, style: {} }) {
          Row().width(48).height(48).borderRadius(12).backgroundColor('#33007DFF')
        }.direction(this.dir())
        Badge({ value: '', position: BadgePosition.RightTop, style: { badgeSize: 6 } }) {
          Row().width(48).height(48).borderRadius(12).backgroundColor('#33007DFF')
        }.direction(this.dir())
      }.direction(this.dir())
      Progress({ value: 40, total: 100, type: ProgressType.Linear }).width('100%').direction(this.dir())
      Progress({ value: 40, total: 100, type: ProgressType.Capsule }).width(200).height(40).direction(this.dir())
      Progress({ value: 40, total: 100, type: ProgressType.Eclipse }).width(48).height(48).direction(this.dir())
      TextArea({ text: this.notes, placeholder: 'Notes' }).width('100%').height(80)
        .onChange((value: string) => { this.notes = value; })
        .direction(this.dir())
      TextArea({ text: 'Two lines of text\nin a text area' }).width('100%').direction(this.dir())
    }
    .width('100%').height('100%').padding(20).alignItems(HorizontalAlign.Start)
    .backgroundColor($r('sys.color.background_secondary'))
    .direction(this.dir())
  }
}
