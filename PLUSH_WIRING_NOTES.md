# AutoStop Plush Overlay Wiring Notes

`AutoStopPlushOverlays.kt` এখন তৈরি হয়ে গেছে। আপনার বিদ্যমান business logic ও Firebase/Shizuku/Accessibility কল অক্ষত রাখতে প্রতিটি Activity-র `setContent` বা স্ক্রিন ব্লকে নিচের helper-টি কল করুন:

1. `MainActivity.kt` -> `MainPlushOverlay(onSameNetClick = ..., onDifNetClick = ...)`
2. `LocalModeActivity.kt` -> `LocalModePlushOverlay(onAuthorClick = ..., onClientClick = ...)`
3. `AuthorActivity.kt` -> `AuthorPlushOverlay(onOffClick = ..., onHomeClick = ...)`
4. `ClientActivity.kt` -> `ClientPlushOverlay(pin = ..., onPinChange = ..., onStartClick = ..., onStopClick = ..., onAccessibilityClick = ..., onAdminClick = ..., onShizukuClick = ..., onBatteryClick = ..., onHomeClick = ...)`
5. `ui/LoginActivity.kt` -> `LoginPlushOverlay(onSignInClick = ...)`
6. `ui/DifNetModeActivity.kt` -> `DifNetModePlushOverlay(onAdminClick = ..., onVictimClick = ..., onSignOutClick = ...)`
7. `ui/DeviceListActivity.kt` -> `DeviceListPlushOverlay(...)`
8. `ui/DifNetVictimActivity.kt` -> `DifNetVictimPlushOverlay(...)`
