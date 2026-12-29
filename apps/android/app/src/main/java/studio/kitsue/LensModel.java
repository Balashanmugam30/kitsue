package studio.kitsue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.HashSet;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Fixed convolutional centre-crop classifier. A worker owns the model and all scratch storage.
 * Each signed weight maps one input into one output. Activations and biases remain float.
 */
final class LensModel {

  static final int SIZE = 24;
  private static final int MAX_BYTES = 700_000;
  private static final String EXPECTED =
    "0972671b50091d485f28238d62df5a4bcb5dda03f8d5e7282056605ae289b66e";
  final String[] labels;
  final String version;
  final float threshold;
  final float[] pixels;
  final boolean rgb;
  final float[] scores;
  private final float[] hidden;
  private final Layer first, second, third, output;
  private final float[] one, two;
  private static final String RGB_DIGEST =
    "65082ce948734ecc074b9f9902ff6f6e5af9d89b2a472aa504d21ec619c7f7bb";

  static LensModel load(InputStream src) throws IOException, JSONException {
    return read(src, false);
  }

  static LensModel color(InputStream src) throws IOException, JSONException {
    return read(src, true);
  }

  private static LensModel read(InputStream src, boolean rgb)
    throws IOException, JSONException
  {
    ByteArrayOutputStream buffer = new ByteArrayOutputStream();
    byte[] bytes = new byte[8192];
    int n;
    while ((n = src.read(bytes)) > 0) {
      if (buffer.size() + n > MAX_BYTES) throw new IOException(
        "Model too large"
      );
      buffer.write(bytes, 0, n);
    }
    bytes = buffer.toByteArray();
    try {
      StringBuilder hex = new StringBuilder();
      for (byte value : MessageDigest.getInstance("SHA-256").digest(bytes))
        hex.append(Integer.toHexString(256 + (value & 255)), 1, 3);
      if (
        !(rgb ? RGB_DIGEST : EXPECTED).contentEquals(hex)
      ) throw new IOException("Model integrity check failed");
    } catch (GeneralSecurityException failure) {
      throw new IOException("Cannot check model", failure);
    }
    return new LensModel(
      new JSONObject(new String(bytes, StandardCharsets.UTF_8)),
      rgb
    );
  }

  LensModel(JSONObject data) throws JSONException {
    this(data, false);
  }

  private LensModel(JSONObject data, boolean color) throws JSONException {
    rgb = color;
    version = data.getString("version");
    int width = rgb ? 256 : data.getInt("hidden");
    threshold = (float) data.getDouble("threshold");
    JSONArray names = data.getJSONArray("labels");
    JSONArray layers = data.getJSONArray("layers");
    if (
      !version.matches("[a-zA-Z0-9_.-]{1,32}") ||
      (rgb
        ? !version.equals("rgb-1") || names.length() != 8
        : !data.getBoolean("experimental") ||
          width != 192 ||
          data.getInt("size") != SIZE) ||
      layers.length() != 4 ||
      names.length() < 2 ||
      names.length() > 10 ||
      !(threshold >= .5f && threshold <= 1)
    ) throw new JSONException("Unsupported model");
    labels = new String[names.length()];
    HashSet<String> seen = new HashSet<>();
    for (int i = 0; i < labels.length; i++) {
      String label = names.getString(i);
      if (
        !label.matches("[a-zA-Z0-9][a-zA-Z0-9 _+-]{0,39}") || !seen.add(label)
      ) throw new JSONException("Unsupported class");
      labels[i] = label;
    }
    hidden = new float[width];
    scores = new float[labels.length];
    pixels = new float[rgb ? 3072 : SIZE * SIZE];
    one = new float[rgb ? 24 * 15 * 15 : 12 * 11 * 11];
    two = new float[rgb ? 40 * 6 * 6 : 24 * 4 * 4];
    first = new Layer(layers.getJSONObject(0), rgb ? 27 : 9, rgb ? 24 : 12);
    second = new Layer(layers.getJSONObject(1), rgb ? 216 : 108, rgb ? 40 : 24);
    third = new Layer(layers.getJSONObject(2), rgb ? 360 : 216, rgb ? 64 : 48);
    output = new Layer(layers.getJSONObject(3), width, labels.length);
  }

  private static final class Layer {

    final byte[] weights;
    final float[] bias;
    final float scale;

    Layer(JSONObject json, int inputs, int outputs) throws JSONException {
      JSONArray w = json.getJSONArray("weights");
      JSONArray b = json.getJSONArray("bias");
      scale = (float) json.getDouble("scale");
      if (
        w.length() != inputs * outputs ||
        b.length() != outputs ||
        !(scale > 0 && scale < 10)
      ) throw new JSONException("Invalid tensor");
      weights = new byte[w.length()];
      bias = new float[outputs];
      for (int i = 0; i < weights.length; i++) {
        double value = w.getDouble(i);
        if (value != (byte) value) throw new JSONException(
          "Invalid int8 weight"
        );
        weights[i] = (byte) value;
      }
      for (int i = 0; i < outputs; i++) {
        bias[i] = (float) b.getDouble(i);
        if (!(Math.abs(bias[i]) < 1000)) throw new JSONException(
          "Invalid bias"
        );
      }
    }

