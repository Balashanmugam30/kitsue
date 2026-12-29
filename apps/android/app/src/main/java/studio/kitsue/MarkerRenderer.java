package studio.kitsue;

import static android.opengl.GLES20.*;

import android.opengl.GLES11Ext;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;
import android.os.SystemClock;
import com.google.ar.core.Anchor;
import com.google.ar.core.AugmentedImage;
import com.google.ar.core.Camera;
import com.google.ar.core.Coordinates2d;
import com.google.ar.core.Frame;
import com.google.ar.core.Pose;
import com.google.ar.core.Session;
import com.google.ar.core.TrackingState;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

/** Camera texture and one local, marker-relative placement zone. GL thread only. */
final class MarkerRenderer implements GLSurfaceView.Renderer {

  interface Listener {
    void state(String hint, int frames);
    void unavailable();
  }

  private static final int OES = GLES11Ext.GL_TEXTURE_EXTERNAL_OES;
  private static final String SCREEN =
    "attribute vec2 position; attribute vec2 uv; varying vec2 sampleUV;" +
    "void main(){ sampleUV=uv; gl_Position=vec4(position,0.,1.); }";
  private static final String LIVE =
    "#extension GL_OES_EGL_image_external : require\nprecision mediump float;" +
    "uniform samplerExternalOES feed; varying vec2 sampleUV;" +
    "void main(){gl_FragColor=texture2D(feed,sampleUV);}";
  private static final String GEOMETRY =
    "attribute vec3 point; uniform mat4 mvp; void main(){gl_Position=mvp*vec4(point,1.);}";
  private static final String INK =
    "precision mediump float; uniform vec4 colour; void main(){gl_FragColor=colour;}";

  private static FloatBuffer floats(float... values) {
    FloatBuffer buffer = ByteBuffer.allocateDirect(values.length * 4)
      .order(ByteOrder.nativeOrder())
      .asFloatBuffer();
    buffer.put(values).rewind();
    return buffer;
  }

  private static int shader(int type, String text) {
    int id = glCreateShader(type);
    glShaderSource(id, text);
    glCompileShader(id);
    int[] status = new int[1];
    glGetShaderiv(id, GL_COMPILE_STATUS, status, 0);
    if (status[0] == GL_FALSE) throw new IllegalStateException(
      "Shader unavailable"
    );
    return id;
  }

  private static int link(String vertex, String fragment) {
    int program = glCreateProgram();
    int vs = shader(GL_VERTEX_SHADER, vertex);
    int fs = shader(GL_FRAGMENT_SHADER, fragment);
    glAttachShader(program, vs);
    glAttachShader(program, fs);
    glLinkProgram(program);
    glDeleteShader(vs);
    glDeleteShader(fs);
    int[] status = new int[1];
    glGetProgramiv(program, GL_LINK_STATUS, status, 0);
    if (status[0] == GL_FALSE) throw new IllegalStateException(
      "Renderer unavailable"
    );
    return program;
  }

  private final Session session;
  private final Listener listener;
  private final GLSurfaceView surface;
  private final float[] quad = { -1, -1, 1, -1, -1, 1, 1, 1 };
  private final float[] uv = new float[8];
  private final FloatBuffer screen = floats(quad);
  private final FloatBuffer texture = floats(new float[8]);
  // x runs right and z down along the paper. The mark is 120 mm wide.
  private final FloatBuffer zone = floats(
    .070f,
    0,
    -.034f,
    .147f,
    0,
    -.034f,
    .070f,
    0,
    .034f,
    .147f,
    0,
    .034f,
    .070f,
    0,
    -.034f,
    .147f,
    0,
    -.034f,
    .147f,
    0,
    .034f,
    .070f,
    0,
    .034f,
    .070f,
    0,
    0,
    .084f,
    0,
    -.010f,
    .084f,
    0,
    .010f
  );
  private final float[] projection = new float[16],
    view = new float[16],
    model = new float[16],
    pv = new float[16],
    mvp = new float[16];
  private int feed, background, overlay, position, coords, point, transform, colour;
  private int width,
    height,
    rotation = -1;
  private boolean failed;
  private final VisualRule.Run run = new VisualRule.Run();
  private Anchor anchor;
  private AugmentedImage marker;
  private final VisualRule.Freshness stream = new VisualRule.Freshness();
  private long lastPublished;
  private String lastHint;

  MarkerRenderer(Session session, GLSurfaceView surface, Listener listener) {
    this.session = session;
    this.surface = surface;
    this.listener = listener;
  }

