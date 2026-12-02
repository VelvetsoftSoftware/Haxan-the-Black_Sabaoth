import java.awt.Rectangle;
import java.util.Arrays;

public class enemyspawner {

	private static final int MAX_ENEMIES = 20;
	private static final int ENEMY_SIZE = 16;
	private static final int WIDTH = 320;
	private static final int HEIGHT = 240;

	private static final Rectangle[] enemies = new Rectangle[MAX_ENEMIES];

	private static final byte[] patterns = new byte[MAX_ENEMIES];
	private static final byte[] types = new byte[MAX_ENEMIES];
	private static final int[] lifetime = new int[MAX_ENEMIES];
	private static final short[] originY = new short[MAX_ENEMIES];

	// SPAWNING
	public static void spawner(byte spawnerpattern, byte amount,byte enemytype, short spawnX, short spawnY, int timer, int spacing) {
		int elapsed = main.xscroll - timer;

		if(elapsed < 0 || spacing <= 0)
			return;

		if(elapsed / spacing >= (amount & 0xFF))
			return;

		if(elapsed % spacing == 0) {
			spawn(spawnX, spawnY, spawnerpattern, enemytype);
		}
	}

	public static void spawn(int x, int y, byte pattern, byte enemytype) {
		for(int i = 0; i < MAX_ENEMIES; i++) {
			if(enemies[i] == null) {

				enemies[i] = new Rectangle(
					x, y, ENEMY_SIZE, ENEMY_SIZE
				);

				patterns[i] = pattern;
				types[i] = enemytype;
				lifetime[i] = 0;
				originY[i] = (short)y;

				return;
			}
		}
	}

	// MOVEMENT PATTERNS
	private static void straightline(int i) {
		enemies[i].x--;
	}
	
	private static void sin(int i) {
		enemies[i].x -= 1 + (lifetime[i] & 1);

		enemies[i].y = originY[i] + (int)(Math.sin(lifetime[i] * 0.08) * 80);
	}

	private static void reversesin(int i) {
		enemies[i].x -= 1 + (lifetime[i] & 1);

		enemies[i].y = originY[i] - (int)(Math.sin(lifetime[i] * 0.08) * 80);
	}
	
	private static void circler(int i) {
		// Temporary fallback until implemented
		straightline(i);
	}

	// COLLISION BUFFER
	public static void updatecollision(Window window) {
		byte[] collision = window.getCollisionBuffer();

		Arrays.fill(collision, (byte)0);

		for(int i = 0; i < enemies.length; i++) {
			Rectangle enemy = enemies[i];

			if(enemy == null)
				continue;

			int startX = Math.max(0, enemy.x);
			int startY = Math.max(0, enemy.y);
			int endX = Math.min(WIDTH, enemy.x + enemy.width);
			int endY = Math.min(HEIGHT, enemy.y + enemy.height);

			for(int y = startY; y < endY; y++) {
				int offset = y * WIDTH;

				for(int x = startX; x < endX; x++) {
					collision[offset + x] = (byte)(i + 1);
				}
			}
		}
	}

	// PIXEL COLLISION
	public static int getenemy(Window window, int x, int y) {
		if(x < 0 || x >= WIDTH || y < 0 || y >= HEIGHT)
			return -1;

		int id = (window.getCollisionBuffer()[y * WIDTH + x] & 0xFF) - 1;

		if(id < 0 || id >= enemies.length)
			return -1;

		if(enemies[id] == null)
			return -1;

		return id;
	}

	public static boolean hit(Window window, int x, int y) {
		int id = getenemy(window, x, y);

		if(id == -1)
			return false;

		return kill(id);
	}

	// LEGACY BULLET COLLISION
	public static boolean hit(int x, int y) {
		for(int i = 0; i < enemies.length; i++) {
			Rectangle enemy = enemies[i];

			if(enemy != null && enemy.intersects(x, y, 4, 4))
				return kill(i);
		}

		return false;
	}

	// PLAYER COLLISION
	public static boolean playerhit(int x, int y) {
		for(int i = 0; i < enemies.length; i++) {
			Rectangle enemy = enemies[i];

			if(enemy != null && enemy.intersects(x, y, 32, 48)) {
				main.music.playScream();
				return true;
			}
		}

		return false;
	}

	// ENEMY DEATH
	public static boolean kill(int id) {
		if(id < 0 || id >= enemies.length)
			return false;

		if(enemies[id] == null)
			return false;

		enemies[id] = null;

		main.music.playScream();

		return true;
	}

	// RENDERING
	public static void drawenemies(Window window, byte buffernum) {
		int[] buffer = window.getBuffer(buffernum);

		for(int i = 0; i < enemies.length; i++) {
			Rectangle enemy = enemies[i];

			if(enemy == null)
				continue;

			int startX = Math.max(0, enemy.x);
			int startY = Math.max(0, enemy.y);
			int endX = Math.min(WIDTH, enemy.x + enemy.width);
			int endY = Math.min(HEIGHT, enemy.y + enemy.height);

			for(int y = startY; y < endY; y++) {
				int offset = y * WIDTH;

				for(int x = startX; x < endX; x++) {
					buffer[offset + x] = 0xFFFF00FF;
				}
			}
		}
	}

	// ENEMY MANAGEMENT
	public static int getenemycount() {
		int count = 0;
		for(int i = 0; i < enemies.length; i++) {
			if(enemies[i] != null)
				count++;
		}

		return count;
	}

	public static void clear() {
		Arrays.fill(enemies, null);
	}
	
	public static void moveenemies() {
		for(int i = 0; i < MAX_ENEMIES; i++) {
			if(enemies[i] == null)
				continue;

			switch(patterns[i]) {
				case 0:
					straightline(i);
					break;

				case 1:
					sin(i);
					break;

				case 2:
					reversesin(i);
					break;

				case 3:
					circler(i);
					break;

				default:
					straightline(i);
					break;
			}

			lifetime[i]++;
			if(enemies[i].x <= -ENEMY_SIZE)
				enemies[i] = null;
		}
	}
}