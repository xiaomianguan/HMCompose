import { SelectDialog, ConfirmDialog, LoadingDialog, EditableTitleBar, EditableLeftIconType } from '@kit.ArkUI';

// Advanced dialogs and the editable title bar (`--ps variant select|confirm|loading|edit|msgonly`),
// mirroring the Compose "appdialogs" scene.
@Entry
@Component
struct AppDialogs {
  @StorageProp('variant') variant: string = 'select';
  @State selected: number = 1;
  @State name: string = 'Ab';
  selectController: CustomDialogController = new CustomDialogController({
    builder: SelectDialog({
      title: 'Ringtone',
      selectedIndex: 1,
      confirm: { value: 'Cancel', action: () => {} },
      radioContent: [
        { title: 'Default', action: () => {} },
        { title: 'Chimes', action: () => {} },
        { title: 'Ripples', action: () => {} },
      ],
    }),
  });
  confirmController: CustomDialogController = new CustomDialogController({
    builder: ConfirmDialog({
      title: 'Delete file?',
      content: 'This file will be permanently deleted.',
      isChecked: false,
      checkTips: "Don't ask again",
      primaryButton: { value: 'Cancel', action: () => {} },
      secondaryButton: { value: 'Delete', action: () => {} },
    }),
  });
  loadingController: CustomDialogController = new CustomDialogController({
    builder: LoadingDialog({ content: 'Loading...' }),
  });

  onPageShow(): void {
    setTimeout(() => {
      if (this.variant === 'select') this.selectController.open();
      else if (this.variant === 'confirm') this.confirmController.open();
      else if (this.variant === 'loading') this.loadingController.open();
      else if (this.variant === 'msgonly') {
        this.getUIContext().showAlertDialog({
          message: 'Your edits to this profile will be lost.',
          primaryButton: { value: 'Keep editing', action: () => {} },
          secondaryButton: { value: 'Discard', action: () => {} },
        });
      }
    }, 300);
  }

  build() {
    Column() {
      if (this.variant === 'edit') {
        EditableTitleBar({
          leftIconStyle: EditableLeftIconType.Cancel,
          title: 'Edit profile',
          isSaveIconRequired: true,
          onSave: () => {},
          onCancel: () => {},
        })
        EditableTitleBar({
          leftIconStyle: EditableLeftIconType.Back,
          title: 'Edit profile',
          isSaveIconRequired: false,
        })
      }
    }
    .width('100%').height('100%')
    .backgroundColor($r('sys.color.background_secondary'))
  }
}
