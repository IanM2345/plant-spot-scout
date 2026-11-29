# Plant Spot Scout

Plant Spot Scout is an Android app that helps you find the best place in your home for each of your plants. You measure the light in a few places ("spots") using your phone's light sensor, and the app tells you which spot suits each plant and why.

Most light meter apps just show a number. This app turns readings into simple light bands and gives a reason for every suggestion, for example "Too dark for a Monstera, try the Kitchen sill".

## Features

### Measuring light
- 60 second measuring session using the phone's ambient light sensor
- Live gauge showing the light level and its band
- Uses the accelerometer to skip readings while the phone is moving, with a "Hold still" warning
- Rejects a session if the phone moved too much
- Demo mode and manual entry for phones without a light sensor

### Spots
- Save spots with a name, room and photo
- Filter spots by room
- House light summary showing how many spots fall into each light band
- Spot details with the best plants for that spot

### Plants
- "Where should this go?" ranks your spots for any plant, closest light match first
- A short reason for every spot, such as "Best match" or "A bit dim, growth will slow"
- Identify a plant from a photo using the Pl@ntNet API
- If you're offline or identification fails, you can pick the plant from a list instead

## Light bands

| Band | Light level |
|---|---|
| Low | under 500 lux |
| Medium | 500 to 2,500 lux |
| Bright indirect | 2,500 to 10,000 lux |
| Direct sun | over 10,000 lux |

Phone light sensors are not calibrated, so the bands are kept broad and results are a guide.

## Screens

- **My spots**: all your spots, the house light summary and room filters
- **Measure session**: the light gauge, countdown and sample counts
- **Spot detail**: a spot's light band and the best plants for it
- **My plants**: your plants, plant identification and spot ranking
- **Settings**: demo mode, clearing data and credits

## Android features used

- **Sensors**: ambient light sensor and accelerometer
- **Explicit intents**: opening Spot detail with a spot ID, and starting Measure session for a result
- **Implicit intents**: camera, share sheet and browser
- **Network**: Pl@ntNet API for plant identification

## Setup

1. Clone the repo and open it in Android Studio.
2. Get a free API key from [my.plantnet.org](https://my.plantnet.org).
3. Add it to `local.properties` in the project root:
`local.properties` is not committed, so your key stays private. The app still runs without a key, but plant identification will be turned off.
4. Run the app on a phone or emulator.

## Testing on the emulator

- **Light**: Extended controls > Virtual sensors > Light
- **Movement**: Extended controls > Virtual sensors, then move or rotate the device
- **Offline**: turn on airplane mode before identifying a plant
