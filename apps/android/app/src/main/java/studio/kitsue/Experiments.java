package studio.kitsue;

import java.util.Locale;

/** Small bounded ideal models. Inputs are unit labelled in the UI. */
final class Experiments {

  record Lab(
    String title,
    String objective,
    String[] labels,
    int[] min,
    int[] max,
    int[] start
  ) {}

  static final Lab[] labs = {
    logic("Logic gates", "Compare AND, OR and XOR for two bits.", 2),
    logic("Half-adder", "Add two bits without carry in.", 2),
    logic("Full-adder", "Add two bits and a carry in.", 3),
    new Lab(
      "Voltage divider",
      "R2 sets the output share. Ideal unloaded divider.",
      new String[] { "Supply (mV)", "R1 (Ω)", "R2 (Ω)" },
      new int[] { 0, 100, 100 },
      new int[] { 5000, 10000, 10000 },
      new int[] { 3300, 1000, 1000 }
    ),
    new Lab(
      "PWM average",
      "Ideal time average, not a DC source.",
      new String[] { "High (mV)", "Duty (%)" },
      new int[] { 0, 0 },
      new int[] { 5000, 100 },
      new int[] { 3300, 50 }
    ),
    new Lab(
      "Sensor scale",
      "Linear mapping from a 10-bit ADC. No sensor calibration.",
      new String[] { "ADC code", "Full scale (mV)" },
      new int[] { 0, 1 },
      new int[] { 1023, 5000 },
      new int[] { 512, 3300 }
    ),
    new Lab(
      "LED current",
      "Constant forward drop approximation. No part rating inferred.",
      new String[] { "Supply (mV)", "Forward drop (mV)", "Resistance (Ω)" },
      new int[] { 0, 0, 100 },
      new int[] { 5000, 5000, 10000 },
      new int[] { 3300, 1800, 330 }
    ),
  };

  static Lab logic(String t, String why, int n) {
    return new Lab(
      t,
      why,
      n == 2
        ? new String[] { "A", "B" }
        : new String[] { "A", "B", "Carry in" },
      new int[n],
      n == 2 ? new int[] { 1, 1 } : new int[] { 1, 1, 1 },
      new int[n]
    );
  }

  static String solve(int i, int... v) {
    Lab lab = labs[i];
    if (v.length != lab.labels.length) throw new IllegalArgumentException();
    for (int j = 0; j < v.length; j++) if (
      v[j] < lab.min[j] || v[j] > lab.max[j]
    ) throw new IllegalArgumentException();
    int a = v[0],
      b = v[1],
      c = v.length == 3 ? v[2] : 0;
    return switch (i) {
      case 0 -> "AND " + (a & b) + " · OR " + (a | b) + " · XOR " + (a ^ b);
      case 1, 2 -> "Sum " + ((a + b + c) % 2) + " · Carry " + (a + b + c) / 2;
      case 3 -> show("Vin × R2 / (R1 + R2)", (a * (double) c) / (b + c), "mV");
      case 4 -> show("High × duty / 100", (a * b) / 100.0, "mV");
      case 5 -> show("Code × full scale / 1023", (a * b) / 1023.0, "mV");
      default -> show(
        "max(0, Vs − Vf) / R",
        Math.max(a - b, 0) / (double) c,
        "mA"
      );
    };
  }

  static String show(String formula, double answer, String unit) {
    return String.format(Locale.ROOT, "%.2f %s\n%s", answer, unit, formula);
  }
}
