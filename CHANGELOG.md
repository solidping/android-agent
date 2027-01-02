# Changelog

## [0.15.0](https://github.com/solidping/android-agent/compare/v0.14.0...v0.15.0) (2027-01-02)


### Features

* **deps:** update dependency solidping/solidping to v0.81.0 ([#61](https://github.com/solidping/android-agent/issues/61)) ([a530472](https://github.com/solidping/android-agent/commit/a53047203edf76bd11e42b245ac07b19833c7321))

## [0.14.0](https://github.com/solidping/android-agent/compare/v0.13.0...v0.14.0) (2026-12-29)


### Features

* the bundled SolidPing agent is now v0.80.0: an HTTP or MQTT check can compare a timestamp in the answer with the time of the check (`$nowMs - 2h`), requested by [@matheusfenolio](https://github.com/matheusfenolio), and a JavaScript check can start a sub-check with a whole number in its settings, such as `port: 443` ([#59](https://github.com/solidping/android-agent/issues/59)) ([d2786b4](https://github.com/solidping/android-agent/commit/d2786b4dc016c9259fe317fc1187ee9fada24c3e))

## [0.13.0](https://github.com/solidping/android-agent/compare/v0.12.0...v0.13.0) (2026-12-29)


### Features

* a new screen, Settings → "Networks the checks may reach", replaces the "Allowed networks" text field: switches for everything, the internet or all private networks, and a list of networks and devices, where one tap adds the phone's own network. An address typed as `192.168.1.5/24`, which stopped the agent at startup, is now corrected ([#56](https://github.com/solidping/android-agent/issues/56)) ([612734d](https://github.com/solidping/android-agent/commit/612734db430af20d29c1ef9e6261681bdef86209))

## [0.12.0](https://github.com/solidping/android-agent/compare/v0.11.0...v0.12.0) (2026-12-28)


### Features

* a new "Allowed networks" setting chooses what the checks may reach: the internet, local networks, or specific ones such as `192.168.1.0/24`. An agent enrolled from now on reaches the internet only by default: to watch a local network, set it to `public,private` ([#55](https://github.com/solidping/android-agent/issues/55)) ([100b547](https://github.com/solidping/android-agent/commit/100b5476d535edd0600b723ff6f06a6510511b39))
* the bundled SolidPing agent is now v0.79.0 ([#53](https://github.com/solidping/android-agent/issues/53), [#55](https://github.com/solidping/android-agent/issues/55)) ([3e11bc0](https://github.com/solidping/android-agent/commit/3e11bc0387e6b48232eb418a9fd9babb64dbb61e), [100b547](https://github.com/solidping/android-agent/commit/100b5476d535edd0600b723ff6f06a6510511b39))

## [0.11.0](https://github.com/solidping/android-agent/compare/v0.10.0...v0.11.0) (2026-12-24)


### Features

* the bundled SolidPing agent is now v0.78.0 ([#50](https://github.com/solidping/android-agent/issues/50), [#52](https://github.com/solidping/android-agent/issues/52)) ([0f606ae](https://github.com/solidping/android-agent/commit/0f606ae2aaadbb6bb4e6e704277987f03e97bf4d), [527adf9](https://github.com/solidping/android-agent/commit/527adf9f2b09d15024474c3a6462c3f12b94705b))

## [0.10.0](https://github.com/solidping/android-agent/compare/v0.9.0...v0.10.0) (2026-12-22)


### Features

* the agent has its own icon, the SolidPing logo on navy with a blue location pin, so it no longer looks like the SolidPing app ([#48](https://github.com/solidping/android-agent/issues/48)) ([cba6460](https://github.com/solidping/android-agent/commit/cba6460e1ed51562d1a588842cb7862f8d4501a9))
* the bundled SolidPing agent is now v0.76.0 ([#47](https://github.com/solidping/android-agent/issues/47)) ([1d83691](https://github.com/solidping/android-agent/commit/1d83691a2eaf7cb7bfa6bd5832591cd0d8717750))

## [0.9.0](https://github.com/solidping/android-agent/compare/v0.8.0...v0.9.0) (2026-12-22)


### Features

* the bundled SolidPing agent is now v0.75.0 ([#45](https://github.com/solidping/android-agent/issues/45)) ([a6db860](https://github.com/solidping/android-agent/commit/a6db8606900cea29dbeb350618075c265368a871))

## [0.8.0](https://github.com/fclairamb/solidping-android-agent/compare/v0.7.0...v0.8.0) (2026-12-19)


### Features

* the bundled SolidPing agent is now v0.72.0 ([#41](https://github.com/fclairamb/solidping-android-agent/issues/41), [#43](https://github.com/fclairamb/solidping-android-agent/issues/43)) ([f0a3b3a](https://github.com/fclairamb/solidping-android-agent/commit/f0a3b3a53d7319f2143e66a13766ee3b89792d11), [f019d80](https://github.com/fclairamb/solidping-android-agent/commit/f019d8091c155e010bc848e6a45a941175fd59ab))

## [0.7.0](https://github.com/fclairamb/solidping-android-agent/compare/v0.6.0...v0.7.0) (2026-12-17)


### Features

* the bundled SolidPing agent is now v0.70.0 ([#36](https://github.com/fclairamb/solidping-android-agent/issues/36), [#38](https://github.com/fclairamb/solidping-android-agent/issues/38), [#40](https://github.com/fclairamb/solidping-android-agent/issues/40)) ([3fe22f8](https://github.com/fclairamb/solidping-android-agent/commit/3fe22f8061ecb0a2b55c3b53c8eacbdc33d2a5a5), [dc63639](https://github.com/fclairamb/solidping-android-agent/commit/dc63639f1dcd37c936ac1f9752c425ccdb193605), [e6d693d](https://github.com/fclairamb/solidping-android-agent/commit/e6d693d15b3fd9a90a269b96a476395ef5677b47))


### Bug Fixes

* **deps:** update androidx.core:core-ktx to v1.20.0 ([#39](https://github.com/fclairamb/solidping-android-agent/issues/39)) ([85120dd](https://github.com/fclairamb/solidping-android-agent/commit/85120dd353b586cc99a9b6d2255e85abe511737b))

## [0.6.0](https://github.com/fclairamb/solidping-android-agent/compare/v0.5.1...v0.6.0) (2026-12-14)


### Features

* the bundled SolidPing agent is now v0.69.0 ([#34](https://github.com/fclairamb/solidping-android-agent/issues/34)) ([c758452](https://github.com/fclairamb/solidping-android-agent/commit/c758452d0386b3576ea1bb16b41e255e3f41bbd6))

## [0.5.1](https://github.com/fclairamb/solidping-android-agent/compare/v0.5.0...v0.5.1) (2026-12-13)


### Bug Fixes

* new settings now restart the agent cleanly (the old one is fully stopped first), the app logs its own status lines, and the battery-optimization hint is clearer ([#31](https://github.com/fclairamb/solidping-android-agent/issues/31)) ([d984871](https://github.com/fclairamb/solidping-android-agent/commit/d98487174554c7436ed05efb07348f6ea4431211))
* the logs scroll to follow new lines (scrolling up pauses it) and the status stays pinned on top ([#33](https://github.com/fclairamb/solidping-android-agent/issues/33)) ([be9875a](https://github.com/fclairamb/solidping-android-agent/commit/be9875a3c937a8c964b068c98dd852fc90674359))

## [0.5.0](https://github.com/fclairamb/solidping-android-agent/compare/v0.4.0...v0.5.0) (2026-12-12)


### Features

* settings screen (server URL, agent name, log level, max idle delay), Stop agent moved to the menu, shake to report a bug, and the agent and app versions in the title ([#27](https://github.com/fclairamb/solidping-android-agent/issues/27)) ([018b9c2](https://github.com/fclairamb/solidping-android-agent/commit/018b9c2bf1b4939a808969c2d20db050f4b2fbd9))
* **agent:** bundle the SolidPing agent v0.68.0 (was v0.67.0) ([#24](https://github.com/fclairamb/solidping-android-agent/issues/24), [#28](https://github.com/fclairamb/solidping-android-agent/issues/28)) ([0578657](https://github.com/fclairamb/solidping-android-agent/commit/0578657e1028751d0f18520216daa79dae48356c), [7303730](https://github.com/fclairamb/solidping-android-agent/commit/730373078bcc929df3e7cd3bc04e759d6563ff8a))

## [0.4.0](https://github.com/fclairamb/solidping-android-agent/compare/v0.3.0...v0.4.0) (2026-12-10)


### Features

* **agent:** bundle the SolidPing agent v0.67.0 (was v0.66.0) ([#22](https://github.com/fclairamb/solidping-android-agent/issues/22)) ([0e83db3](https://github.com/fclairamb/solidping-android-agent/commit/0e83db3eee3513d476533d01b7fd3a377e75f332))

## [0.3.0](https://github.com/fclairamb/solidping-android-agent/compare/v0.2.1...v0.3.0) (2026-12-09)


### Features

* show the real agent status and simplify the main screen ([#14](https://github.com/fclairamb/solidping-android-agent/issues/14)) ([540de79](https://github.com/fclairamb/solidping-android-agent/commit/540de7901f13a57bc9cd952321403f82fd373549))
* report the app version and Android release to the SolidPing agent ([#20](https://github.com/fclairamb/solidping-android-agent/issues/20)) ([589b4dc](https://github.com/fclairamb/solidping-android-agent/commit/589b4dc638f67100262104038efe8fb65767e185))


### Bug Fixes

* **build:** align the NDK API level with minSdk 24 ([#19](https://github.com/fclairamb/solidping-android-agent/issues/19)) ([0ab5cfe](https://github.com/fclairamb/solidping-android-agent/commit/0ab5cfebb78f078a44c931df2a8b241b640b6d3b))


### Dependencies

* Android Gradle plugin 9.5, Gradle 9.9, compileSdk 37, androidx.core 1.19, JDK 25 in CI and the GitHub Actions majors ([#18](https://github.com/fclairamb/solidping-android-agent/issues/18))

## [0.2.1](https://github.com/fclairamb/solidping-android-agent/compare/v0.2.0...v0.2.1) (2026-12-09)


### Bug Fixes

* **release:** publish to the closed test with release notes ([#15](https://github.com/fclairamb/solidping-android-agent/issues/15)) ([6625dbd](https://github.com/fclairamb/solidping-android-agent/commit/6625dbd82d18f22a19aa35f1bbfb5de6a47182b1))

## [0.2.0](https://github.com/fclairamb/solidping-android-agent/compare/v0.1.1...v0.2.0) (2026-12-09)


### Features

* **deps:** update dependency fclairamb/solidping to v0.66.0 ([#9](https://github.com/fclairamb/solidping-android-agent/issues/9)) ([40ef799](https://github.com/fclairamb/solidping-android-agent/commit/40ef799a5d73fb538c09dccb8dc30e30aa6c91b2))
* store listing, launcher icon and privacy policy link for Play ([#6](https://github.com/fclairamb/solidping-android-agent/issues/6)) ([8a03459](https://github.com/fclairamb/solidping-android-agent/commit/8a03459bb6ad0c517877f0032e47e27a4a202e96))


### Bug Fixes

* **deps:** update gradle dependencies (non-major) ([#7](https://github.com/fclairamb/solidping-android-agent/issues/7)) ([8a81fe7](https://github.com/fclairamb/solidping-android-agent/commit/8a81fe70ddeffec9b8bb4a06a6a44f36eef021dc))
