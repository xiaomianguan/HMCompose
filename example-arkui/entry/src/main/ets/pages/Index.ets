import { SymbolGlyphModifier, uiMaterial } from '@kit.ArkUI';

@Entry
@Component
struct Index {
  private scroller: Scroller = new Scroller();
  @StorageProp('scroll') initialScroll: number = 0;

  onPageShow(): void {
    if (this.initialScroll > 0) {
      setTimeout(() => { this.scroller.scrollTo({ xOffset: 0, yOffset: this.initialScroll }); }, 100);
    }
  }

  @State checked: boolean = true;
  @State switched: boolean = false;
  @State selected: string = 'First';
  @State toggle: boolean = false;
  @State value: number = 60;
  @State search: string = '';
  @State text: string = '';
  @State notes: string = '';
  @State quantity: number = 1;
  @State menu: string = 'First';
  @State rating: number = 3;
  @State step: number = 0;
  @State category: number = 0;
  @State destination: number = 0;

  @Builder
  destinationContent(label: string) {
    Column() {
      Text(label + ' · ' + (this.category === 0 ? 'Recent' : 'Saved'))
        .fontSize(16).fontColor('#E5000000').margin({ top: 28 })
    }.width('100%').height('100%').linearGradient({
      direction: GradientDirection.Right,
      colors: [['#A9C6FF', 0], ['#E6C7F5', 0.5], ['#A4DFD6', 1]]
    })
  }

  @Builder
  heading(title: string) {
    Text(title).fontSize(18).fontWeight(FontWeight.Medium).width('100%')
  }

  @Builder
  radio(label: string) {
    Row({ space: 8 }) {
      Text(label).fontSize(16).layoutWeight(1)
      Radio({ value: label, group: 'catalog' })
        .checked(this.selected === label)
        .onChange((selected: boolean) => {
          if (selected) {
            this.selected = label;
          }
        })
    }.width('100%').height(48)
  }

