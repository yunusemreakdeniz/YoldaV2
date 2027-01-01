# yolda-no-shizuku-only-features

> Yolda features must not depend on Shizuku; the Shizuku virtual-display Maps-in-a-box idea was rejected on 2026-12-08

On 2026-12-08 the user rejected my proposal to run Google Maps inside a Yolda box through a Shizuku virtual display (the scrcpy --new-display method). They said: "Kalsın, shuzukisiz yükleyenlerde sorun yaşanmasın sonra."

**Why:** some people install Yolda without Shizuku, and a feature that only works with it would break for them.

**How to apply:** don't propose user-facing features that need Shizuku. Shizuku stays only for install and Android Auto setup (see [yolda-aa-install-source](yolda-aa-install-source.md)). If the in-app map comes up again, the remaining options are a native embedded map (not web) or Android Auto's own split screen.
