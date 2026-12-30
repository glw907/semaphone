# Stock Android to LineageOS on a Pixel 8a

Source: the LineageOS wiki's data and templates for `akita`, read 2026-12-28. Read the live page before a build,
<https://wiki.lineageos.org/devices/akita/install/>, and follow it where it differs. Then correct this file.
On 2026-12-29 both sites answered `curl`. Builds, URLs, and SHA-256 sums are listed at
<https://download.lineageos.org/api/v2/devices/akita/builds>.

Do not continue past a failed step. Fastboot can hang on some USB ports. If it does, try another port or a hub.

## Before the wipe

1. On stock Android, confirm that calls and texts work, over mobile data and Wi-Fi. If they fail here, they will fail
   on LineageOS.
2. Confirm the phone runs stock **Android 17**. LineageOS 24.0 needs that firmware, and the wrong one can damage the
   phone.
3. In Developer options, turn on **OEM unlocking** and **USB debugging**. If OEM unlocking is greyed out while the
   phone is online, stop. That phone can't be used.
4. Copy off anything that comes only from this phone, such as Play Store packages for the test.
5. Remove every Google account from the phone. Otherwise factory reset protection can lock it after the wipe.
6. From <https://download.lineageos.org/devices/akita>, get `boot.img`, `dtbo.img`, `vendor_kernel_boot.img`,
   `vendor_boot.img` (the recovery), and the LineageOS zip, all from the same build. Record each SHA-256.
7. Verify the zip with LineageOS's `update_verifier`. It must print `verified successfully`:

   ```bash
   uv run --no-project --python 3.12 --with-requirements requirements.txt python update_verifier.py lineageos_pubkey /path/to/zip
   ```

## Unlock (erases the phone)

Ask Geoff first, naming this phone and saying it will be erased.

```bash
adb -s "$SERIAL" reboot bootloader
fastboot devices
fastboot -s "$SERIAL" flashing unlock
```

Someone confirms the unlock on the phone with the volume and power buttons. Restart the phone if it doesn't restart
itself. It is now erased, so turn on USB debugging again.

## Flash

Get to the bootloader: power off, then hold **Volume Down** and **Power**.

```bash
fastboot -s "$SERIAL" flash boot boot.img
fastboot -s "$SERIAL" flash dtbo dtbo.img
fastboot -s "$SERIAL" flash vendor_kernel_boot vendor_kernel_boot.img
fastboot -s "$SERIAL" reboot bootloader
fastboot -s "$SERIAL" flash vendor_boot vendor_boot.img
```

Then run `fastboot -s "$SERIAL" reboot recovery`, which worked on 2026-12-29 and avoids the button menu. `adb devices`
shows `unauthorized` in recovery, which is normal.

If stock Android starts before the install, it can overwrite the recovery. Go back to the bootloader and flash all four
files again. The right recovery has the LineageOS logo and an **Apply update** entry. Android's own "Erase all data?"
screen in Settings is the wrong one.

## Install (erases the phone)

1. On the phone: **Factory Reset**, then **Format data / factory reset**. Return to the main menu.
2. On the phone: **Apply update**, then **Apply from ADB**.
3. On the computer: `adb -s "$SERIAL" sideload /path/to/zip`. Output that ends at 47% with `failed to read command:
   Success`, `No error`, or `Undefined error: 0` is a success.
4. If signature verification fails, stop. The file is corrupt or not official.
5. Answer **No** if recovery offers to restart for add-ons. `adb` waits until this is answered, then prints `Total xfer:
   1.00x` and exits 0. microG is installed later as ordinary apps.
6. Tap the back arrow, then **Reboot system now**. The first start can take 15 minutes.

Leave the bootloader unlocked. The wiki advises against relocking it. The warning at each start is normal.
