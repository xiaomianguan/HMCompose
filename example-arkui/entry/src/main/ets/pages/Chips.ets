import { Chip, ChipSize, ProgressButton } from '@kit.ArkUI';

// Chips and ProgressButtons, mirroring the Compose "chips" scene.
@Entry
@Component
struct Chips {
  build() {
    Column({ space: 16 }) {
      Row({ space: 8 }) {
        Chip({ label: { text: 'Normal' }, size: ChipSize.NORMAL })
        Chip({ label: { text: 'Selected' }, size: ChipSize.NORMAL, activated: true })
      }
      Row({ space: 8 }) {
        Chip({ label: { text: 'Small' }, size: ChipSize.SMALL })
        Chip({ label: { text: 'Selected' }, size: ChipSize.SMALL, activated: true })
      }
      ProgressButton({ progress: 0, content: 'Download', progressButtonWidth: 160, enable: true })
      ProgressButton({ progress: 40, content: '40%', progressButtonWidth: 160, enable: true })
      ProgressButton({ progress: 100, content: 'Open', progressButtonWidth: 160, enable: true })
    }
    .width('100%').height('100%').padding({ left: 16, right: 16, top: 24 })
    .alignItems(HorizontalAlign.Start)
    .backgroundColor($r('sys.color.background_secondary'))
  }
}
