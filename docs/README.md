# e-Portfolio — A206675 Xiong Weijie (SDG 12, EcoTrack)

Static site for the Project 2 e-Portfolio (4 marks). One page, no build step:
open `index.html` directly or host it on GitHub Pages.

**Live site:** <https://xiongweijie123.github.io/A206675_XiongWeijie_Rimaniza_Project2/>

## Hosting

The site is published from the `docs/` folder of the GitHub repository
[`A206675_XiongWeijie_Rimaniza_Project2`](https://github.com/XiongWeijie123/A206675_XiongWeijie_Rimaniza_Project2).
GitHub Pages source: branch `main`, folder `/docs`. The live URL is the one above.
Paste that URL into the UKMFolio **VSR Link** field for Project 2 (the brief says
this field takes the e-Portfolio link, not a YouTube link directly).

## Content status

Already filled in `index.html`:

- Student Profile, including the programme and SDG 12 statement.
- Lab 1–5 screenshots and reflections; Lab 1 and Lab 5 screenshots were captured
  from the submitted Lab 1 and Lab 5 APKs.
- Project 1 and Project 2 problem statements, screenshots and lessons learned.
- Project 2 VSR script PDF, Skills, Resources and downloadable ZIP snapshots.

All seven VSR videos and all three GitHub repository links are filled in.
There are no remaining `TODO` markers in `index.html`. The page follows the
companion e-Portfolio guide: inline CSS only, sticky Home / Labs / Projects /
Reflection / Skills / Resources navigation, responsive embedded YouTube iframes,
short descriptions, reflections, "View on GitHub" project buttons and a footer
with name, matric and year.

## YouTube **Unlisted** videos

- Lab 1 — <https://youtu.be/Qpo_fVJq5y0>
- Lab 2 — <https://youtu.be/AyAXq3u6sS8>
- Lab 3 — <https://youtu.be/QodCBzrJCe0>
- Lab 4 — <https://youtu.be/m_04Cz-y4xw>
- Lab 5 — <https://youtu.be/KP1R2gDIbe8>
- Project 1 VSR (≤ 2 min) — <https://youtu.be/9iV8Sa93fMU>
- Project 2 VSR (≤ 3 min) — <https://youtu.be/RppK1CkHLJ4>

Each video is embedded in its matching Lab or Project card with an iframe; the
direct YouTube links are kept as well.

The Lab 3–5, Project 1 and Project 2 VSR visuals were assembled with AI editing
assistance from the student's own screen captures, app screenshots, code and
voice recordings. The AI-use acknowledgement on the page records this.

## Files

```
eportfolio/
├── index.html                       the whole portfolio (embedded CSS)
├── README.md                        this file
└── assets/
    ├── lab1_1_static_card.png         authentic Lab 1 APK screenshot
    ├── lab2_*.png, lab3_*.png, lab4_*.png
    ├── lab5_*.png                     authentic Lab 5 APK screenshots
    ├── p1_*.png                       Project 1 screenshots
    ├── p2_*.png                       Project 2 screenshots (9 screens)
    ├── project1_problem_statement.pdf
    ├── project2_problem_statement.pdf
    ├── project2_vsr_script.pdf
    └── lab*_*.zip, project*_*.zip     offline source snapshots
```

## Rubric mapped to the page

| Criterion (1 mark each) | Covered by |
|---|---|
| Completeness | 7 sections: Profile, Labs 1–5, Projects 1–2, Reflection, Skills, Resources, Links |
| Video & content quality | Unlisted YouTube links per lab/project + labelled screenshots |
| Reflection depth | Specific challenges (StateFlow/Room/KSP/GPS cache, stale navigation state, Firebase test mode), SDG impact |
| Organisation & design | Sticky nav, sections in the mandatory order, items reachable in ≤ 2 clicks |
