import { SymbolGlyphModifier, ToolBar, ToolBarOptions, ToolBarOption, ItemState } from '@kit.ArkUI';

// Password and error text inputs, list scroll bar and swipe actions, and the advanced ToolBar,
// mirroring the Compose "forms" scene.
@Entry
@Component
struct Forms {
  @State password: string = 'secret123';
  @State name: string = 'Ab';
  @State bio: string = 'Hello';
  @State toolBarItems: ToolBarOptions = new ToolBarOptions();
  private rows: number[] = Array.from<number, number>({ length: 20 } as ArrayLike<number>, (_: number, i: number) => i);

  aboutToAppear(): void {
    const labels = ['Share', 'Copy', 'Delete', 'More'];
    const icons = [$r('sys.symbol.share'), $r('sys.symbol.doc_text_on_doc_text'), $r('sys.symbol.trash'), $r('sys.symbol.dot_grid_2x2')];
    labels.forEach((label: string, i: number) => {
      const option = new ToolBarOption();
      option.content = label;
      option.toolBarSymbolOptions = { normal: new SymbolGlyphModifier(icons[i]) };
      if (i === 1) { option.state = ItemState.DISABLE; }
      this.toolBarItems.push(option);
    });
  }

  @Builder
  deleteAction() {
    Row() {
      Text('Delete').fontColor(Color.White).fontSize(16)
    }.width(80).height('100%').justifyContent(FlexAlign.Center).backgroundColor($r('sys.color.warning'))
  }

  build() {
    Column({ space: 16 }) {
      TextInput({ text: this.password, placeholder: 'Password' }).type(InputType.Password).width('100%')
      TextInput({ text: this.name, placeholder: 'Name' }).width('100%').showError('At least 3 characters')
      TextInput({ text: this.bio, placeholder: 'Bio' }).width('100%').maxLength(20).showCounter(true, { thresholdPercentage: 1 })
      List({ space: 0 }) {
        ForEach(this.rows, (i: number) => {
          ListItem() {
            Row() { Text('Row ' + i).fontSize(16) }.height(48).width('100%').padding({ left: 16 })
              .backgroundColor($r('sys.color.comp_background_list_card'))
          }.swipeAction({ end: { builder: () => { this.deleteAction() } } })
        }, (i: number) => i.toString())
      }.width('100%').layoutWeight(1).borderRadius(20).clip(true)
      ToolBar({ toolBarList: this.toolBarItems })
    }
    .width('100%').height('100%').padding({ left: 16, right: 16, top: 16 })
    .backgroundColor($r('sys.color.background_secondary'))
  }
}
