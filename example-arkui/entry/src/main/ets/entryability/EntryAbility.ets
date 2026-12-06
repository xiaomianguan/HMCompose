import { AbilityConstant, ConfigurationConstant, UIAbility, Want } from '@kit.AbilityKit';
import { window } from '@kit.ArkUI';

// Start page can be chosen at launch: `aa start -b org.hmcompose.arkuicatalog -a EntryAbility --ps page AppShell`.
export default class EntryAbility extends UIAbility {
  private page: string = 'Index';

  onCreate(want: Want, launchParam: AbilityConstant.LaunchParam): void {
    const requested = want.parameters?.['page'];
    if (typeof requested === 'string' && requested.length > 0) {
      this.page = requested;
    }
    const tabs = want.parameters?.['tabs'];
    const dark = want.parameters?.['dark'] === '1';
    this.context.getApplicationContext().setColorMode(
      dark ? ConfigurationConstant.ColorMode.COLOR_MODE_DARK : ConfigurationConstant.ColorMode.COLOR_MODE_LIGHT);
    AppStorage.setOrCreate('long', want.parameters?.['long'] === '1' ? '1' : '0');
    const variant = want.parameters?.['variant'];
    AppStorage.setOrCreate('variant', typeof variant === 'string' ? variant : 'dialog');
    const scroll = want.parameters?.['scroll'];
    AppStorage.setOrCreate('scroll', typeof scroll === 'string' ? Number(scroll) : 0);
    AppStorage.setOrCreate('rtl', want.parameters?.['rtl'] === '1' ? '1' : '0');
    AppStorage.setOrCreate('tabs', typeof tabs === 'string' ? Number(tabs) : 3);
  }

  onWindowStageCreate(stage: window.WindowStage): void {
    try {
      stage.loadContent('pages/' + this.page).catch((error: Error) => {
        console.error('Unable to load the ArkUI catalog: ' + error.message);
      });
    } catch (error) {
      console.error('Unable to start the ArkUI catalog: ' + String(error));
    }
  }
}
