# Sunprint fonts

The font files under `src/commonMain/composeResources/font` ship with the respective
copyright notices and SIL Open Font License 1.1 texts in `composeResources/files/licenses`.

- [Manrope 4.505](https://github.com/google/fonts/tree/main/ofl/manrope) • Latin UI
- [Noto Sans 2.015](https://github.com/google/fonts/tree/main/ofl/notosans) • Russian and Kazakh UI, including Ә Ғ Қ Ң Ө Ұ Ү Һ І
- [IBM Plex Mono 2.3](https://github.com/google/fonts/tree/main/ofl/ibmplexmono) • original unmodified Medium file for timers and data

For consistent weight selection across Compose targets the first two families use static
instances of the Google Fonts variable TTFs. Generate Medium, Bold and ExtraBold with
`fonttools varLib.instancer` at `wght=500`, `700`, `800` respectively, with
`--update-name-table` and `wdth=100` for Noto Sans. Manrope lacks Ә Ғ Қ Ң Ұ and
their lowercase pairs. Select Noto Sans for the entire Cyrillic locale to avoid mixing
system fallback metrics within one line.
