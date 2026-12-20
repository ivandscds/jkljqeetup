# USB HID Keyboard

This is a keyboard-focused build based on USB Gadget Tool. It adds a dedicated **Teclado** tab with a touch QWERTY keyboard and text sender. The existing USB Gadget Tool gadget manager is retained to create/activate the USB HID keyboard function and detect its `/dev/hidgN` node dynamically.

## Build

Push this directory's contents to a GitHub repository. GitHub Actions builds `app/build/outputs/apk/debug/app-debug.apk` on every push, pull request, or manual workflow dispatch. Download the `usb-hid-keyboard-debug` artifact from the Actions run.

## First use

1. Install the APK on a rooted Android device with ConfigFS USB gadget support.
2. Connect the phone to the computer over USB.
3. Open **Gadgets**, add a gadget profile, and add/activate the **Keyboard** function.
4. Activate the gadget. Return to **Teclado**; the status should show the active `/dev/hidgN` node.
5. Tap the on-screen keys or enter text and tap **Enviar**.

The PC interprets HID key usages according to its own keyboard layout. The touch key labels are QWERTY; the typed-text helper currently emits US-layout HID reports. Root permission is required for gadget management and HID writes. This app can type into the connected host, so only use it with a computer you own or are authorized to operate.

## Source notes

The gadget configuration and HID transport are based on USB Gadget Tool (GPL-3.0). The touch keyboard and screen are additions in `KeyboardFragment.kt`; the existing HID report writer is in `HidTools.kt`. Authorizer is not bundled as a second app or as its password manager: this build provides the requested standalone USB keyboard workflow without importing unrelated password-management features. See `LICENSE` for USB Gadget Tool's license.
