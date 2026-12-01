# Project SOO

## How to run
You can test the FrameWork module however you like.
It's structure should be more or less the same as in the previous labs.

The GUI module has 3 hotspots: `dashboard.DashboardApplication`, `smartmeter.SmartMeter` and `devices.XXXSimulator`.

You can start these in any order (they will connect with each other no matter what),
but to see output on the dashboard you'll need at least the SmartMeter and one or more devices running.

## DashboardApplication
When you run this, you get to a login panel.
Here you can specify a port to connect to on the localhost.
In the future this should probably get an expansion so you can input any IP.

It will try to connect 5 times in 1 second intervals.
If not connected, it'll clear the text field.

After a connection has been made, it should be quite stable.
If the tcp tunnel gets closed, it'll try to reopen it 5 times again, which allows hot swapping the SmartMeter (if you can start a new instance within 5 seconds).

Once connected, the LogManager will subscribe to the local Grabber to register all the logs in its panel.
Similarly, the DashboardManager will also subscribe, but it will immediately discard all events that aren't of the type `"Show"`.

### Show Events
A Show Event has only one field: `"devices"` which contains a list of every device detected on the network by the SmartMeter.
Each device has an `"id"` and a `"panelClass"` field and possibly more fields containing the actual data for that device.

The id is a UUID that allows to distinguish between multiple devices of the same type,
and the panelClass references a child class of `gui.WidgetPanel`.
The Dashboard will give each device their corresponding WidgetPanel,
which is in turn responsible for loading the correct .fxml file, loading the corresponding Controller class in that file and storing the WidgetModel instance in the controller.

This means panelClass fixes the complete MVC structure in place from the smart-device's end itself, all with reflection, so no hardcoding required.

All WidgetModel instances have to implement `applyUpdate()`, which takes in their section of a Show Event and updates the model according to the data in that event.
Because applyUpdate is unique for every smart device model, and the panelClass field determines which model to use,
the fields in the payload can be arbitrary because they get their own interpreter in applyUpdate.

### Solar Panel
For this widget, we expect the device format to contain one more field: `"timeStamps"`
This is a map of some timestamps to the state of the device at that time.
In this case one timeStamp record contains the output of the solar panel at that time and whether or not it was turned on.
The output is put in a graph and the turn on status is used to display the correct "turn on or off" button version.

### WashingMachine
This widget is almost the same as the solar panel, except it puts a minus sign in front of the measured output and calls it consumption.

### Action Events
When the dashboard wants to communicate with any of the smart devices, it sends an action event to the SmartMeter, which will forward it to all devices.
Because every device gets the event, an action event contains an `"id"` field next to the `"action"` field, specifying what devices the action is intended for.

Again, the id marks one specific device, from which the type is known, so the action object can contain arbitrary data to be interpreted by the smart device.

In the case of the solar panel and washing machine, this is just a string saying "turnOn" or "turnOff".

## SmartMeter
This device/process will subscribe to a local grabber instance which collects all the data of the devices in its Inventory, which acts as a small database.

With its grabber subscription, it will look for all events besides Show Events and generate a new Show Event based on the grabbers inventory.

### Grabber, Inventory & Entity
The grabber package was highly modified from the code given by the lab to be more useful than just a second event broker and an empty entity class.

First of all, the Entity class got renamed to SmartMeterState. This represents the state and history of one smart device on the network.
It's different from a Model in that it mainly acts as a database relation and less like a collection of properties to listen to.

The Grabber will only process `"StatusUpdate"` Events and forward all the rest.
This is because the smart devices are expected to send regular information about their status in this form so the SmartMeter can keep an accurate history.

Besides the usual id and panelClass, StatusUpdate Events also need to specify a `"stateClass"` field, which,
like the panelClass field, points to a specific instance of a SmartMeterState.

All SmartMeterStates then implement an `appendStateFromJSON()` function, which can consume a StatusUpdate Event and update its internal view of the device accordingly.

These states also implement `getStateAsJSON()`, which formats the internal state to be used in a Show Event.
This method also allows to filter for only the latest timestamps so you get an up to date but finite view on the history of the device.

### SmartMeter as its own device
TODO: have the SmartMeter inject its own stateAsJSON to get a widget with aggregate information

## The Smart Devices
The `devices` package contains the Simulators for the solar panel and the washing machine.
It also contains an events generator application where you can manually generate Events to test parts of the system.

To go in a bit more detail: both smart devices try to constantly connect to port 1024.
When successful they'll give StatusUpdates every second based on a `getOutput()` function that is a very crude simulation of their expected behavior.

The getOutput will depend also on their (relatively small) internal state.
In this case, when turned off, the output will be 0.
For a consumer like the washing machine, we've put the output as a negative number, but you can always rename this to consumption and make it positive.
Just remember to update this convention in all washing machine related code.

Finally, the simulators also listen to incoming Action Events (and only those), to turn on or off when requested.

## Stopping
You can close the dashboard like any app. For the devices and the smartmeter you can type `stop` in the console of their process to trigger their shutdown procedures.

When shutdown properly, this will not induce errors in the other programs.
When you just kill their processes, it can still happen that an error gets thrown at the other side of a connection.