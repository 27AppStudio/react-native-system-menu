<h1><img src="docs/images/banner.svg" width="100%" alt="@27appstudio/react-native-system-menu by 27AppStudio"></h1>

<p>
  <a href="https://www.npmjs.com/package/@27appstudio/react-native-system-menu"><img src="https://img.shields.io/npm/v/@27appstudio/react-native-system-menu?label=npm&labelColor=0B0B0F&color=3340FF" alt="npm version"></a>
  <a href="https://github.com/27AppStudio/react-native-system-menu/actions/workflows/ci.yml"><img src="https://img.shields.io/github/actions/workflow/status/27AppStudio/react-native-system-menu/ci.yml?branch=main&label=ci&labelColor=0B0B0F" alt="CI status"></a>
  <a href="#installation"><img src="https://img.shields.io/badge/platforms-iOS%20%7C%20Android-3340FF?labelColor=0B0B0F" alt="Platforms: iOS and Android"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-MIT-3340FF?labelColor=0B0B0F" alt="MIT license"></a>
</p>

Native context menus for React Native, with the Android menu opening right where the finger is.

Long-press a card and a Material 3 menu appears under the finger, in your app's colors. Other React Native menu libraries drop the menu under the view or use Android's older built-in menu (see [the comparison](#compared-with-other-menu-libraries)). On iOS it's the system menu, so both platforms feel native:

- **Android**: a Material 3 popup (AppCompat `PopupMenu` with Material 3 styles), opened at the finger on a long press, or on a tap for a header menu. Hold, slide onto an item and release to pick it in one gesture, as on iOS. Or set `androidMenuPosition="view"` to open it under the card, as iOS places its menu. Destructive items take your color.
- **iOS**: SwiftUI's `.contextMenu` around your React views. The card lifts and the menu is the system's own, in Liquid Glass on iOS 26 and later.

| iOS 26                                                                                                                                                                                  | iOS 18                                                                                                                                          | Android                                                                                                                                                                         |
| --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| <img src="docs/images/ios26-albums-light.png" width="220" alt="iOS 26: the Lisbon album card lifted, with a Liquid Glass menu: Share, Add to Favorites, Rename and a red Delete Album"> | <img src="docs/images/ios18-albums-light.png" width="220" alt="iOS 18: the same card and menu in the classic style, over a blurred album grid"> | <img src="docs/images/android-albums-light.png" width="220" alt="Android: a Material 3 popup with icons, opened where the finger pressed the Lisbon card, Delete Album in red"> |

Photos by [Martin Kallur](https://unsplash.com/@mkallur?utm_source=27appstudio_showcase&utm_medium=referral), [Christopher Politano](https://unsplash.com/@poli_graphy?utm_source=27appstudio_showcase&utm_medium=referral), [Elijah Cobb](https://unsplash.com/@elijahjcobb?utm_source=27appstudio_showcase&utm_medium=referral), [Hari Nandakumar](https://unsplash.com/@hariprasad000?utm_source=27appstudio_showcase&utm_medium=referral), [Yusheng Deng](https://unsplash.com/@akiradeng?utm_source=27appstudio_showcase&utm_medium=referral), [T](https://unsplash.com/@tanyabarrow?utm_source=27appstudio_showcase&utm_medium=referral) on [Unsplash](https://unsplash.com/?utm_source=27appstudio_showcase&utm_medium=referral). The albums pass Splitify's default tint (ink in light mode, cream in dark mode) and the system red for destructive items. The scene is in [`example/src/Showcase.tsx`](example/src/Showcase.tsx), captured and framed by [`scripts/screenshots`](scripts/screenshots).

It's a Fabric component: no Expo modules, no config plugin.

Built for [Splitify](https://splitify.cc).

## Installation

```sh
npm install @27appstudio/react-native-system-menu
cd ios && pod install
```

Requirements:

- React Native 0.84+ with the New Architecture
- **Android**: nothing more. The library ships `com.google.android.material:material` 1.13. Your app theme can stay AppCompat: menus are built with their own Material 3 theme (see [Android theme](#android-theme)).

## Usage

```tsx
import { ContextMenu } from '@27appstudio/react-native-system-menu';
import { TouchableOpacity } from 'react-native';

<ContextMenu
  actions={[
    {
      id: 'edit',
      title: 'Edit',
      systemImage: 'pencil',
      androidIcon: 'ic_edit',
    },
    {
      id: 'delete',
      title: 'Delete',
      systemImage: 'trash',
      androidIcon: 'ic_delete',
      destructive: true,
    },
  ]}
  androidDestructiveColor="#FF3B30"
  iosPreviewCornerRadius={24}
  onActionPress={({ nativeEvent }) => handle(nativeEvent.id)}
>
  <TouchableOpacity onPress={open}>
    <Card />
  </TouchableOpacity>
</ContextMenu>;
```

`ContextMenu` is a plain native view: give it a style, a `testID` and accessibility props as you would a `View`. It works with Reanimated's `createAnimatedComponent`, so a card can use `layout` and `exiting` animations.

### A pressable child

A long press opens the menu and never presses the child: on iOS SwiftUI cancels the press, on Android the library does.

On iOS, touches that Detox synthesizes inside the app are not cancelled, so under Detox a long press also presses the child. If your Detox tests long-press a pressable, give it these props on iOS:

```tsx
<TouchableOpacity
  onPress={open}
  {...(Platform.OS === 'ios' && {
    delayLongPress: 250,
    onLongPress: () => {},
  })}
>
```

React Native then drops a press held longer than 250ms, so Detox sees the menu alone. Real users get the same, plus a short gap between 250ms and the menu where a release does nothing.

## API

| Prop                      |                                                                                                                                                                                                                                         |
| ------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `actions`                 | The menu, in order. Each has an `id`, a `title`, and optionally `systemImage`, `androidIcon` and `destructive`.                                                                                                                         |
| `onActionPress`           | Called with `{ nativeEvent: { id } }`, the `id` of the item picked.                                                                                                                                                                     |
| `androidTrigger`          | `'longPress'` (default) or `'tap'`, for a menu behind a button.                                                                                                                                                                         |
| `androidDestructiveColor` | Android: the title and icon of destructive items. iOS always uses its system red.                                                                                                                                                       |
| `androidMenuPosition`     | Android: `'touch'` (default) opens the menu at the finger. `'view'` opens it under the view, flush with its outer edge, and above it when there's no room below, as on iOS. A `'tap'` header menu with `'view'` drops under its button. |
| `iosPreviewCornerRadius`  | iOS: the corner radius of the lifted card, usually your view's own. Defaults to `0`.                                                                                                                                                    |

`systemImage` is an SF Symbol name. `androidIcon` is the name of a drawable in your app's resources.

## Android theme

Menus are built with the `Theme.RNContextMenu` style, a plain `Theme.Material3.DayNight.NoActionBar`. To change the surface, corners or text, redefine it in your app's `android/app/src/main/res/values/styles.xml`; your app's resources win over the library's:

```xml
<style name="Theme.RNContextMenu" parent="Theme.Material3.DayNight.NoActionBar">
    <item name="android:contextPopupMenuStyle">@style/AppMenuPopup</item>
    <item name="textAppearanceLargePopupMenu">@style/AppMenuItem</item>
</style>

<style name="AppMenuPopup" parent="Widget.Material3.PopupMenu.ContextMenu">
    <item name="android:popupBackground">@drawable/menu_background</item>
</style>

<style name="AppMenuItem" parent="TextAppearance.Material3.BodyLarge">
    <item name="android:textColor">@color/label</item>
</style>
```

Menu rows read the un-prefixed `textAppearanceLargePopupMenu`, not the `android:` attribute.

The library then applies `ThemeOverlay.RNContextMenu.Rows` on top: each row draws its own pressed state, so the row under the finger highlights when you hold, slide and release. To change the row background or the list selector, point `rnContextMenuRowsOverlay` at your own overlay, with the library's as its parent:

```xml
<style name="Theme.RNContextMenu" parent="Theme.Material3.DayNight.NoActionBar">
    <item name="rnContextMenuRowsOverlay">@style/AppMenuRows</item>
</style>

<style name="AppMenuRows" parent="ThemeOverlay.RNContextMenu.Rows">
    <item name="android:itemBackground">@drawable/menu_row_background</item>
</style>
```

## Testing with Detox

Long-press the `ContextMenu` (or the child), then tap the item by text:

```ts
await element(by.id('card-menu')).atIndex(0).longPress();
await element(by.text('Edit')).atIndex(0).tap();
```

While the iOS menu animates in, an item can show as two or three labels stacked at the same spot, so take the first match.

## Platform notes

- **Detox on iOS**: Detox creates its touches in the app, and UIKit gives such a touch its gesture recognizers by walking the private `_parentGestureRecognizerContainer` chain. SwiftUI's host answers `nil` until it has been asked once, and the touch then reached nothing. The library asks when the menu enters a window and on every hit test made without an event, as [react-native-pager-view does](https://github.com/callstack/react-native-pager-view/pull/1208). The selector is guarded by `responds(to:)`: if Apple removes it, synthesized taps stop working and nothing crashes. Real touches never depend on it.
- **iOS 26 and later**: as the card returns after a cancel, the system briefly crossfades it (a fraction of a second). Apple's own `.contextMenu` does the same.
- **Android anchor**: the popup is anchored to a temporary 1px view added to the window's content, at your finger, outside React Native's view tree.

## Compared with other menu libraries

Checked against each library's published source in December 2026: [`@expo/ui`](https://docs.expo.dev/versions/latest/sdk/ui/) 58.1.0, [`@react-native-menu/menu`](https://github.com/react-native-menu/menu) 2.4.0, [`react-native-context-menu-view`](https://github.com/mpiannucci/react-native-context-menu-view) 1.21.0.

|                                 | system-menu                                                                            | `@expo/ui`                                                                  | `@react-native-menu/menu`                                           | `react-native-context-menu-view`                                  |
| ------------------------------- | -------------------------------------------------------------------------------------- | --------------------------------------------------------------------------- | ------------------------------------------------------------------- | ----------------------------------------------------------------- |
| Needs Expo                      | No                                                                                     | Yes: the `expo` package and Expo modules                                    | No                                                                  | No                                                                |
| Components                      | One `ContextMenu` for both platforms                                                   | Two trees: SwiftUI `ContextMenu` on iOS, Compose `DropdownMenu` on Android  | One `MenuView`                                                      | One `ContextMenu`                                                 |
| iOS menu                        | SwiftUI `.contextMenu`                                                                 | SwiftUI `ContextMenu`                                                       | `UIMenu` on a button, or a `UIContextMenuInteraction` on long press | `UIContextMenuInteraction`                                        |
| Android menu                    | Material 3 popup (Material Components)                                                 | Compose Material 3 dropdown                                                 | Framework `android.widget.PopupMenu`                                | Framework floating context menu                                   |
| Android position                | At the finger (default), or under the view as on iOS with `androidMenuPosition="view"` | Under its anchor, opened by an `expanded` state you manage                  | Under the view, left or right aligned                               | At the finger, on long press, or on a tap with `dropdownMenuMode` |
| Hold, slide, release on Android | Yes: the row under the finger highlights, lifting picks it                             | No: Compose's `DropdownMenu` (material3 1.5.0-beta01) has no drag-to-select | No                                                                  | No                                                                |
| New Architecture on Android     | Fabric component from codegen                                                          | Expo modules                                                                | `requireNativeComponent` (the legacy interop layer)                 | `requireNativeComponent` (the legacy interop layer)               |
| Lifted card radius on iOS       | `iosPreviewCornerRadius`                                                               | Custom `Preview` view                                                       | Not configurable                                                    | `borderRadius`                                                    |

What it does not have:

- **Submenus, toggles, pickers and custom previews.** `@expo/ui` has them all, `@react-native-menu/menu` has submenus and checked states.
- **Material 3 Expressive menus on Android.** They exist only in Compose Material 3 1.5, which needs compileSdk 37 and AGP 9.1; React Native 0.84 builds with 36 and 8.12. `@expo/ui` gets them through Compose.
- **Old React Native.** It needs 0.84+ with the New Architecture. `react-native-context-menu-view` and `@react-native-menu/menu` also run on the old one.

Pick it for a bare React Native app where long-pressing a card should feel like the system on both platforms: the iOS lift and Liquid Glass, and on Android a Material 3 menu where the finger is or under the card, picked in one gesture, styled with your app's colors.

## Contributing

- [Development workflow](CONTRIBUTING.md#development-workflow)
- [Sending a pull request](CONTRIBUTING.md#sending-a-pull-request)
- [Code of conduct](CODE_OF_CONDUCT.md)

## License

MIT

## react-native-system-menu is made by 27AppStudio

[27AppStudio](https://27appstudio.com) is an independent French mobile app studio. We build iPhone and Android apps, and open-source the native UI components and release tooling we make along the way. Need a hand with a React Native app? [Get in touch](https://27appstudio.com).
