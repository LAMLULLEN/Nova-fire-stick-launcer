# NOVA 0.1.0 — handleiding

## Status (eerlijk)
De code is geschreven maar **nog niet gecompileerd of op een Fire TV getest**: in mijn werkomgeving is geen Android SDK en geen internet voor Gradle. Er is dus nog **geen APK**. Mogelijk moeten er een paar kleine compilatiefouten gerepareerd worden; stuur me dan de foutmelding.

## APK bouwen zonder computer (via je telefoon)
1. Maak een gratis account op github.com en maak een nieuwe (privé) repository.
2. Upload de inhoud van deze map (de zip uit het gesprek uitpakken, bestanden uploaden via "Add file > Upload files"; zorg dat `.github/workflows/build.yml` meekomt).
3. Ga naar het tabblad **Actions**, open de run "Build NOVA APK" en wacht tot hij groen is.
4. Download onderaan het artefact **NOVA-debug-apk** (zip, bevat `app-debug.apk`).

## Installeren op de Fire TV Stick
1. Fire TV: Instellingen > Mijn Fire TV > Ontwikkelaarsopties > **Apps van onbekende bronnen** aan.
2. Installeer op de Fire TV de app **Downloader** (Amazon Appstore).
3. Zet de APK online (bijv. via je GitHub-artefact of Google Drive-deelkoppeling) en haal hem op met Downloader, of gebruik "Apps2Fire" vanaf je telefoon.
4. Start NOVA via Instellingen > Applicaties > Geïnstalleerde apps beheren, of via Apps.

## Wat echt werkt (zodra het compileert)
- Beginscherm met klok (24/12 uur, seconden optioneel), datum, favorietenrij, "recent via NOVA gestart", alle apps
- Automatische herkenning van geïnstalleerde apps; apps openen
- Favorieten kiezen en volgorde aanpassen (houd Selecteer ingedrukt of druk Menu op een app)
- 6 zelfgetekende achtergronden, automatisch wisselen met interval, glas-intensiteit
- Instellingen: achtergrond, wisselen, klok, glas, favorieten, apps verbergen, assistent-taal en voorlezen
- Bediening met Fire TV-afstandsbediening (pijltjes, Selecteer, Terug, Menu), duidelijke focusrand
- Geen reclame, geen netwerkverkeer
- Assistent-scherm: glazen UI, animatie (luisteren/denken/spreken), typen, voorlezen (als er een Nederlandse stem is), commando's: "open <app>", tijd, datum, mop

## Wat nog niet werkt / extra ontwikkeling nodig
- **Echte AI-gesprekken, internet zoeken, weer, nieuws, films/series zoeken, "Zet Cars 3 op"**: vereist een AI-API (bijv. Claude of OpenAI-sleutel) en zoekdiensten; nog niet aangesloten.
- **Spraakherkenning**: de Fire TV Stick heeft vaak geen Android-spraakherkenningsdienst; dan kan alleen getypt worden. Oplossing later: eigen cloud-spraakherkenning.
- **Telefoon als afstandsbediening**: nog niet gebouwd (vereist een tweede app + netwerkverbinding).
- Recent gebruikt toont alleen apps die je via NOVA hebt gestart.

## Alexa-knop en Home-knop (belangrijk)
- Op Fire OS 7 kan een gewone app de **Alexa-microfoonknop niet overnemen**; die is vergrendeld voor Alexa. NOVA luistert wel naar zoek/assistent-toetsen, maar de Alexa-knop komt daar normaal niet aan.
- Amazon blokkeert **eigen launchers als standaard** op Fire OS 7 (de 3e-generatie Fire TV Stick valt hierbij; bron: [AFTVnews](https://www.aftvnews.com/amazon-blocks-custom-home-launchers-with-latest-fire-tv-software-update/)). NOVA vervangt het Amazon-beginscherm dus niet; het draait als gewone app. Een omweg is een knop-remapper-app, maar dat is niet gegarandeerd en ik beloof het niet.
