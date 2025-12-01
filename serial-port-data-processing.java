// LIBRARIES
// import minim - audio synthesis library
import ddf.minim.*;
import ddf.minim.ugens.*;
// import processing library for serial communication with the board
import processing.serial.*;

// SOUND OBJECTS
Minim minim;
AudioOutput out;
// sine wave generator (oscillator)
Oscil wave;

// SERIAL OBJECTS
Serial myPort;

// VARIABLES
// potentiometer reading
float potValue = 0;
// button state reading
int buttonState = 0;
// stores previous button state for testing
int lastButtonState = 0;

// Visual variables - circle color
float r = 255;
float g = 255;
float b = 255;

void setup() {
// created fullscreen window
  fullScreen(P3D);
  // no outline of shapes
  noStroke();
  //window default color - will be overlayered
  fill(204);

  // Sound initialization (Minim)
  minim = new Minim(this);
  out = minim.getLineOut();

  // Create a Sine wave at 200Hz, 0.5 amplitude
  wave = new Oscil( 200, 0.5f, Waves.SINE );
  // Connect the wave to the speakers output
  wave.patch( out );

  // Serial connection
  // Connected port COMs for debugging
  printArray(Serial.list());

  // prevents crash if no port is found
  try {
    // list index [..] should match the Teensy port
    String portName = Serial.list()[0];
    myPort = new Serial(this, portName, 9600);
    // reads deta when sees a new line
    myPort.bufferUntil('\n');
  } catch (Exception e) {
    println("ERROR: Could not open Serial port.");
  }
}

void draw() {
//clears screen with black background
  background(0);

  // OBJECT MAPPING
  // Map potentiometer (0-1023) to circle diameter (50-500)
  float diameter = map(potValue, 0, 1023, 50, 500);

  // Map potentiometer (0-1023) to sound volume (0.0 - 1.0)
  float volume = map(potValue, 0, 1023, 0.0, 1.0);

  // Update Sound Amplitude
  wave.setAmplitude(volume);

  // BUTTON LOGIC
  // If button pressed (changes from 0 to 1 one time per press)
  if (buttonState == 1 && lastButtonState == 0) {
      // change color - choosing randomly a value for red, green & blue between 0 - 255
      r = random(255);
      g = random(255);
      b = random(255);

      // change frequency - choosing a value between 100 - 440Hz
      float freq = random(100, 440);
      wave.setFrequency(freq);
  }
  //saves current button state for next loop comparison
  lastButtonState = buttonState;

  // DRAWING - creates a colored circle
  // circle color - based on the random values of RGB
  fill(r, g, b);
  // draws the circle at the center of the window. diameter width & height are based on the mapping of potValue we did earlier
  ellipse(width/2, height/2, diameter, diameter);
}

// Read Teensy data
void serialEvent(Serial myPort) {
  try {
  // reads incoming data until new line character
    String inString = myPort.readStringUntil('\n');
    // print for debugging
    println(inString);
    // removes whitespace from start and end
    if (inString != null) {
      inString = trim(inString);
    // splits incoming signal at ","
      String[] sensors = split(inString, ',');

    // safety check for reception of 2 pieces of data
      if (sensors.length >= 2) {
        buttonState = int(sensors[0]);
        potValue = float(sensors[1]);
      } else {        potValue = float(inString);
         println("bad data: " + inString);
      }
    }
  } catch (Exception e) {
    // cathes errors to prevent crashing
    println("Error data: " + e.toString());
  }
}