    // Planar CHW, valid 3x3 kernels, fused ReLU and non-overlapping max pooling.
    void convolution(float[] in, int side, float[] dst, int step) {
      int channels = in.length / (side * side),
        edge = (side - 2) / step,
        dest = 0;
      for (int c = 0; c < bias.length; c++) for (int y = 0; y < edge; y++) for (
        int x = 0;
        x < edge;
        x++
      ) {
        float best = 0;
        for (int dy = 0; dy < step; dy++) for (int dx = 0; dx < step; dx++) {
          int wi = c * 9 * channels;
          float sum = 0;
          for (int k = 0; k < channels; k++) {
            int pos = (k * side + y * step + dy) * side + x * step + dx;
            for (int r = 0; r < 3; r++, pos += side) {
              sum += in[pos] * weights[wi++];
              sum += in[pos + 1] * weights[wi++];
              sum += in[pos + 2] * weights[wi++];
            }
          }
          best = Math.max(best, bias[c] + scale * sum);
        }
        dst[dest++] = best;
      }
    }

    void apply(float[] in, float[] out, boolean relu) {
      int index = 0;
      for (int j = 0; j < out.length; j++) {
        float sum = 0;
        for (float v : in) sum += weights[index++] * v;
        float z = bias[j] + scale * sum;
        out[j] = relu ? Math.max(0f, z) : z;
      }
    }
  }

  /** Sensor to upright centre square, with row padding, crop and rear camera rotation. */
  static boolean sample(
    ByteBuffer y,
    int stride,
    int pitch,
    int x0,
    int y0,
    int w,
    int h,
    int rotation,
    float[] dst
  ) {
    boolean color = dst.length == 3072;
    int size = color ? 32 : SIZE;
    int tail = color ? 2 : 0;
    int side = Math.min(w, h);
    if (
      (!color && dst.length != SIZE * SIZE) ||
      (color && pitch != 4) ||
      side < size ||
      side > 16384 ||
      rotation % 90 != 0 ||
      rotation < 0 ||
      rotation >= 360 ||
      x0 < 0 ||
      y0 < 0 ||
      stride <= 0 ||
      pitch <= 0 ||
      pitch > 8 ||
      (long) stride < ((long) x0 + w - 1) * pitch + tail + 1 ||
      ((long) y0 + h - 1) * stride + ((long) x0 + w - 1) * pitch + tail >=
        y.remaining()
    ) throw new IllegalArgumentException("Invalid frame geometry");
    int offset =
      y.position() +
      (x0 + (w - side) / 2) * pitch +
      (y0 + (h - side) / 2) * stride;
    int min = 255,
      max = 0,
      sum = 0;
    for (int j = 0; j < size; j++) {
      int b = ((2 * j + 1) * side) / (2 * size);
      for (int i = 0; i < size; i++) {
        int a = ((2 * i + 1) * side) / (2 * size);
        int sx = switch (rotation) {
          case 90 -> b;
          case 180 -> side - 1 - a;
          case 270 -> side - 1 - b;
          default -> a;
        };
        int sy = switch (rotation) {
          case 90 -> side - 1 - a;
          case 180 -> side - 1 - b;
          case 270 -> a;
          default -> b;
        };
        int index = offset + sy * stride + sx * pitch;
        int v = y.get(index) & 255;
        int pixel = j * size + i;
        dst[pixel] = (v - 127.5f) / 127.5f;
        if (color) {
          int green = y.get(index + 1) & 255,
            blue = y.get(index + 2) & 255;
          dst[1024 + pixel] = (green - 127.5f) / 127.5f;
          dst[2048 + pixel] = (blue - 127.5f) / 127.5f;
          v = (77 * v + 150 * green + 29 * blue) >> 8;
        }
        min = Math.min(min, v);
        max = Math.max(max, v);
        sum += v;
      }
    }
    return max - min >= 32 && sum > size * size * 25 && sum < size * size * 235;
  }

  int predict() {
    first.convolution(pixels, rgb ? 32 : 24, one, 2);
    second.convolution(one, rgb ? 15 : 11, two, 2);
    third.convolution(two, rgb ? 6 : 4, hidden, rgb ? 2 : 1);
    output.apply(hidden, scores, false);
    int best = 0;
    for (int i = 1; i < scores.length; i++) if (scores[i] > scores[best]) best =
      i;
    float max = scores[best],
      sum = 0;
    for (int i = 0; i < scores.length; i++) {
      scores[i] = (float) Math.exp(scores[i] - max);
      sum += scores[i];
    }
    for (int i = 0; i < scores.length; i++) scores[i] /= sum;
    return best;
  }

  /** Abstain when the category changes, light is poor or a long frame gap occurs. */
  static final class Filter {

    private String candidate;
    private long previous;
    private int count;

    String update(long timeNs, String label, float score, float threshold) {
      if (
        timeNs <= previous ||
        label == null ||
        label.equalsIgnoreCase("other") ||
        !(score >= threshold && score <= 1)
      ) {
        count = 0;
        candidate = null;
        return null;
      }
      if (!label.equals(candidate) || timeNs - previous > 800_000_000L) count =
        0;
      candidate = label;
      previous = timeNs;
      return ++count >= 4 ? candidate : null;
    }
  }
}
