# Gotowi: rehearse your household's crisis plan before you need it

I'm a final-year Computer Science student at the Silesian University of
Technology in Gliwice, Poland. I build Android apps with Kotlin and Jetpack
Compose, and this contest was my first full project with Kotlin Multiplatform.

**The idea.** Poland's official safety guide asks every household to prepare a
crisis plan: contacts for each member, a meeting point near home and another
outside town in case the family is separated and phones stop working. It also
asks for something most people skip: practising the plan together. A plan
written by one person is not a shared plan. When the network is down, the only
plan that works is the one in everyone's head.

Gotowi turns that practice into a five-minute game. Family members pass one
phone around and privately answer questions such as "Phones are down. Where do
you meet near home?" Then the app reveals the answers side by side and says
what they mean: "Today Anna and Piotr would wait in different places." The
family agrees on one answer, the plan is updated on the spot, and a transparent
readiness score shows what is still missing. Everything works offline, and no
data leaves the device.

**Technology.** Gotowi runs on Android, iOS, Desktop and Web from one Kotlin
Multiplatform codebase with Compose Multiplatform. 93% of the production code,
UI included, lives in commonMain. A deterministic rehearsal engine classifies
every answer into five outcomes, and the UI follows MVI with pure reducers.
Storage uses kotlinx.serialization and kotlinx-io with atomic writes, and the
interface is available in English and Polish. More than a hundred tests run
both on the JVM and natively on iOS. I deliberately left out AI: in a safety
tool, every result has to be predictable and explainable.

Try it in your browser: https://karzhaneuski.github.io/gotowi/
