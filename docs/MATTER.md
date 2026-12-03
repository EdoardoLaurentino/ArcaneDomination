# Matter: universal portal loop
- Natural underground portal, 8 stability. Empty-hand right click extracts one essence and consumes one stability. Sneak with empty hand inspects stability. At zero the portal disappears.
- Sneak-use an empty arcane vessel (endgame recipe includes a Nether Star) to confine a surviving portal. This is an instantaneous placeholder for the full ritual. Captured portal does not decay.
- Extractor: confined portal + 400 FE per 400 ticks -> 1 essence, portal retained.
- Duplicator: 1 ore + 1/2/4 essence + 2000 FE per essence -> 2 identical ore blocks per 200 ticks. Ore eligibility and rarity controlled by item tags; essence and vessels explicitly excluded. Both machines have GUI and energy capability. Transactions commit output, input and FE together or roll back.
- Models are vanilla placeholders; no animated portal or dedicated vessel UI yet. Portal stability feedback is an actionbar, not a GUI. No item automation capability yet; FE is exposed. Numeric values are provisional code constants, not yet external config.
- New chunks only for worldgen. Compilation and gameplay tests pending. External FE source required.
