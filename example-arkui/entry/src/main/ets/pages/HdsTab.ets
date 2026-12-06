import { HdsTabs, hdsMaterial } from '@kit.UIDesignKit';
import { SymbolGlyphModifier } from '@kit.ArkUI';

// HdsTabs with Gallery's floating configuration (default gradient mask, adaptive material) over
// vertical stripes, for measuring the bottom gradient blur and bar material:
// `--ps variant narrow|wide`.
@Entry
@Component
struct HdsTab {
  @StorageProp('variant') variant: string = 'narrow';

  @Builder
  stripes() {
    Column().width('100%').height('100%')
      .linearGradient({
        angle: 90, repeating: true,
        colors: this.variant === 'wide'
          ? [[0xFF000000, 0.0], [0xFF000000, 0.0556], [0xFFFFFFFF, 0.0556], [0xFFFFFFFF, 0.1111]]
          : [[0xFF000000, 0.0], [0xFF000000, 0.005], [0xFFFFFFFF, 0.005], [0xFFFFFFFF, 0.01]]
      })
  }

  build() {
    HdsTabs({ barPosition: BarPosition.End }) {
      TabContent() { this.stripes() }
        .tabBar(new BottomTabBarStyle({ normal: new SymbolGlyphModifier($r('sys.symbol.house')) }, 'Home'))
      TabContent() { this.stripes() }
        .tabBar(new BottomTabBarStyle({ normal: new SymbolGlyphModifier($r('sys.symbol.heart')) }, 'Favorites'))
      TabContent() { this.stripes() }
        .tabBar(new BottomTabBarStyle({ normal: new SymbolGlyphModifier($r('sys.symbol.person')) }, 'Profile'))
    }
    .barOverlap(true)
    .barFloatingStyle({
      gradientMask: {},
      systemMaterialEffect: { materialType: hdsMaterial.MaterialType.ADAPTIVE, materialLevel: hdsMaterial.MaterialLevel.ADAPTIVE }
    })
  }
}
