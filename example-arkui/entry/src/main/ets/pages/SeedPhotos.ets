import { photoAccessHelper } from '@kit.MediaLibraryKit';
import { image } from '@kit.ImageKit';
import { fileIo } from '@kit.CoreFileKit';

// Test fixture: tapping the SaveButton saves 10 colorful generated images to the gallery, so that
// first-party apps (Gallery) have content to compare against. Not part of the component catalog.
@Entry
@Component
struct SeedPhotos {
  @State saved: number = 0;

  async makeImage(seed: number): Promise<ArrayBuffer> {
    const w = 600;
    const h = 800;
    const buf = new ArrayBuffer(w * h * 4);
    const px = new Uint8Array(buf);
    const hue = (seed * 47) % 360;
    for (let y = 0; y < h; y++) {
      for (let x = 0; x < w; x++) {
        const i = (y * w + x) * 4;
        const t = (x + y) / (w + h);
        const blob = Math.max(0, 1 - Math.hypot(x - (seed * 97) % w, y - (seed * 61) % h) / 260);
        px[i] = Math.round(128 + 127 * Math.sin((hue / 57.3) + t * 4) * (1 - blob) + 100 * blob) & 255;
        px[i + 1] = Math.round(128 + 127 * Math.sin((hue / 57.3) + 2.1 + t * 3)) & 255;
        px[i + 2] = Math.round(128 + 127 * Math.sin((hue / 57.3) + 4.2 + t * 5) * (1 - blob)) & 255;
        px[i + 3] = 255;
      }
    }
    const pm = await image.createPixelMap(buf, { editable: true, pixelFormat: image.PixelMapFormat.RGBA_8888, size: { width: w, height: h } });
    const packer = image.createImagePacker();
    return await packer.packing(pm, { format: 'image/jpeg', quality: 90 });
  }

  build() {
    Column({ space: 24 }) {
      Text(`Saved ${this.saved}`).fontSize(20)
      SaveButton({ icon: SaveIconStyle.FULL_FILLED, text: SaveDescription.SAVE_IMAGE, buttonType: ButtonType.Capsule })
        .onClick(async (event: ClickEvent, result: SaveButtonOnClickResult) => {
          if (result !== SaveButtonOnClickResult.SUCCESS) return;
          const helper = photoAccessHelper.getPhotoAccessHelper(getContext(this));
          for (let k = 0; k < 10; k++) {
            const data = await this.makeImage(this.saved + 1);
            const uri = await helper.createAsset(photoAccessHelper.PhotoType.IMAGE, 'jpg');
            const file = await fileIo.open(uri, fileIo.OpenMode.READ_WRITE | fileIo.OpenMode.CREATE);
            await fileIo.write(file.fd, data);
            await fileIo.close(file);
            this.saved++;
          }
        })
    }.width('100%').height('100%').justifyContent(FlexAlign.Center)
  }
}
