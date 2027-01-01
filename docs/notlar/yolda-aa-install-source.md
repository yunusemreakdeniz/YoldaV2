# yolda-aa-install-source

> Android Auto shows Yolda only if installer=com.android.vending AND initiator=package installer (not shell); pm install -i is not enough

On 2026-12-08 the user reported that with `pm install -i com.android.vending` through Shizuku, Android Auto showed only "Yolda Liste", not "Yolda". KingInstaller worked. Its source (github fcaronte/KingInstaller) shows the check: the installing package must be Play Store and the initiating package must be a package installer, never com.android.shell.

v2-304 opens the system package installer through Shizuku with `am start ... INSTALL_PACKAGE --es android.intent.extra.INSTALLER_PACKAGE_NAME com.android.vending`. `YoldaInstaller.carReady` checks both values. Verified on the user's phone on 2026-12-08, after they uninstalled KingInstaller: Yolda appeared in Android Auto. Until then the INSTALL_PACKAGE intent had gone to KingInstaller. v2-305 targets the system package installer with `am start -p`.

**Why:** two releases (v2-302 update, v2-303 wizard) shipped the shell method and broke Android Auto visibility.

**How to apply:** never go back to `pm install` for self-install or updates.

Related facts from the same day:
- The tests.yml `classes` input takes space-separated short class names (`YoldaUiUxTest YoldaFunctionalTest`), not fully qualified names or commas.
- Android backup restored the `yolda_home` prefs after reinstall. Per-device setup state now lives in `yolda_device`, which is excluded from backup.

See [yolda-loop-workstreams](yolda-loop-workstreams.md).