  build() {
    Scroll(this.scroller) {
      Column({ space: 12 }) {
        Text('Component comparison').fontSize(24).fontWeight(FontWeight.Medium).width('100%')
        this.heading('Selection')
        Row({ space: 8 }) {
          Text('Checkbox').fontSize(16).layoutWeight(1)
          Checkbox({ name: 'checked' }).select(this.checked)
            .onChange((checked: boolean) => { this.checked = checked; })
        }.width('100%').height(48)
        Row({ space: 8 }) {
          Text('Switch').fontSize(16).layoutWeight(1)
          Toggle({ type: ToggleType.Switch, isOn: this.switched })
            .onChange((checked: boolean) => { this.switched = checked; })
        }.width('100%').height(48)
        this.radio('First')
        this.radio('Second')
        Row({ space: 8 }) {
          Toggle({ type: ToggleType.Button, isOn: this.toggle }) {
            Text('Filter')
          }.onChange((checked: boolean) => { this.toggle = checked; })
          Button('Play transitions').onClick(() => {
            this.checked = !this.checked;
            this.switched = !this.switched;
            this.toggle = !this.toggle;
            this.selected = this.selected === 'First' ? 'Second' : 'First';
            this.value = this.value < 50 ? 75 : 25;
          })
        }.width('100%')

        Divider()
        this.heading('Glass')
        Stack({ alignContent: Alignment.Center }) {
          Row() {}
            .width('100%')
            .height(64)
            .borderRadius(16)
            .linearGradient({
              direction: GradientDirection.Right,
              colors: [['#A9C6FF', 0], ['#E6C7F5', 0.5], ['#A4DFD6', 1]]
            })
          Toggle({ type: ToggleType.Switch, isOn: this.switched })
            .systemMaterial(new uiMaterial.ImmersiveMaterial({
              style: uiMaterial.ImmersiveStyle.REGULAR,
              interactive: true,
            }))
            .onChange((checked: boolean) => { this.switched = checked; })
        }.width('100%').height(64)

        Divider()
        this.heading('Progress')
        Slider({ value: this.value, min: 0, max: 100, style: SliderStyle.OutSet })
          .width('100%')
          .onChange((value: number) => { this.value = value; })
        Progress({ value: this.value, total: 100, type: ProgressType.Linear }).width('100%')
        Row({ space: 20 }) {
          Progress({ value: this.value, total: 100, type: ProgressType.Ring }).width(72).height(72)
          LoadingProgress().width(32).height(32)
        }.width('100%').height(72)

        Divider()
        this.heading('Input')
        Search({ value: this.search, placeholder: 'Search' }).width('100%')
          .onChange((value: string) => { this.search = value; })
        TextInput({ text: this.text, placeholder: 'Text field' }).width('100%')
          .onChange((value: string) => { this.text = value; })
        TextArea({ text: this.notes, placeholder: 'Notes' }).width('100%').height(80)
          .onChange((value: string) => { this.notes = value; })
        Row({ space: 12 }) {
          Counter() {
            Text(this.quantity.toString())
          }
          .enableDec(this.quantity > 0)
          .enableInc(this.quantity < 9)
          .onDec(() => { this.quantity -= 1; })
          .onInc(() => { this.quantity += 1; })
          Select([{ value: 'First' }, { value: 'Second' }])
            .selected(this.menu === 'First' ? 0 : 1)
            .value(this.menu)
            .onSelect((_index: number, value: string) => { this.menu = value; })
        }.width('100%')

        Divider()
        this.heading('Paging and rating')
        Rating({ rating: this.rating, indicator: false }).stars(5).stepSize(1)
          .width(140).height(28)
          .onChange((value: number) => { this.rating = value; })
        Swiper() {
          Text('First').textAlign(TextAlign.Center).width('100%').height('100%')
          Text('Second').textAlign(TextAlign.Center).width('100%').height('100%')
        }.width('100%').height(100).loop(false)
        Stepper({ index: this.step }) {
          StepperItem() { Text('First').padding(10) }.nextLabel('Next')
          StepperItem() { Text('Second').padding(10) }.prevLabel('Back')
        }.width('100%').height(100)
          .onChange((_previous: number, next: number) => { this.step = next; })

        Divider()
        this.heading('Navigation')
        Navigation() {
          Tabs({ index: this.category }) {
            TabContent() { Column() {} }.tabBar(new SubTabBarStyle('Recent'))
            TabContent() { Column() {} }.tabBar(new SubTabBarStyle('Saved'))
          }
          .barHeight(56).height(56)
          .onChange((index: number) => { this.category = index; })
        }.title('Library').titleMode(NavigationTitleMode.Mini).hideBackButton(true).height(112)
        Tabs({ barPosition: BarPosition.End, index: this.destination }) {
          TabContent() { this.destinationContent('Home') }
            .tabBar(new BottomTabBarStyle({ normal: new SymbolGlyphModifier($r('sys.symbol.house')) }, 'Home'))
          TabContent() { this.destinationContent('Favorites') }
            .tabBar(new BottomTabBarStyle({ normal: new SymbolGlyphModifier($r('sys.symbol.heart')) }, 'Favorites'))
          TabContent() { this.destinationContent('Profile') }
            .tabBar(new BottomTabBarStyle({ normal: new SymbolGlyphModifier($r('sys.symbol.person')) }, 'Profile'))
        }.width('100%').height(170)
          .barOverlap(true)
          .barFloatingStyle({
            barSideMargin: 16,
            barBottomMargin: 10,
            maskHeight: 0,
            systemMaterial: new uiMaterial.ImmersiveMaterial({
              style: uiMaterial.ImmersiveStyle.REGULAR,
              interactive: true,
            })
          })
          .onChange((index: number) => { this.destination = index; })
        Divider()
        this.heading('Overlays')
        Row({ space: 12 }) {
          Button('Open dialog').onClick(() => {
            this.getUIContext().showAlertDialog({
              title: 'Reset controls?',
              message: 'Restore the initial values.',
              primaryButton: { value: 'Cancel', action: () => {} },
              secondaryButton: { value: 'Reset', action: () => {
                this.checked = true;
                this.switched = false;
                this.selected = 'First';
                this.toggle = false;
                this.value = 60;
                this.search = '';
                this.text = '';
                this.notes = '';
                this.quantity = 1;
                this.menu = 'First';
              } }
            });
          })
          Badge({ value: '3', position: BadgePosition.RightTop, style: {} }) {
            Text('Inbox').padding(8)
          }
        }.width('100%')
      }.width('100%').padding(20)
    }.width('100%').height('100%').backgroundColor($r('sys.color.ohos_id_color_sub_background')).scrollBar(BarState.Off)
  }
}
