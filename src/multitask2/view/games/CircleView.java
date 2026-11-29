package multitask2.view.games;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.Objects;

import multitask2.model.games.Circle;

public final class CircleView implements GameView {

  private static final Color RING_COLOR = new Color(90, 200, 220);

  private static final Color MISSILE_COLOR = new Color(230, 90, 90);

  private final String touch = "A | E";

  private final Circle circle;

  public CircleView(Circle circle) {
    Objects.requireNonNull(circle);
    this.circle = circle;
    super();
  }

  @Override
  public void render(Graphics2D graphics, Rectangle area) {
    GameView.checkInput(graphics, circle, area);
    double scaleX = area.width / Circle.WIDTH;
    double scaleY = area.height / Circle.HEIGHT;
    double scale = Math.min(scaleX, scaleY);
    int centerX = area.x + area.width / 2;
    int centerY = area.y + area.height / 2;
    drawRing(graphics, centerX, centerY, scale);
    drawMissiles(graphics, centerX, centerY, scale);
    drawTouch(graphics, area);
  }

  private void drawTouch(Graphics2D graphics, Rectangle area) {
    var oldColor = graphics.getColor();
    graphics.setColor(new Color(50, 150, 255));
    graphics.drawString(touch, area.x + 6, area.y + 6 + graphics.getFontMetrics().getAscent());
    graphics.setColor(oldColor);
  }

  private void drawRing(Graphics2D graphics, int centerX, int centerY, double scale) {
    int radius = (int) (Circle.RING_RADIUS * scale);
    int diameter = 2 * radius;
    double gap = circle.gapAngle();
    int startDeg = (int) Math.toDegrees(circle.ringAngle() + gap / 2.0);
    int extentDeg = (int) Math.toDegrees(2.0 * Math.PI - gap);
    var oldColor = graphics.getColor();
    var oldStroke = graphics.getStroke();
    graphics.setColor(RING_COLOR);
    graphics.setStroke(new BasicStroke(Math.max(2f, (float) (2.0 * scale))));
    graphics.drawArc(centerX - radius, centerY - radius, diameter, diameter, -startDeg, -extentDeg);
    graphics.setStroke(oldStroke);
    graphics.setColor(oldColor);
  }

  private void drawMissiles(Graphics2D graphics, int centerX, int centerY, double scale) {
    int diameter = Math.max(4, (int) (2 * Circle.MISSILE_RADIUS * scale));
    var oldColor = graphics.getColor();
    graphics.setColor(MISSILE_COLOR);
    for (var m : circle.missiles()) {
      int mx = centerX + (int) ((m.x() - Circle.CENTER_X) * scale);
      int my = centerY + (int) ((m.y() - Circle.CENTER_Y) * scale);
      graphics.fillOval(mx - diameter / 2, my - diameter / 2, diameter, diameter);
    }
    graphics.setColor(oldColor);
  }
}
