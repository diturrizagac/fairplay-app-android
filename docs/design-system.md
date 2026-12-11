# Convocados design system

Source: the "Convocados · iOS & Android flows" prototype. Dark, glass surfaces over a Dusk background, coral for action, aqua for focus and state.

## Colour

| Token | Hex | Use |
| --- | --- | --- |
| Midnight | `#12102B` | Page base, text on coral/aqua fills |
| Dusk | `#2A2566` | Gradient start, avatar ring |
| Coral | `#FF5C39` | Primary action, selection, progress, FAB |
| Aqua | `#2FE0CE` | Focus ring, icons, links, positive state |
| Cloud | `#F4F2FF` | Text and icons (62% for secondary text) |
| Floodlight | `#FFD23F` | Warnings, "ready" state |
| Red Card | `#FF6B85` | Errors, destructive (UI). Brand red `#CF1A42` is for the logo only |

Background: linear Dusk to Midnight (stop 70%), an aqua glow (33%) at the left edge, 64% down, and a coral glow (40%) at the top right.

## Glass

Fill white 10%, blur 22 and saturation 1.7, 1 pt rim at white 22%, a top highlight fading from white 35% over the first 42% of the edge, shadow black 25% radius 15 y 10.

- iOS 26: `glassEffect` (Liquid Glass) inside `convocadosGlass`. Pass `interactive: true` for tappable surfaces.
- iOS < 26 and Android: material blur (`ultraThinMaterial`, Haze with RenderEffect on API 31+) and a higher-opacity fill when blur is unavailable.
- Blur only on isolated overlays (tab bar, top bar, sheets). Cards use the same finish without nested blur.

## Shape and spacing

Card 28, input 18, sheet 40, capsule for buttons, chips and tab bar. Spacing scale: 2, 4, 8, 12, 16, 20, 24, 32.

## Type

Inter on Android, SF on iOS. Screen title 34/900, display 30/900, card title 25/900, body 15, footnote 13, section label 12/700 uppercase tracking 1.2, button 17/700, chip 11/800.

## Components

| Component | iOS | Android |
| --- | --- | --- |
| Background | `ConvocadosBackground` | `ConvocadosBackdrop` |
| Glass card | `GlassCard` | `GlassCard` |
| Text field | `ConvocadosTextField` | `GlassTextField` |
| Buttons | `.buttonStyle(.convocados(.primary / .secondary / .destructive))` | `PrimaryButton`, `SecondaryGlassButton`, `DestructiveButton` (`loading` param) |
| Segmented control | `GlassSegmentedControl` | `GlassSegmentedControl` |
| Tab bar | `GlassTabBar` | `FloatingGlassTabBar` |
| Chip / status | `ConvocadosChip`, `StatusBadge` | `GlassTag`, `StatusBadge` |
| Avatar | `ConvocadosAvatar` | `Avatar` |
| Spots bar | `SpotsProgressBar` | `SpotsProgressBar` |
| Empty / loading / error | `ConvocadosEmptyState`, `ConvocadosLoadingView`, `InlineErrorBanner` | `EmptyState`, `LoadingState`, `InlineErrorBanner` |
| Section header | `ConvocadosSectionHeader` | `SectionHeader` |
| List rows in a card | `GlassCard(inset: 0)` plus dividers at white 12% | `GlassCard` with `StatRow` |

## Rules

- No stock `Form`, `List` rows, bordered buttons or Material buttons on screens. Use the components above.
- Primary button is the only coral fill on a screen, one per view. Secondary actions are glass.
- Secondary text is Cloud at 62%, never the system `.secondary` colour.
- Errors use `InlineErrorBanner` or the field's `error`, in Red Card.
- Selected state: coral 22% tint plus coral rim. Focus: aqua rim.
- Respect Reduce Motion, Reduce Transparency and a 44 pt minimum touch target.
