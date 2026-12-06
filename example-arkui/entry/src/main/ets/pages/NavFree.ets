import { SymbolGlyphModifier } from '@kit.ArkUI';

// Navigation in its default (Free) title mode with a Search below the title and an overflowing menu,
// mirroring the Compose "navfree" scene.
@Entry
@Component
struct NavFree {
  @State query: string = '';
  private rows: number[] = Array.from<number, number>({ length: 30 } as ArrayLike<number>, (_: number, i: number) => i);

  build() {
    Navigation() {
      List({ space: 12 }) {
        ListItem() {
          Search({ value: this.query, placeholder: 'Search' }).width('100%')
            .onChange((v: string) => { this.query = v; })
        }
        ListItemGroup() {
          ForEach(this.rows, (i: number) => {
            ListItem() {
              Row() { Text('Item ' + i).fontSize(16) }.height(48).width('100%').padding({ left: 12 })
            }
          }, (i: number) => i.toString())
        }.backgroundColor($r('sys.color.comp_background_list_card')).borderRadius(20).padding(4)
      }
      .width('100%').height('100%').padding({ left: 16, right: 16 }).scrollBar(BarState.Off)
    }
    .title('Settings')
    .hideBackButton(true)
    .menus([
      { value: 'Add', symbolIcon: new SymbolGlyphModifier($r('sys.symbol.plus')) },
      { value: 'Share', symbolIcon: new SymbolGlyphModifier($r('sys.symbol.share')) },
      { value: 'Edit', symbolIcon: new SymbolGlyphModifier($r('sys.symbol.square_and_pencil')) },
      { value: 'Delete', symbolIcon: new SymbolGlyphModifier($r('sys.symbol.trash')) },
      { value: 'Settings', symbolIcon: new SymbolGlyphModifier($r('sys.symbol.gearshape')) },
    ])
    .backgroundColor($r('sys.color.background_secondary'))
  }
}
