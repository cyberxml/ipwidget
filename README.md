
## Install

Download the apk from the Releases

`adb install org.cyberxml.ipwidget.<tag>.apk`

## Configure

Unlike a standard app, widget install slightly different.

- At a location where you would like the widget to display ...
- Press and hold
- A select menu will appear on the bottom of the screen for "Wallpaper and style", "Widgets", and "Settings"
- Choose "Widgets"
- Scroll through the list of widgets to find and select "ipwidget"
- Tap the 2x1 panel
- Tap "Add"
- The selection menu closes and the widget opens on the screen
- Move the widget location as desired

## Usage

The widget display will adjust slightly based on the number of network interfaces

- WiFi Only: Displays local IPv4 and (if available) the Public IPv4 addresses
- Ethernet Only: Displays the local IPv4 and (if available) the Public IPv4 addresses
- Both Wifi and Ethernet: Display only the local IPv4 addresses

You can refresh the widget by tapping either on the `Refresh` button or the main panel where the IP addresses are displayed

You can open a detailed network page by tapping on the title of the widget `IP Widget`

## Screenshots

![ipwidget display](img/ipwidget.png)
![ipdashboard display](img/ipdashboard.png)

## Notes

The MAC addresses aren't currently displayed for the network interfaces. TBD