  @Override
  public void onSurfaceCreated(GL10 unused, EGLConfig config) {
    try {
      glClearColor(.09f, .13f, .14f, 1);
      int[] names = new int[1];
      glGenTextures(1, names, 0);
      feed = names[0];
      glBindTexture(OES, feed);
      glTexParameteri(OES, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
      glTexParameteri(OES, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);
      glTexParameteri(OES, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
      glTexParameteri(OES, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
      session.setCameraTextureName(feed);
      background = link(SCREEN, LIVE);
      position = glGetAttribLocation(background, "position");
      coords = glGetAttribLocation(background, "uv");
      glUseProgram(background);
      glUniform1i(glGetUniformLocation(background, "feed"), 0);
      overlay = link(GEOMETRY, INK);
      point = glGetAttribLocation(overlay, "point");
      transform = glGetUniformLocation(overlay, "mvp");
      colour = glGetUniformLocation(overlay, "colour");
      rotation = -1;
    } catch (RuntimeException | LinkageError error) {
      fail();
    }
  }

  @Override
  public void onSurfaceChanged(GL10 unused, int width, int height) {
    this.width = width;
    this.height = height;
    rotation = -1;
    glViewport(0, 0, width, height);
  }

  @Override
  public void onDrawFrame(GL10 unused) {
    glClear(GL_COLOR_BUFFER_BIT);
    if (
      failed || width == 0 || height == 0 || surface.getDisplay() == null
    ) return;
    try {
      int displayRotation = surface.getDisplay().getRotation();
      boolean changed = rotation != displayRotation;
      if (changed) {
        lost("Display changed. Reacquiring the print.");
        rotation = displayRotation;
        session.setDisplayGeometry(rotation, width, height);
      }
      Frame frame = session.update();
      if (
        !stream.current(frame.getTimestamp(), SystemClock.elapsedRealtime())
      ) {
        lost("No fresh camera frame. Hold still or restart AR.");
        return;
      }
      if (changed || frame.hasDisplayGeometryChanged()) {
        frame.transformCoordinates2d(
          Coordinates2d.OPENGL_NORMALIZED_DEVICE_COORDINATES,
          quad,
          Coordinates2d.TEXTURE_NORMALIZED,
          uv
        );
        texture.rewind();
        texture.put(uv).rewind();
      }
      glUseProgram(background);
      glActiveTexture(GL_TEXTURE0);
      glBindTexture(OES, feed);
      glVertexAttribPointer(position, 2, GL_FLOAT, false, 0, screen);
      glVertexAttribPointer(coords, 2, GL_FLOAT, false, 0, texture);
      glEnableVertexAttribArray(position);
      glEnableVertexAttribArray(coords);
      glDrawArrays(GL_TRIANGLE_STRIP, 0, 4);
      glDisableVertexAttribArray(position);
      glDisableVertexAttribArray(coords);
      track(frame);
      if (glGetError() != GL_NO_ERROR) fail();
    } catch (Exception | LinkageError unavailable) {
      fail();
    }
  }

  private void track(Frame frame) {
    Camera camera = frame.getCamera();
    if (camera.getTrackingState() != TrackingState.TRACKING) {
      lost(
        switch (camera.getTrackingFailureReason()) {
          case INSUFFICIENT_LIGHT -> "Increase diffuse light. Avoid glare.";
          case EXCESSIVE_MOTION -> "Move more slowly and steady the camera.";
          case INSUFFICIENT_FEATURES -> "Include a textured surface around the marker.";
          case CAMERA_UNAVAILABLE -> "Camera unavailable. Close other camera apps.";
          default -> "Finding camera pose. Move slowly across the desk.";
        }
      );
      return;
    }
    for (AugmentedImage image : frame.getUpdatedTrackables(
      AugmentedImage.class
    )) {
      if (VisualRule.MARKER.equals(image.getName())) marker = image;
    }
    if (
      marker == null ||
      marker.getTrackingState() != TrackingState.TRACKING ||
      marker.getTrackingMethod() != AugmentedImage.TrackingMethod.FULL_TRACKING
    ) {
      lost(
        marker == null
          ? "Fill half the view with the flat tray print."
          : "Reference lost. Show the entire print again."
      );
      return;
    }
    Pose centre = marker.getCenterPose();
    if (anchor == null) anchor = marker.createAnchor(centre);
    if (anchor.getTrackingState() != TrackingState.TRACKING) {
      lost("Anchor unavailable. Rescan the stationary print.");
      return;
    }
    Pose anchored = anchor.getPose();
    Pose delta = anchored.inverse().compose(centre);
    if (
      Math.abs(delta.tx()) > .018f ||
      Math.abs(delta.ty()) > .018f ||
      Math.abs(delta.tz()) > .018f ||
      Math.abs(delta.qw()) < .995f
    ) {
      lost("Reference shifted. Hold the print still and rescan.");
      return;
    }
    int frames = run.observe(frame.getTimestamp(), true);
    if (frames < 5) {
      publish("Hold the camera steady.", frames);
      return;
    }
    camera.getProjectionMatrix(projection, 0, .02f, 5f);
    camera.getViewMatrix(view, 0);
    anchored.toMatrix(model, 0);
    Matrix.multiplyMM(pv, 0, projection, 0, view, 0);
    Matrix.multiplyMM(mvp, 0, pv, 0, model, 0);
    glUseProgram(overlay);
    glUniformMatrix4fv(transform, 1, false, mvp, 0);
    glVertexAttribPointer(point, 3, GL_FLOAT, false, 0, zone);
    glEnableVertexAttribArray(point);
    glEnable(GL_BLEND);
    glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
    glUniform4f(colour, .90f, .29f, .27f, .42f);
    glDrawArrays(GL_TRIANGLE_STRIP, 0, 4);
    glUniform4f(colour, 1, 1, 1, 1);
    glLineWidth(2);
    glDrawArrays(GL_LINE_LOOP, 4, 4);
    glDrawArrays(GL_TRIANGLES, 8, 3);
    glDisable(GL_BLEND);
    glDisableVertexAttribArray(point);
    if (stream.advanced) publish(
      "Reference visible. Align the loose board with the zone, USB toward the triangle.",
      frames
    );
  }

  private void lost(String hint) {
    if (anchor != null) anchor.detach();
    anchor = null;
    run.observe(0, false);
    publish(hint, 0);
  }

  private void publish(String hint, int frames) {
    long now = SystemClock.elapsedRealtime();
    if (!hint.equals(lastHint) || now - lastPublished >= 180) {
      lastPublished = now;
      lastHint = hint;
      listener.state(hint, frames);
    }
  }

  private void fail() {
    if (!failed) listener.unavailable();
    failed = true;
  }
}
