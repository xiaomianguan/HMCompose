import {
  ItemRestriction, OperationType, SegmentButton, SegmentButtonOptions, SegmentButtonTextItem, SubHeader
} from '@kit.ArkUI';

// SubHeader and SegmentButton, mirroring the Compose "segments" scene.
@Entry
@Component
struct Segments {
  @State tabOptions: SegmentButtonOptions = SegmentButtonOptions.tab({
    buttons: [{ text: 'Day' }, { text: 'Week' }, { text: 'Month' }] as ItemRestriction<SegmentButtonTextItem>
  });
  @State capsuleOptions: SegmentButtonOptions = SegmentButtonOptions.capsule({
    buttons: [{ text: 'One' }, { text: 'Two' }, { text: 'Three' }] as ItemRestriction<SegmentButtonTextItem>
  });
  @State tabSelected: number[] = [0];
  @State capsuleSelected: number[] = [1];

  build() {
    Column({ space: 12 }) {
      SubHeader({ primaryTitle: 'Connections' })
      SubHeader({
        primaryTitle: 'Display',
        operationType: OperationType.TEXT_ARROW,
        operationItem: [{ value: 'More' }]
      })
      SegmentButton({ options: this.tabOptions, selectedIndexes: $tabSelected })
      SegmentButton({ options: this.capsuleOptions, selectedIndexes: $capsuleSelected })
    }
    .width('100%').height('100%').padding({ left: 16, right: 16, top: 24 })
    .backgroundColor($r('sys.color.background_secondary'))
  }
}
