import java.awt.Rectangle;

public class enemyspawner {
	//20 enemies bro
	private static final Rectangle[] enemies = new Rectangle[20];
	
	public static void spawner(byte spawnerpattern, byte amount, byte enemytype, short spawnX, short spawnY, int timer) {
		//spawn at the given x and y
		spawn(spawnX, spawnY);
	}
	
	//spawner patterns
	public static void sin() {
		
	}
	
	public static void reversesin() {
		
	}
	
	//moves the enemies left every frame
	public static void straightline() {
		for(int i = 0; i < enemies.length; i++) {
			if(enemies[i] == null)
				continue;

			enemies[i].x--;

			//remove the enemy once its completely off the screen
			if(enemies[i].x <= -16)
				enemies[i] = null;
		}
	}
	
	public static void circler() {
		
	}

	//spawns a 16x16 enemy at x and y
	public static void spawn(int x, int y) {
		for(int i = 0; i < enemies.length; i++) {
			if(enemies[i] == null) {
				enemies[i] = new Rectangle(x, y, 16, 16);
				return;
			}
		}
	}

	//hit reg
	public static boolean hit(int x, int y) {
		for(int i = 0; i < enemies.length; i++) {
			if(enemies[i] != null && enemies[i].intersects(x, y, 4, 4)) {
				//remove the enemy and tell bulletdata that it hit something
				enemies[i] = null;
				main.music.playScream();
				return true;
			}
		}
		//bullet didnt hit anything
		return false;
	}

	//check if any enemy touches the 32x48 player
	public static boolean playerhit(int x, int y) {
		for(int i = 0; i < enemies.length; i++) {
			if(enemies[i] != null && enemies[i].intersects(x, y, 32, 48))
				return true;
		}
		return false;
	}

	//draw the enemies to the buffer
	public static void drawenemies(Window window, byte buffernum) {
		int[] buffer = window.getBuffer(buffernum);

		for(Rectangle enemy : enemies) {
			if(enemy == null)
				continue;

			//purple rain
			for(int y = enemy.y; y < enemy.y + 16; y++) {
				for(int x = enemy.x; x < enemy.x + 16; x++) {
					if(x >= 0 && x < 320 && y >= 0 && y < 240)
						buffer[y * 320 + x] = 0xFFFF00FF;
				}
			}
		}
	}
}