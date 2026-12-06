import { TabSegmentButtonV2, CapsuleSegmentButtonV2, SegmentButtonV2Items } from '@kit.ArkUI';

// SegmentButtonV2 (what first-party apps such as Contacts use): tab and capsule styles, for
// measuring colors, geometry, press and slide motion. Mirrors the Compose "segv2" scene.
@Entry
@ComponentV2
struct SegV2 {
  @Local tab: number = 0;
  @Local capsule: number = 1;
  private tabItems: SegmentButtonV2Items = new SegmentButtonV2Items([{ text: 'Day' }, { text: 'Week' }, { text: 'Month' }]);
  private capsuleItems: SegmentButtonV2Items = new SegmentButtonV2Items([{ text: 'List' }, { text: 'Grid' }, { text: 'Map' }]);

  build() {
    Column({ space: 24 }) {
      TabSegmentButtonV2({ items: this.tabItems, selectedIndex: this.tab, $selectedIndex: (i: number) => { this.tab = i; } })
      CapsuleSegmentButtonV2({ items: this.capsuleItems, selectedIndex: this.capsule, $selectedIndex: (i: number) => { this.capsule = i; } })
    }
    .width('100%').height('100%').padding({ left: 16, right: 16, top: 16 })
    .backgroundColor($r('sys.color.background_secondary'))
  }
}
