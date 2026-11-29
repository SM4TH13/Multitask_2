package multitask2.model.games;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Random;

import com.github.forax.zen.KeyboardEvent.Key;

import multitask2.controller.Input;
import multitask2.model.Game;

public final class Circle implements Game {

  public static final double WIDTH = 100;

  public static final double HEIGHT = 100;

  public static final double CENTER_X = WIDTH / 2;

  public static final double CENTER_Y = HEIGHT / 2;

  public static final double RING_RADIUS = 15;

  public static final double MISSILE_RADIUS = 3;

  private static final double BASE_MISSILE_SPEED = 30;

  private static final double WAITING_INTERVAL = 3.0;

  private static final double BASE_SPAWN_INTERVAL = WAITING_INTERVAL + 3.0;
  
  private static final double BASE_GAP_ANGLE = Math.toRadians(60);

  private static final double RING_ROTATION_SPEED = 3.0;

  public record Missile(double x, double y, double waitTime) {

    private boolean launching() {
      return waitTime <= 0;
    }

    private Missile moveTowardsCenter(double step) {
      double dx = CENTER_X - x;
      double dy = CENTER_Y - y;
      double dist = Math.hypot(dx, dy);
      if (dist <= step || dist == 0) {
        return new Missile(CENTER_X, CENTER_Y, 0);
      }
      double ratio = step / dist;
      return new Missile(x + dx * ratio, y + dy * ratio, 0);
    }

    private Missile waiting(double dt) {
      return new Missile(x, y, Math.max(0, waitTime - dt));
    }
  }

  private final List<Missile> missiles;

  private final Random random;

  private double spawnTimer;

  private double ringAngle;

  private double currentGapAngle;

  public Circle() {
    missiles = new ArrayList<>();
    random = new Random();
    spawnTimer = 1;
    ringAngle = 0;
    currentGapAngle = BASE_GAP_ANGLE;
    super();
  }

  @Override
  public boolean update(double dt, Input input, double difficulty) {
    Game.checkInput(dt, input, difficulty);
    currentGapAngle = Math.max(Math.toRadians(25), BASE_GAP_ANGLE - (difficulty - 1) * 0.03);
    updateRingAngle(dt, input);
    spawnMissiles(dt, difficulty);
    moveMissiles(dt, difficulty);
    return checkCollision();
  }

  private void updateRingAngle(double dt, Input input) {
    Objects.requireNonNull(input);
    double dir = 0;
    if (input.isKeyDown(Key.A)) {
      dir -= 1;
    }
    if (input.isKeyDown(Key.E)) {
      dir += 1;
    }
    ringAngle = normalizeAngle(ringAngle + dir * RING_ROTATION_SPEED * dt);
  }

  private static double normalizeAngle(double angle) {
    double res = (angle + Math.PI) % (2 * Math.PI);
    if (res < 0) {
      res += 2 * Math.PI;
    }
    return res - Math.PI;
  }

  private void spawnMissiles(double dt, double difficulty) {
    var spawnInterval = Math.max(0.45, BASE_SPAWN_INTERVAL - difficulty * 0.15);
    spawnTimer -= dt;
    if (spawnTimer < 0) {
      missiles.add(randomBorderMissile());
      spawnTimer = spawnInterval;
    } 
  }

  private Missile randomBorderMissile() {
    return switch (random.nextInt(4)) {
      case 0 -> new Missile(random.nextDouble() * WIDTH, 0, WAITING_INTERVAL);
      case 1 -> new Missile(random.nextDouble() * WIDTH, HEIGHT, WAITING_INTERVAL);
      case 2 -> new Missile(0, random.nextDouble() * HEIGHT, WAITING_INTERVAL);
      default -> new Missile(WIDTH, random.nextDouble() * HEIGHT, WAITING_INTERVAL);
    };
  }

  private void moveMissiles(double dt, double difficulty) {
    double step = (BASE_MISSILE_SPEED + difficulty * 4) * dt;
    missiles.replaceAll(m -> m.launching() ? m.moveTowardsCenter(step) : m.waiting(dt));
  }

  private boolean hitsRingWall(Missile m, double gapHalfAngle) {
    double dist = Math.hypot(m.x() - CENTER_X, m.y() - CENTER_Y);
    if (dist > RING_RADIUS + MISSILE_RADIUS || dist < RING_RADIUS - MISSILE_RADIUS) {
      return false;
    }
    double missileAngle = Math.atan2(m.y() - CENTER_Y, m.x() - CENTER_X);
    double delta = Math.abs(normalizeAngle(missileAngle - ringAngle));
    return delta > gapHalfAngle;
  }

  private boolean checkCollision() {
    double gapHalfAngle = currentGapAngle / 2.0;
    var iterator = missiles.iterator();
    while (iterator.hasNext()) {
      var m = iterator.next();
      if (hitsRingWall(m, gapHalfAngle)) {
        return false;
      }
      double dist = Math.hypot(m.x() - CENTER_X, m.y() - CENTER_Y);
      if (dist < RING_RADIUS - MISSILE_RADIUS) {
        iterator.remove();
      }
    }
    return true;
  }

  public double ringAngle() {
    return ringAngle;
  }

  public double gapAngle() {
    return currentGapAngle;
  }

  public List<Missile> missiles() {
    return Collections.unmodifiableList(missiles);
  }
}
