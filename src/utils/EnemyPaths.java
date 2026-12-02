package utils;

import java.awt.geom.Point2D;

// Percorsi dei nemici di Dangerous Dave Reloaded
public final class EnemyPaths {
    public static final int FIRST_ENEMY_TILE_CODE = 48;
    public static final int ENEMIES_COUNT = 8;

    private static final int SPIDER = 0, BEYBLADE = 1, VIRUS = 2, MATCHSTICK = 3,
            UFO = 4, HAMBURGER = 5, WATERMELON = 6, DISK = 7;

    // Tabelle di spostamenti (dx; dy)
    private static final int[][] SPIDER_STEPS = {
            {5, 3}, {2, 4}, {0, 5}, {-3, 4}, {-4, 4}, {-5, 3}, {-7, 2}, {-6, 2}, {-6, 1}, {-7, 1},
            {-8, -2}, {-5, -3}, {-6, -3}, {-7, -2}, {-7, -3}, {-5, -2}, {-7, -3}, {-6, -3}, {-7, -3}, {-9, -2},
            {-10, 0}, {-9, 1}, {-7, 2}, {-9, 2}, {-8, 3}, {-8, 0}, {-9, 0}, {-9, 1}, {-10, 2}, {-7, 0},
            {-3, -1}, {-2, -4}, {1, -4}, {3, -3}, {3, -1}, {3, -1}, {6, -2}, {8, -2}, {8, -1}, {11, -1},
            {14, -1}, {14, -2}, {15, 0}, {18, 0}, {17, 0}, {17, 1}, {14, 1}, {15, 1}, {10, 2}, {6, 2},
            {6, 2}
    };
    private static final int[][] BEYBLADE_STEPS = {
            {-6, -4}, {-8, -2}, {-11, 0}, {-14, 0}, {-10, 0}, {-11, 0}, {-11, 0}, {-10, 0}, {-9, 1}, {-5, 1},
            {-3, 2}, {-2, 2}, {-2, 4}, {-1, 5}, {0, 6}, {0, 6}, {1, 8}, {5, 6}, {11, 7}, {9, 6},
            {8, 9}, {2, 7}, {6, 5}, {4, 10}, {11, 6}, {15, 2}, {14, -2}, {11, -3}, {9, -8}, {4, -7},
            {1, -7}, {1, -8}, {0, -7}, {0, -7}, {0, -8}, {-1, -7}, {-3, -8}, {-3, -5}, {0, -5}, {-2, -5}
    };
    private static final int[][] VIRUS_STEPS = {
            {-2, 3}, {1, 3}, {-2, 3}, {-4, 3}, {-5, -2}, {-2, -3}, {-5, 0}, {-4, 2}, {-4, 3}, {0, 0},
            {0, 1}, {-3, 5}, {-2, 6}, {-1, 8}, {2, 10}, {8, 10}, {12, 8}, {13, 6}, {10, 6}, {5, 3},
            {4, -1}, {4, -3}, {3, -4}, {2, -6}, {1, -10}, {-3, -11}, {-7, -11}, {0, -8}, {3, -11}, {-4, -7},
            {-6, -5}, {-7, -3}, {-5, 2}, {-2, 3}
    };
    private static final int[][] HAMBURGER_STEPS = {
            {-6, 1}, {-4, 2}, {-4, 3}, {-3, 4}, {-1, 3}, {-4, 3}, {-3, 2}, {-5, 2}, {-2, 3}, {0, 4},
            {4, 2}, {5, 2}, {4, 1}, {3, 3}, {2, 5}, {5, 3}, {4, 2}, {6, 1}, {5, 0}, {5, -1},
            {4, -2}, {2, -3}, {1, -3}, {1, -3}, {3, -3}, {5, -1}, {3, -1}, {3, -2}, {2, -3}, {0, -3},
            {-3, -2}, {-5, -2}, {-7, -1}, {-3, -2}, {-2, -3}, {-1, -3}, {-2, -3}, {-3, -3}, {-4, -2}, {-5, 0}
    };

    private EnemyPaths() {
    }

    // true se il tile code è un nemico
    public static boolean isEnemy(int tileCode) {
        return tileCode >= FIRST_ENEMY_TILE_CODE && tileCode < FIRST_ENEMY_TILE_CODE + ENEMIES_COUNT;
    }

    // Posizione del nemico rispetto al suo punto di partenza (centro del tile), in px del gioco (32 per tile),
    // con t da 0 a 1 lungo il giro. Stessa formula di getMovementEquation(t) nel gioco
    public static Point2D.Double getOffset(int enemy, double t) {
        return switch (enemy) {
            case SPIDER -> catmullRom(SPIDER_STEPS, t);
            case BEYBLADE -> catmullRom(BEYBLADE_STEPS, t, 8);
            case VIRUS -> catmullRom(VIRUS_STEPS, t);
            case MATCHSTICK -> new Point2D.Double(
                    10 * 2 * (t < 0.5 ? t : (1 - t)) * 32,
                    0);
            case UFO -> new Point2D.Double(
                    3 / 2d * Math.sin(2 * Math.PI * t) * 32,
                    6 / 2d * (1 - Math.cos(2 * Math.PI * t)) * 32);
            case HAMBURGER -> catmullRom(HAMBURGER_STEPS, t);
            case WATERMELON -> new Point2D.Double(
                    4 * 2 * (t < 0.5 ? t : (1 - t)) * 32,
                    0.2 / 2 * Math.cos(2 * Math.PI * 6 * t) * 32);
            case DISK -> new Point2D.Double(
                    8 / 2d * (1 - Math.cos(2 * Math.PI * t)) * 32,
                    0);
            default -> new Point2D.Double(0, 0);
        };
    }

    private static Point2D.Double catmullRom(int[][] steps, double t) {
        return catmullRom(steps, t, 0);
    }

    private static Point2D.Double catmullRom(int[][] steps, double t, double shiftX) {
        int n = steps.length;
        double[][] points = new double[n][2];
        for (int i = 1; i < n; i++) {
            points[i][0] = points[i - 1][0] + steps[i - 1][0];
            points[i][1] = points[i - 1][1] + steps[i - 1][1];
        }

        double position = t * n;
        int i = Math.min((int) position, n - 1);
        double f = position - i;
        double[] result = new double[2];
        for (int c = 0; c < 2; c++) {
            double p0 = points[(i + n - 1) % n][c], p1 = points[i][c];
            double p2 = points[(i + 1) % n][c], p3 = points[(i + 2) % n][c];
            result[c] = p1 + 0.5 * f * ((p2 - p0) + f * ((2 * p0 - 5 * p1 + 4 * p2 - p3) + f * (3 * (p1 - p2) + p3 - p0)));
        }
        return new Point2D.Double((shiftX + result[0]) * 2, result[1] * 2); // px originali -> px del gioco
    }
}
