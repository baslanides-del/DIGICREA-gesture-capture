int potOldValue = -1;
int oldButton = -1;

void setup() {
  // Init
  Serial.begin(9600);
  // pin mode for button
  pinMode(0, INPUT);
}

void loop()
  // read button state
  int buttonState = digitalRead(0);

  // read the potentiometer value
  int potValue = analogRead(A0);

  // check if any changes of values happened and filter changes smaller than 10
  if (abs(potValue - potOldValue) > 10 || oldButton != buttonState) {
    // print values via serial port
    Serial.printf("%d,%d\n", buttonState, potValue);
    // MIDI below
    // check if potentiometer has changed
    if (potValue != potOldValue) {
      // map range of 1024 to 128
      int midiValue = map(potValue, 0, 1023, 0, 127);
      // send controller via MIDI
      usbMIDI.sendControlChange(0, midiValue, 0);
    }
    // check if button state is changed
    if (buttonState != oldButton) {
      // if changed send maximum midi controller value
      int midiValue = (buttonState == 1) ? 127 : 0;
      usbMIDI.sendControlChange(1, midiValue, 0);
    }
    // updated global values store
    potOldValue = potValue;
    oldButton = buttonState;
  }
  // filter send messages to avoid conflicts (from the Internet (:)
  while (usbMIDI.read()) {}
  // a bit smaller gate for more alive feeling
  delay(10);
}