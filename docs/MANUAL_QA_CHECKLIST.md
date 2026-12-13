# Manual Physical-Device QA Checklist

Automated unit and Compose UI tests verify state-machine truthfulness, preference persistence, and UI semantics using `FakeTorchController`. Because emulators lack physical rear LED hardware, run these manual checks on a real Android phone before release:

1. **First Launch & Contextual Permission (Test 01)**
   - Fresh install on a phone with rear flash. Open LUMI.
   - Verify no `CAMERA` permission dialog appears on launch.
   - Tap Nima's offered hand -> verify the plain-language explainer appears -> tap **Continue** -> grant `CAMERA`.
   - Verify the physical rear LED turns ON **before/with** the falling bulb celebration.
   - Tap the falling bulb -> verify the physical rear LED turns OFF and plays the pop burst.
2. **Permission Denied & Permanently Denied (Tests 02–03)**
   - Deny `CAMERA` once -> verify app stays open, shows kind explanation, and **Try again** works.
   - Deny permanently -> verify **Open app settings** opens Android App Settings, and granting permission there reconciles cleanly when returning to LUMI.
3. **Camera Busy / Unavailable (Test 05)**
   - Open the system Camera app (or hold camera in another app), then return/switch to LUMI and tap **Turn flashlight on**.
   - Verify LUMI shows the unavailable message without crashing or celebrating ON.
4. **External Torch Changes (Tests 06–08)**
   - Turn torch ON via Android Quick Settings, then open LUMI -> verify LUMI shows **Torch is on** and the bulb OFF control without replaying the celebration.
   - With LUMI ON, turn torch OFF via Quick Settings -> verify LUMI immediately updates to **Torch is off**.
5. **Accessibility, Reduced Motion & Rotation (Tests 11–18)**
   - Enable TalkBack: verify hand target and bulb announce `"Turn flashlight on, torch currently off"` / `"Turn flashlight off, torch currently on"`.
   - Rotate device while ON: verify torch stays ON and celebration does not replay.
   - Set Animation to **Minimal**: verify static/fade transitions and immediate torch toggle.
6. **Hardware Torch Strength (Test 26, Android 13+ compatible devices only)**
   - On a device supporting `FLASH_INFO_STRENGTH_MAXIMUM_LEVEL > 1`, verify the brightness slider adjusts the physical LED intensity.
