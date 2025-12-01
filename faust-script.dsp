import("stdfaust.lib");

// smooth input of midi controller no. 0
f = hslider("freq[midi:ctrl 0]", 440, 50, 2000, 0.01) : si.smoo;
// input of midi controller no. 1 (gate: on/off)
g = hslider("gate[midi:ctrl 1]", 0, 0, 127, 1);

process = os.sawtooth(f) * g * 0.9;