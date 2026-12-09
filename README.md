# EPG View: a TV schedule grid for Android

[![JitPack](https://jitpack.io/v/PerfsolTech/EPGView.svg)](https://jitpack.io/#PerfsolTech/EPGView)

![EPG View](https://github.com/PerfsolTech/EPGView/blob/main/epg_image.png?raw=true)

An Android view that draws a TV programme guide (EPG): channel logos on the left, a time
header on top, and one row of shows per channel. It works with a D-pad (Android TV) and
with touch or a mouse.

## What it does

- Draws the grid for one day window (see [Time window](#time-window)).
- Highlights the show on air now and draws a "now" line; both update every minute.
- Moves the selection with the D-pad and reports selections and clicks to your code.
- Optional extra rows under the channels ("dummy items"), for example "Load more".

The view draws only the grid. Show details, buttons and anything else on the screen are
your own views (see [Showing details of the selected show](#showing-details-of-the-selected-show)).

## Installation

The library is published on [JitPack](https://jitpack.io/#PerfsolTech/EPGView).

In `settings.gradle`:

```gradle
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven { url "https://jitpack.io" }
    }
}
```

In your module's `build.gradle` (replace `TAG` with the version shown on the badge above):

```gradle
dependencies {
    implementation "com.github.PerfsolTech:EPGView:TAG"
    // Show times are Joda-Time DateTime values, so your code needs Joda-Time too.
    implementation "joda-time:joda-time:2.10.14"
}
```

## Usage

### 1. Add the view to a layout

```xml
<com.volkov.epgrecycler.EPGRecyclerView
    android:id="@+id/epg_view"
    android:layout_width="match_parent"
    android:layout_height="300dp" />
```

### 2. Fill it with data

Call the setters and set the listener **before** `initView`: `initView` builds the time
header and selects the first show straight away.

```kotlin
import com.volkov.EPGConfig
import com.volkov.epgrecycler.EPGRecyclerView
import com.volkov.epgrecycler.models.epg.ChannelModel
import com.volkov.epgrecycler.models.epg.ShowModel
import org.joda.time.DateTime

val epg = findViewById<EPGRecyclerView>(R.id.epg_view)

// Optional styling, see "Configuration" below.
EPGConfig.rowHeight = 50

epg.setStartHour(6)   // the grid starts today at 06:00
epg.setEndHour(6)     // and ends tomorrow at 06:00

epg.listener = object : EPGRecyclerView.OnEventListener {
    override fun onShowSelected(channelId: String, showId: String) {
        // The selection moved (D-pad or touch).
    }

    override fun onShowClick(channelId: String, showId: String) {
        // OK / Enter on the D-pad, or a tap.
    }

    override fun onShowExit() {
        // D-pad Up on the first channel: move focus to your own views above the grid.
    }
}

val now = DateTime.now()
epg.initView(
    channels = listOf(
        ChannelModel(
            id = "news",
            name = "News 24",
            logo = "https://example.com/logos/news.png", // or null
            shows = listOf(
                ShowModel(
                    id = "morning",
                    channelId = "news",
                    name = "Morning news",
                    showPreviewImage = null, // image URL, shown for the live show if enabled
                    startDate = now.minusMinutes(20),
                    endDate = now.plusMinutes(40),
                ),
                ShowModel(
                    id = "weather",
                    channelId = "news",
                    name = "Weather",
                    showPreviewImage = null,
                    startDate = now.plusMinutes(40),
                    endDate = now.plusMinutes(55),
                ),
            ),
        ),
    ),
)
```

All ids are strings. Shows in a channel must be in time order and should not overlap.
`initView` also takes `dummyItems` (extra rows, see below) and `initChannel` (the id of the
channel to select first; the first channel by default).

The `app` module of this repository is a runnable sample with mock data.

### Time window

The grid shows one window from `startHour` (0..23) on the chosen day to `endHour` (0..23) on
the next day. With the defaults (0 and 0) that is a full day from midnight to midnight.
Values outside 0..23 are ignored.

```kotlin
import org.joda.time.DateTimeZone

epg.setDayShift(1) // 0 = today (default), up to 6 days ahead
epg.setTimeZone(DateTimeZone.forID("Europe/Warsaw")) // default: the device's zone
```

To show another day, call `setDayShift` and then `initView` again with that day's shows.

### Showing details of the selected show

Put your own views (title, description, buttons) above the grid in your layout, and update
them from `onShowSelected`:

```kotlin
override fun onShowSelected(channelId: String, showId: String) {
    val show = channels.first { it.id == channelId }.shows.first { it.id == showId }
    titleView.text = show.name
}
```

When the user presses Up on the first channel, `onShowExit` is called: request focus on one
of your views there.

### Other calls

| Call | What it does |
| --- | --- |
| `selectShow(channelId, showId)` | Selects a show and scrolls to it. |
| `scrollToNow()` | Scrolls the grid to the current time. |
| `updateTimeIndicator()` | Redraws the "now" line and the live highlight right away. |

### Extra rows (dummy items)

```kotlin
import com.volkov.epgrecycler.models.epg.DummyModel

epg.initView(
    channels = channels,
    dummyItems = listOf(DummyModel("Load more") { loadMore() }),
)
```

They appear under the last channel. D-pad Down moves into them; OK calls their `onClick`.

## Configuration

`EPGConfig` is one global object: set it before `initView`, and every EPG view in the app
uses the same values. Sizes are in dp.

| Setting | Default | Meaning |
| --- | --- | --- |
| `rowHeight` | 40 | Height of a channel row. |
| `rowLogoHeight` | 40 | Height of a channel logo. |
| `marginTop` | 0 | Space above each row. |
| `marginEnd` | 0 | Space after each show. |
| `marginVerticalChannelLogo`, `marginHorizontalChannelLogo` | 0 | Space around logos. |
| `timeHeaderBackground` | dark blue | Colour resource of the time header. |
| `timeHeaderColor` | white | Colour resource of the time labels. |
| `channelLogoBackground` | dark blue | Colour resource behind the logo column. |
| `channelLogoBackgroundDrawable` | none | Drawable behind each logo. |
| `channelDummyBackgroundDrawable` | none | Drawable behind each extra row. |
| `showBackgroundDrawable` | grey / red | Drawable of a show cell (see below). |
| `showBackgroundColorStateList` | none | Tint for the show cell background. |
| `showTimeLine` | true | Draw the "now" line. |
| `displayPreviewForLiveShow` | false | Show `showPreviewImage` in the live show's cell. |
| `isProgressVisible` | false | Progress bar under the live show's preview. |
| `transform`, `logoTransform` | none | Glide transformations for previews and logos (needs Glide in your app). |
| `focusDelay` | 0 | Delay in ms before a newly selected show is highlighted. |

A show cell's background is a state list: `state_selected` is the show under the cursor,
`state_activated` is the show on air now. Your own drawable should handle both, like the
default [`show_background.xml`](epg-recycler/src/main/res/drawable/show_background.xml).
