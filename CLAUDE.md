# SolarSystem Development Rules

## Code Style

- **No comments** — code should be self-explanatory through naming; put rationale in commit messages or chat
- **No Spacer** — use Modifier.padding() instead; only use Spacer if weight distribution is needed (e.g., Arrangement.spacedBy)
- **Flatten composable trees** — max 2 levels of composable functions nested in one place; break larger layouts into separate @Composable functions
- **No deep nesting** — if a composable calls another that calls another (3+ levels), refactor into sibling functions

## Performance

- **Minimize recomposition** — read animation state in graphicsLayer/drawBehind lambdas, not in composition
- **Static backgrounds** — build once, reference as-is; don't rebuild on every state change
- **Use modifiers for animation** — Modifier.graphicsLayer { } and Modifier.offset { } run in draw phase, not composition
- **Animation state stays in parent** — apply graphicsLayer at the call site (EarthIntroScreen), not inside child composables (EarthHeader, SwipeHint); don't pass animated values as parameters to child functions, as this causes recomposition
- **graphicsLayer uses pixels, not dp** — when setting `translationY`, `translationX`, or other transform values, use `.dp.toPx()` to convert: `translationY = value * 300.dp.toPx()` not `translationY = value * 300f`
- **No alpha on sliding animations** — don't combine alpha fading with translationY/translationX; if a component slides in/out, let it slide alone without fade

## Layout & Styling

- **Typography in AppTheme** — define styles (Title, Subtitle, Label, Body, Headline, Tagline) once; apply color inline at Text call
- **Color inline** — pass color as a parameter to Text, not in the TextStyle definition
- **Precise measurements** — match Figma specs exactly; document non-obvious values in the code context (not comments)

## Git & Commits

- **Atomic commits** — one feature or fix per commit
- **Descriptive messages** — explain the why, not the what
- **Test before push** — verify builds and runs; check previews for visual correctness
