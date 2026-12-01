public class bulletdata {
	private static final int MAX_BULLETS = 500;
	private static final int WIDTH = 320, HEIGHT = 240;
	private static final int EMPTY = Integer.MIN_VALUE;

	private static final int[] bulletpos = new int[MAX_BULLETS];
	private static final byte[] bulletxmove = new byte[MAX_BULLETS];
	private static final byte[] bulletymove = new byte[MAX_BULLETS];

	private static short positioninarray = 0;
	private static int machinegunCooldown = 0;
	private static short xpos = 0;

	public static boolean firstrun = true;

	private static final byte[] BULLETSPRITE = {
		0b0110,
		0b1111,
		0b1111,
		0b0110
	};

	static {
		clear();
	}

	private static int pack(int x, int y) {
		return (x << 16) | (y & 0xFFFF);
	}

	private static void playershooter(int offsetx, int offsety, int xmove, int ymove) {
		int x = playermove.xplayer + 16 + offsetx;
		int y = playermove.yplayer + 32 + offsety;

		if(x <= -4 || x >= WIDTH || y <= -4 || y >= HEIGHT)
			return;

		bulletpos[positioninarray] = pack(x, y);
		bulletxmove[positioninarray] = (byte)xmove;
		bulletymove[positioninarray] = (byte)ymove;

		positioninarray++;
		if(positioninarray >= MAX_BULLETS)
			positioninarray = 0;
	}

	//bullet movement
	private static void movebullet(int index) {
		int packed = bulletpos[index];

		if(packed == EMPTY)
			return;

		int x = (packed >> 16) + bulletxmove[index];
		int y = (short)packed + bulletymove[index];

		if(x <= -4 || x >= WIDTH || y <= -4 || y >= HEIGHT) {
			bulletpos[index] = EMPTY;
			return;
		}

		bulletpos[index] = pack(x, y);
	}

	public static void updatebullets() {
		for(int i = 0; i < MAX_BULLETS; i++) {
			if(bulletpos[i] == EMPTY)
				continue;

			movebullet(i);
		}
	}

	//pixel perfect hit detection
	private static boolean checkhit(byte[] collision, int x, int y) {
		for(int py = 0; py < 4; py++) {
			int dy = y + py;

			if(dy < 0 || dy >= HEIGHT)
				continue;

			int row = BULLETSPRITE[py];
			int offset = dy * WIDTH;

			for(int px = 0; px < 4; px++) {
				if((row & (1 << (3 - px))) == 0)
					continue;

				int dx = x + px;

				if(dx < 0 || dx >= WIDTH)
					continue;

				int enemyID = (collision[offset + dx] & 0xFF) - 1;

				if(enemyID >= 0 && enemyspawner.kill(enemyID))
					return true;
			}
		}

		return false;
	}

	public static void checkhits(Window window) {
		byte[] collision = window.getCollisionBuffer();

		for(int i = 0; i < MAX_BULLETS; i++) {
			int packed = bulletpos[i];

			if(packed == EMPTY)
				continue;

			int x = packed >> 16;
			int y = (short)packed;

			if(checkhit(collision, x, y))
				bulletpos[i] = EMPTY;
		}
	}

	//draw bullets
public static void drawbullets(Window window, byte buffernum) {
	int[] buffer = window.getBuffer(buffernum);
	byte[] collision = window.getCollisionBuffer();

	for(int i = 0; i < MAX_BULLETS; i++) {
		int packed = bulletpos[i];
		if(packed == EMPTY)
			continue;
		int x = packed >> 16;
		int y = (short)packed;
		if(checkhit(collision, x, y)) {
			bulletpos[i] = EMPTY;
			continue;
		}
		for(int py = 0; py < 4; py++) {
			int dy = y + py;
			if(dy < 0 || dy >= HEIGHT)
				continue;
			int row = BULLETSPRITE[py];
			int offset = dy * WIDTH;
			for(int px = 0; px < 4; px++) {
				if((row & (1 << (3 - px))) == 0)
					continue;
				int dx = x + px;
				if(dx < 0 || dx >= WIDTH)
					continue;
				buffer[offset + dx] = 0xFFFF0000;
			}
		}
	}
}

	//weapon patterns
	public static void shotgun() {
		playershooter(0, 2, 3, 2);
		playershooter(0, 1, 3, 1);
		playershooter(0, 0, 3, 0);
		playershooter(0, -1, 3, -1);
		playershooter(0, -2, 3, -2);
	}

	public static void updateshotgun() {
		updatebullets();
	}

	public static void laserbeam() {
		if(xpos + playermove.xplayer + 16 >= WIDTH)
			xpos = 0;

		playershooter(xpos, 0, 0, 0);
		xpos++;
	}

	public static void machinegun() {
		if(machinegunCooldown > 0) {
			machinegunCooldown--;
			return;
		}

		playershooter(0, 0, 3, 0);
		machinegunCooldown = 5;
	}

	public static void updatemachinegun() {
		updatebullets();
	}

	public static void singun() {

	}

	//bullet management
	public static int getbulletcount() {
		int count = 0;

		for(int i = 0; i < MAX_BULLETS; i++) {
			if(bulletpos[i] != EMPTY)
				count++;
		}

		return count;
	}

	public static void clear() {
		java.util.Arrays.fill(bulletpos, EMPTY);
		java.util.Arrays.fill(bulletxmove, (byte)0);
		java.util.Arrays.fill(bulletymove, (byte)0);

		positioninarray = 0;
		machinegunCooldown = 0;
		xpos = 0;
	}
}