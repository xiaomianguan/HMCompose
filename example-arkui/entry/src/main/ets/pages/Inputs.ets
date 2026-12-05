// Search, text fields, Select and a popup menu, mirroring the Compose "inputs" scene.
@Entry
@Component
struct Inputs {
  @State menu: boolean = false;
  @State text: string = '';

  onPageShow(): void {
    if (AppStorage.get<string>('variant') === 'menu') {
      setTimeout(() => { this.menu = true; }, 300);
    }
  }

  build() {
    Column({ space: 16 }) {
      Search({ placeholder: 'Search' }).width('100%')
      TextInput({ placeholder: 'Name' }).width('100%')
      TextInput({ text: 'Typed text' }).width('100%')
      TextArea({ placeholder: 'Notes' }).width('100%').height(96)
      Row({ space: 16 }) {
        Select([{ value: 'First' }, { value: 'Second' }, { value: 'Third' }]).value('First').selected(0)
        if (AppStorage.get<string>('variant') === 'tapmenu') {
          Text('More actions').fontSize(16)
            .bindMenu([
              { value: 'Copy', action: () => {} },
              { value: 'Share', action: () => {} },
              { value: 'Delete', action: () => {} }
            ])
        } else {
        Text('More actions').fontSize(16)
          .bindMenu(this.menu, [
            { value: 'Copy', action: () => {} },
            { value: 'Share', action: () => {} },
            { value: 'Delete', action: () => {} }
          ], { onDisappear: () => { this.menu = false; } })
        }
      }.width('100%')
    }
    .width('100%').height('100%').padding({ left: 16, right: 16, top: 24 })
    .backgroundColor($r('sys.color.background_secondary'))
  }
}
