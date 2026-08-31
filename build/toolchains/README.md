# NDK toolchains

Shared CMake toolchain configuration for vendored native libraries.

Determined so far:

- **Target ABIs** come from B-08 in the resolved build profile, applied by the Android convention
  plugin as `ndk.abiFilters`. Never hard-code an ABI in a library's build scripts.
- **16 KB page alignment** — `android-page-size.cmake`. Required by recent Android releases and
  called out in §13.2.6.

Still to determine, per library, when the first one is vendored (§13.2.6):

- NDK version and C++ standard library (`c++_shared` vs `c++_static`) — one choice, repo-wide,
  because two natives linking different runtimes is a crash waiting to happen.
- Whether the library is viable on-device at all, or is inherently server-side. §8.4.2b's tier
  split is re-derived from that determination rather than assumed.
- APK/AAB size impact per library and per ABI.
