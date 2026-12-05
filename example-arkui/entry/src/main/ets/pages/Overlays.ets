import { promptAction } from '@kit.ArkUI';

// Opens one overlay on launch (`--ps variant dialog|toast|sheet`), mirroring the Compose "overlays" scene.
@Entry
@Component
struct Overlays {
  @StorageProp('variant') variant: string = 'dialog';
  @State sheet: boolean = false;

  openDialog(): void {
    this.getUIContext().showAlertDialog({
      title: 'Reset controls?',
      message: AppStorage.get<string>('long') === '1'
        ? 'Restore the initial values of every control on this page, including the switches, sliders, text fields and the selected options. This cannot be undone.'
        : 'Restore the initial values.',
      primaryButton: { value: 'Cancel', action: () => {} },
      secondaryButton: { value: 'Reset', action: () => {} }
    });
  }

  onPageShow(): void {
    if (this.variant === 'button' || this.variant === 'sheetbutton') {
      return;
    }
    setTimeout(() => {
      if (this.variant === 'toast') {
        this.getUIContext().getPromptAction().showToast({ message: 'Saved to favorites', duration: 10000 });
      } else if (this.variant === 'sheet') {
        this.sheet = true;
      } else {
        this.getUIContext().showAlertDialog({
          title: 'Reset controls?',
          message: 'Restore the initial values.',
          primaryButton: { value: 'Cancel', action: () => {} },
          secondaryButton: { value: 'Reset', action: () => {} }
        });
      }
    }, 300);
  }

  @Builder
  sheetContent() {
    Column({ space: 12 }) {
      Text('Share').fontSize(20).fontWeight(FontWeight.Bold)
      Text('Choose where to send this item.').fontSize(14).fontColor($r('sys.color.font_secondary'))
    }.width('100%').padding(16).alignItems(HorizontalAlign.Start)
  }

  build() {
    Column() {
      Text('Overlay backdrop').fontSize(16).margin({ top: 24 })
      if (this.variant === 'button' || this.variant === 'sheetbutton') {
        Button('Open dialog').margin({ top: 600 }).onClick(() => {
          if (this.variant === 'sheetbutton') {
            this.sheet = true;
          } else {
            this.openDialog();
          }
        })
      }
    }
    .width('100%').height('100%')
    .backgroundColor($r('sys.color.background_secondary'))
    .bindSheet($$this.sheet, this.sheetContent(), { height: SheetSize.MEDIUM, title: { title: 'Sheet title' } })
  }
}
