import { HdsNavigation, HdsNavigationTitleMode, ScrollEffectType, hdsMaterial } from '@kit.UIDesignKit';

// HdsNavigation (the title bar of first-party apps) over fine vertical black/white stripes, for
// measuring its scroll effect: `--ps variant common|gradual|gradient|settings|wide|none`. `settings`
// mirrors the Settings app: GRADIENT_BLUR with the ADAPTIVE system material.
@Entry
@Component
struct HdsNav {
  @StorageProp('variant') variant: string = 'gradual';

  effect(): ScrollEffectType {
    if (this.variant === 'common') return ScrollEffectType.COMMON_BLUR;
    if (this.variant === 'gradient' || this.variant === 'settings' || this.variant === 'wide') return ScrollEffectType.GRADIENT_BLUR;
    return ScrollEffectType.GRADUAL_BLUR;
  }

  build() {
    HdsNavigation() {
      Scroll() {
        Column() {
          Column().width('100%').height(3000)
            .linearGradient({
              angle: 90, repeating: true,
              // `wide` uses 60px-wide stripes to measure strong blur radii.
              colors: this.variant === 'wide'
                ? [[0xFF000000, 0.0], [0xFF000000, 0.0556], [0xFFFFFFFF, 0.0556], [0xFFFFFFFF, 0.1111]]
                : [[0xFF000000, 0.0], [0xFF000000, 0.005], [0xFFFFFFFF, 0.005], [0xFFFFFFFF, 0.01]]
            })
        }
      }.width('100%').height('100%').scrollBar(BarState.Off)
    }
    .titleBar({
      content: {
        title: { mainTitle: 'Settings' },
        menu: { value: [{ content: { icon: $r('sys.symbol.magnifyingglass'), label: 'Search' } }] }
      },
      style: {
        scrollEffectOpts: { enableScrollEffect: this.variant !== 'none', scrollEffectType: this.effect() },
        systemMaterialEffect: this.variant === 'settings' || this.variant === 'wide'
          ? { materialType: hdsMaterial.MaterialType.ADAPTIVE, materialLevel: hdsMaterial.MaterialLevel.ADAPTIVE }
          : undefined
      }
    })
    .titleMode(HdsNavigationTitleMode.FREE)
    .hideBackButton(true)
  }
}
